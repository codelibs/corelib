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

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class TimeoutManagerTest extends TestCase {

    /** A deadline that is only reached when a test fails, however busy the machine is. */
    private static final long DEADLINE_MILLIS = 30_000L;

    private static final String NUM_OF_THREADS = "corelib.timeout_task.num_of_threads";

    private final TimeoutManager manager = TimeoutManager.getInstance();

    /** Releases the tasks and threads that a test blocks. */
    private final CountDownLatch release = new CountDownLatch(1);

    private String numOfThreads;

    protected void setUp() throws Exception {
        numOfThreads = System.getProperty(NUM_OF_THREADS);
        manager.clear();
        // each test starts with a timer thread of its own
        assertTrue(manager.stop(DEADLINE_MILLIS));
    }

    protected void tearDown() throws Exception {
        release.countDown();
        if (numOfThreads == null) {
            System.clearProperty(NUM_OF_THREADS);
        } else {
            System.setProperty(NUM_OF_THREADS, numOfThreads);
        }
        manager.clear();
        assertTrue(manager.stop(DEADLINE_MILLIS));
    }

    /**
     * @throws Exception
     */
    public void testExpired() throws Exception {
        final AtomicInteger expiredCount = new AtomicInteger();
        final TimeoutTask task = manager.addTimeoutTarget(expiredCount::incrementAndGet, 1, true);

        assertNotNull(timerThread());
        waitUntil(() -> expiredCount.get() > 0);
        assertEquals(1, manager.getTimeoutTaskCount());
        // this also waits for a run that is in progress
        assertTrue(manager.stop(DEADLINE_MILLIS));
        assertNull(timerThread());
        task.stop();
        final int count = expiredCount.get();
        manager.start();
        assertNotNull(timerThread());
        // long enough for the timer to look at the stopped task
        Thread.sleep(2000);
        assertEquals(count, expiredCount.get());
        assertEquals(1, manager.getTimeoutTaskCount());
        task.cancel();
        waitUntil(() -> manager.getTimeoutTaskCount() == 0);
        waitUntil(() -> timerThread() == null);
    }

    /**
     * @throws Exception
     */
    public void testExpiredTasksAreRemoved() throws Exception {
        final CountDownLatch ran = new CountDownLatch(1);
        final TimeoutTask permanent;
        synchronized (manager) {
            manager.addTimeoutTarget(ran::countDown, 0, false);
            permanent = manager.addTimeoutTarget(() -> {}, 100, true);
            manager.addTimeoutTarget(() -> fail("canceled"), 100, false).cancel();
        }

        assertTrue(ran.await(DEADLINE_MILLIS, TimeUnit.MILLISECONDS));
        waitUntil(() -> manager.getTimeoutTaskCount() == 1);
        permanent.cancel();
        waitUntil(() -> manager.getTimeoutTaskCount() == 0);
    }

    /**
     * @throws Exception
     */
    public void testRunningTaskIsNotExpiredAgain() throws Exception {
        final BlockingTarget target = new BlockingTarget();
        final TimeoutTask task = manager.addTimeoutTarget(target, 0, true);
        target.awaitStart();

        assertFalse(manager.getExpiredTask().contains(task));

        release.countDown();
        // the timer thread may start the task again at any time, so the result of one look is kept
        waitUntil(() -> manager.getExpiredTask().contains(task));
    }

    /**
     * @throws Exception
     */
    public void testTaskCanceledWhileRunningStaysCanceled() throws Exception {
        final BlockingTarget target = new BlockingTarget();
        final TimeoutTask task = manager.addTimeoutTarget(target, 0, true);
        target.awaitStart();

        task.cancel();
        release.countDown();

        waitUntil(() -> manager.getTimeoutTaskCount() == 0);
        assertTrue(task.isCanceled());
    }

    /**
     * @throws Exception
     */
    public void testTaskStoppedWhileRunningStaysStopped() throws Exception {
        final BlockingTarget target = new BlockingTarget();
        final TimeoutTask task = manager.addTimeoutTarget(target, 0, true);
        target.awaitStart();

        task.stop();
        release.countDown();
        // the manager updates the task after expired() returns
        waitUntil(() -> !task.isRunning());

        assertTrue(task.isStopped());
    }

    /**
     * @throws Exception
     */
    public void testTaskThreadsAreDaemons() throws Exception {
        final AtomicReference<Thread> worker = new AtomicReference<>();
        final CountDownLatch ran = new CountDownLatch(1);
        manager.addTimeoutTarget(() -> {
            worker.set(Thread.currentThread());
            ran.countDown();
        }, 0, false);

        assertTrue(ran.await(DEADLINE_MILLIS, TimeUnit.MILLISECONDS));
        assertTrue(worker.get().isDaemon());
        assertTrue(worker.get().getName(), worker.get().getName().startsWith("CoreLib-TimeoutTask-"));
    }

    /**
     * With one thread, the third task that is due runs on the timer thread.
     *
     * @throws Exception
     */
    public void testErrorOfTaskDoesNotEndTimerThread() throws Exception {
        System.setProperty(NUM_OF_THREADS, "1");
        final CountDownLatch ran = new CountDownLatch(2);
        synchronized (manager) {
            manager.addTimeoutTarget(this::awaitRelease, 0, false);
            manager.addTimeoutTarget(this::awaitRelease, 0, false);
            manager.addTimeoutTarget(() -> {
                throw new AssertionError("expected by the test");
            }, 0, false);
            manager.addTimeoutTarget(ran::countDown, 0, true);
        }

        assertTrue(ran.await(DEADLINE_MILLIS, TimeUnit.MILLISECONDS));
    }

    /**
     * A task that runs on the timer thread swallows the interrupt of stop().
     *
     * @throws Exception
     */
    public void testStoppedTimerThreadEndsAfterStart() throws Exception {
        System.setProperty(NUM_OF_THREADS, "1");
        final CountDownLatch entered = new CountDownLatch(1);
        final Thread stopped;
        synchronized (manager) {
            manager.addTimeoutTarget(this::awaitRelease, 0, false);
            manager.addTimeoutTarget(this::awaitRelease, 0, false);
            manager.addTimeoutTarget(() -> {
                entered.countDown();
                awaitRelease();
            }, 0, false);
            // keeps the timer running
            manager.addTimeoutTarget(() -> {}, 100, true);
            stopped = manager.thread;
        }

        assertTrue(entered.await(DEADLINE_MILLIS, TimeUnit.MILLISECONDS));
        manager.stop();
        manager.start();
        release.countDown();

        stopped.join(DEADLINE_MILLIS);
        assertFalse(stopped.isAlive());
    }

    /**
     * stop(long) must stop the thread that is the timer thread when it detaches it.
     *
     * @throws Exception
     */
    public void testStopWithTimeoutStopsReplacedThread() throws Exception {
        final Thread first = startWaitingThread();
        final Thread second = startWaitingThread();
        final FutureTask<Boolean> result = new FutureTask<>(() -> manager.stop(DEADLINE_MILLIS));
        final Thread stopper = new Thread(result);
        synchronized (manager) {
            manager.thread = first;
            stopper.start();
            waitUntil(() -> stopper.getState() == Thread.State.BLOCKED);
            manager.thread = second;
        }

        assertTrue(result.get(DEADLINE_MILLIS, TimeUnit.MILLISECONDS));
        assertFalse(second.isAlive());
    }

    private Thread startWaitingThread() {
        final Thread thread = new Thread(this::awaitRelease);
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    /** Waits until the test releases it. An interrupt ends the wait and is swallowed. */
    private void awaitRelease() {
        try {
            release.await(DEADLINE_MILLIS, TimeUnit.MILLISECONDS);
        } catch (final InterruptedException e) {
            // swallowed
        }
    }

    private Thread timerThread() {
        synchronized (manager) {
            return manager.thread;
        }
    }

    private static void waitUntil(final BooleanSupplier condition) throws InterruptedException {
        final long start = System.nanoTime();
        while (!condition.getAsBoolean()) {
            assertTrue("timed out", System.nanoTime() - start < TimeUnit.MILLISECONDS.toNanos(DEADLINE_MILLIS));
            Thread.sleep(10);
        }
    }

    private class BlockingTarget implements TimeoutTarget {

        private final CountDownLatch started = new CountDownLatch(1);

        public void expired() {
            started.countDown();
            awaitRelease();
        }

        void awaitStart() throws InterruptedException {
            assertTrue(started.await(DEADLINE_MILLIS, TimeUnit.MILLISECONDS));
        }
    }

}
