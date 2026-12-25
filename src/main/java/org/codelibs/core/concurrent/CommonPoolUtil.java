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
package org.codelibs.core.concurrent;

import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

import org.codelibs.core.log.Logger;

/**
 * Utility for common pool operations.
 */
public abstract class CommonPoolUtil {
    private static final Logger logger = Logger.getLogger(CommonPoolUtil.class);

    /**
     * The number of running tasks for which the pool may add a thread. It bounds the threads that a burst of tasks can create.
     */
    private static final int MAX_COMPENSATED_TASKS = 16;

    private static final AtomicInteger runningTasks = new AtomicInteger();

    /**
     * Do not instantiate.
     */
    protected CommonPoolUtil() {
        // nothing
    }

    /**
     * Executes the given task in the common ForkJoinPool.
     * <p>
     * The task runs with the class loader of this class as the context class loader. A task may block: while up to
     * {@value #MAX_COMPENSATED_TASKS} tasks of this method are running, the pool is allowed to add a thread for each of them (see
     * {@link ForkJoinPool#managedBlock}), so that a blocked task does not hold up the others even if the parallelism of the pool is 1.
     * Anything thrown by the task is logged.
     * </p>
     *
     * @param task
     *            the task to execute. Must not be {@literal null}.
     */
    public static void execute(final Runnable task) {
        assertArgumentNotNull("task", task);
        ForkJoinPool.commonPool().execute(() -> {
            final Thread currentThread = Thread.currentThread();
            final ClassLoader orignal = currentThread.getContextClassLoader();
            currentThread.setContextClassLoader(CommonPoolUtil.class.getClassLoader());
            try {
                run(task);
            } catch (final Exception e) {
                // not an error: it is the task's failure, and there is nothing to recover here
                logger.warn("Uncaught exception from " + task, e);
            } catch (final Throwable t) {
                logger.error("Uncaught exception from " + task, t);
            } finally {
                currentThread.setContextClassLoader(orignal);
            }
        });
    }

    private static void run(final Runnable task) {
        final boolean compensate = runningTasks.incrementAndGet() <= MAX_COMPENSATED_TASKS;
        try {
            if (!compensate) {
                task.run();
                return;
            }
            final TaskBlocker blocker = new TaskBlocker(task);
            try {
                ForkJoinPool.managedBlock(blocker);
            } catch (final RejectedExecutionException e) {
                if (blocker.started) {
                    throw e; // thrown by the task
                }
                // the pool cannot add a thread
                task.run();
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } finally {
            runningTasks.decrementAndGet();
        }
    }

    /**
     * Runs a task as a blocking operation of the pool.
     */
    private static final class TaskBlocker implements ForkJoinPool.ManagedBlocker {
        private final Runnable task;
        private boolean started;

        private TaskBlocker(final Runnable task) {
            this.task = task;
        }

        @Override
        public boolean block() {
            started = true;
            task.run();
            return true;
        }

        @Override
        public boolean isReleasable() {
            return started;
        }
    }
}
