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
import java.util.concurrent.TimeUnit;

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class TimeoutManagerTest extends TestCase {

    private int expiredCount;

    protected void setUp() throws Exception {
        expiredCount = 0;
        TimeoutManager.getInstance().clear();
    }

    protected void tearDown() throws Exception {
        TimeoutManager.getInstance().clear();
    }

    /**
     * @throws Exception
     */
    public void testExpired() throws Exception {
        TimeoutTask task = TimeoutManager.getInstance().addTimeoutTarget(new TimeoutTarget() {
            public void expired() {
                System.out.println("expired");
                expiredCount++;
            }
        }, 1, true);

        assertNotNull(TimeoutManager.getInstance().thread);
        Thread.sleep(2000);
        assertTrue(expiredCount > 0);
        assertEquals(1, TimeoutManager.getInstance().getTimeoutTaskCount());
        TimeoutManager.getInstance().stop();
        assertNull(TimeoutManager.getInstance().thread);
        Thread.sleep(10);
        int count = expiredCount;
        task.stop();
        TimeoutManager.getInstance().start();
        assertNotNull(TimeoutManager.getInstance().thread);
        Thread.sleep(2000);
        assertEquals(count, expiredCount);
        assertEquals(1, TimeoutManager.getInstance().getTimeoutTaskCount());
        task.cancel();
        Thread.sleep(2000);
        assertEquals(0, TimeoutManager.getInstance().getTimeoutTaskCount());
        assertNull(TimeoutManager.getInstance().thread);
    }

    /**
     * @throws Exception
     */
    public void testRunningTaskIsNotExpiredAgain() throws Exception {
        final BlockingTarget target = new BlockingTarget();
        final TimeoutTask task = TimeoutManager.getInstance().addTimeoutTarget(target, 0, true);
        target.awaitStart();

        assertFalse(TimeoutManager.getInstance().getExpiredTask().contains(task));

        target.release.countDown();
        for (int i = 0; i < 500 && !TimeoutManager.getInstance().getExpiredTask().contains(task); i++) {
            Thread.sleep(10);
        }
        assertTrue(TimeoutManager.getInstance().getExpiredTask().contains(task));
    }

    /**
     * @throws Exception
     */
    public void testTaskCanceledWhileRunningStaysCanceled() throws Exception {
        final BlockingTarget target = new BlockingTarget();
        final TimeoutTask task = TimeoutManager.getInstance().addTimeoutTarget(target, 0, true);
        target.awaitStart();

        task.cancel();
        target.release.countDown();

        for (int i = 0; i < 500 && TimeoutManager.getInstance().getTimeoutTaskCount() > 0; i++) {
            Thread.sleep(10);
        }
        assertEquals(0, TimeoutManager.getInstance().getTimeoutTaskCount());
        assertTrue(task.isCanceled());
    }

    /**
     * @throws Exception
     */
    public void testTaskStoppedWhileRunningStaysStopped() throws Exception {
        final BlockingTarget target = new BlockingTarget();
        final TimeoutTask task = TimeoutManager.getInstance().addTimeoutTarget(target, 0, true);
        target.awaitStart();

        task.stop();
        target.release.countDown();
        assertTrue(target.finished.await(5, TimeUnit.SECONDS));
        // the manager updates the task after expired() returns
        Thread.sleep(100);

        assertTrue(task.isStopped());
    }

    private static class BlockingTarget implements TimeoutTarget {

        private final CountDownLatch started = new CountDownLatch(1);

        private final CountDownLatch release = new CountDownLatch(1);

        private final CountDownLatch finished = new CountDownLatch(1);

        public void expired() {
            started.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (final InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            finished.countDown();
        }

        void awaitStart() throws InterruptedException {
            assertTrue(started.await(5, TimeUnit.SECONDS));
        }
    }

}
