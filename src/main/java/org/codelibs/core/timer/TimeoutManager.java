/*
 * Copyright 2012-2025 CodeLibs Project and the Others.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.codelibs.core.timer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.codelibs.core.lang.StringUtil;
import org.codelibs.core.log.Logger;

/**
 * A class that handles timers.
 *
 * @author higa
 *
 */
public class TimeoutManager implements Runnable {

    private static final Logger logger = Logger.getLogger(TimeoutManager.class);

    /**
     * Instance for the singleton.
     */
    protected static final TimeoutManager instance = new TimeoutManager();

    /**
     * {@link Thread} for the timer.
     */
    protected Thread thread;

    /**
     * A list for managing {@link TimeoutTask}.
     */
    protected final List<TimeoutTask> timeoutTaskList = new LinkedList<>();

    private TimeoutManager() {
    }

    /**
     * Returns the instance for the singleton.
     *
     * @return the instance for the singleton
     */
    public static TimeoutManager getInstance() {
        return instance;
    }

    /**
     * Starts the process.
     */
    public synchronized void start() {
        if (thread == null) {
            thread = new Thread(this, "CoreLib-TimeoutManager");
            thread.setDaemon(true);
            thread.start();
            if (logger.isDebugEnabled()) {
                logger.debug("TimeoutManager started.");
            }
        }
    }

    /**
     * Stops the process.
     */
    public synchronized void stop() {
        if (thread != null) {
            thread.interrupt();
            thread = null;
            if (logger.isDebugEnabled()) {
                logger.debug("TimeoutManager stopped.");
            }
        }
    }

    /**
     * Interrupts the thread and waits for it to terminate.
     *
     * @param timeoutMillis
     *            The time to wait (in milliseconds)
     * @return <code>true</code> if the thread has terminated
     * @throws InterruptedException
     *             If interrupted while waiting
     */
    public boolean stop(final long timeoutMillis) throws InterruptedException {
        final Thread t;
        synchronized (this) {
            t = this.thread;
            if (t == null) {
                return true;
            }
            this.thread = null;
        }
        t.interrupt();
        if (logger.isDebugEnabled()) {
            logger.debug("TimeoutManager stopped.");
        }
        t.join(timeoutMillis);
        return !t.isAlive();
    }

    /**
     * Clears the managed {@link TimeoutTask}.
     */
    public synchronized void clear() {
        timeoutTaskList.clear();
    }

    /**
     * Adds a {@link TimeoutTarget}.
     *
     * @param timeoutTarget the target
     * @param timeout the timeout duration
     * @param permanent whether the task is permanent
     * @return the {@link TimeoutTask}
     */
    public synchronized TimeoutTask addTimeoutTarget(final TimeoutTarget timeoutTarget, final int timeout, final boolean permanent) {
        final TimeoutTask task = new TimeoutTask(timeoutTarget, timeout, permanent);
        timeoutTaskList.addLast(task);
        start();
        return task;
    }

    /**
     * Returns the number of managed {@link TimeoutTask}.
     *
     * @return the number of managed {@link TimeoutTask}
     */
    public synchronized int getTimeoutTaskCount() {
        return timeoutTaskList.size();
    }

    @Override
    public void run() {
        int nThreads = Runtime.getRuntime().availableProcessors() / 2;
        final String value = System.getProperty("corelib.timeout_task.num_of_threads");
        if (StringUtil.isNotBlank(value)) {
            try {
                nThreads = Integer.parseInt(value);
            } catch (final NumberFormatException e) {
                logger.warn("Failed to parse " + value, e);
            }
        }
        if (nThreads < 1) {
            nThreads = 1;
        }
        final ExecutorService executorService =
                new ThreadPoolExecutor(nThreads, nThreads, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(nThreads),
                        Thread.ofPlatform().daemon().name("CoreLib-TimeoutTask-", 1).factory(), new ThreadPoolExecutor.CallerRunsPolicy());
        try {
            while (!isInterrupted() && !stopIfLeisure()) {
                for (final TimeoutTask task : getExpiredTask()) {
                    processTask(executorService, task);
                }
                Thread.sleep(1000L);
            }
        } catch (final InterruptedException e) {
            if (logger.isDebugEnabled()) {
                logger.debug("Interrupted.", e);
            }
        } finally {
            if (logger.isDebugEnabled()) {
                logger.debug("TimeoutManagerThread stopped.");
            }
            synchronized (this) {
                // Only clear the reference if it still points to this thread; a concurrent
                // stop()/start() may have already replaced it with a new worker thread.
                if (thread == Thread.currentThread()) {
                    thread = null;
                }
            }
            try {
                executorService.shutdown();
                executorService.awaitTermination(60, TimeUnit.SECONDS);
            } catch (final InterruptedException e) {
                if (logger.isDebugEnabled()) {
                    logger.debug("Interrupted.", e);
                }
            } finally {
                // a run that is dropped here never ends, and its task would not be submitted again
                executorService.shutdownNow().forEach(run -> ((TaskRun) run).task.endRun());
            }
        }
    }

    private void processTask(final ExecutorService executorService, final TimeoutTask task) {
        // a permanent task stays in the list, and is not submitted again until this run ends
        if (!task.startRun()) {
            return;
        }
        try {
            executorService.execute(new TaskRun(task));
        } catch (final Exception e) {
            task.endRun();
            logger.warn("Failed to process a task.", e);
        } catch (final Throwable e) {
            // an Error such as "unable to create native thread" would otherwise end the timer thread
            task.endRun();
            logger.error("Failed to process a task.", e);
        }
    }

    private static class TaskRun implements Runnable {

        private final TimeoutTask task;

        TaskRun(final TimeoutTask task) {
            this.task = task;
        }

        @Override
        public void run() {
            try {
                task.expired();
            } catch (final Throwable e) {
                // an Error must not end the timer thread, which runs the task itself when the pool is full
                if (e instanceof InterruptedException) {
                    if (logger.isDebugEnabled()) {
                        logger.debug("Interrupted.", e);
                    }
                } else if (e instanceof Error) {
                    logger.error("Failed to process a task.", e);
                } else {
                    logger.warn("Failed to process a task.", e);
                }
            } finally {
                task.endRun();
            }
        }
    }

    private synchronized boolean isInterrupted() {
        // a thread that stop() has detached ends, even if a new one has been started
        return thread != Thread.currentThread() || thread.isInterrupted();
    }

    /**
     * Returns the list of expired {@link TimeoutTask}.
     *
     * @return the list of expired {@link TimeoutTask}
     */
    protected synchronized List<TimeoutTask> getExpiredTask() {
        final List<TimeoutTask> expiredTask = new ArrayList<>();
        for (final Iterator<TimeoutTask> it = timeoutTaskList.iterator(); it.hasNext();) {
            final TimeoutTask task = it.next();
            if (task.isCanceled()) {
                it.remove();
            } else if (!task.isStopped() && !task.isRunning() && task.isExpired()) {
                expiredTask.add(task);
                if (!task.isPermanent()) {
                    it.remove();
                }
            }
        }
        return expiredTask;
    }

    /**
     * Stops the process if there are no managed tasks.
     *
     * @return whether the process was stopped
     */
    protected synchronized boolean stopIfLeisure() {
        if (timeoutTaskList.isEmpty()) {
            thread = null;
            return true;
        }
        return false;
    }

}
