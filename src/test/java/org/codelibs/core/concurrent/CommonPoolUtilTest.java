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

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.codelibs.core.exception.NullArgumentException;
import org.junit.Test;

/**
 * Tests {@link CommonPoolUtil}.
 */
public class CommonPoolUtilTest {

    /**
     * @throws Exception
     */
    @Test
    public void testExecute() throws Exception {
        final AtomicReference<ClassLoader> loader = new AtomicReference<>();
        final CountDownLatch done = new CountDownLatch(1);
        CommonPoolUtil.execute(() -> {
            loader.set(Thread.currentThread().getContextClassLoader());
            done.countDown();
        });
        assertTrue(done.await(10, TimeUnit.SECONDS));
        assertThat(loader.get(), is(sameInstance(CommonPoolUtil.class.getClassLoader())));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testExecute_Null() throws Exception {
        assertThrows(NullArgumentException.class, () -> CommonPoolUtil.execute(null));
    }

    /**
     * An Error of a task is logged and does not reach the uncaught exception handler.
     *
     * @throws Exception
     */
    @Test
    public void testExecute_Error() throws Exception {
        final AtomicReference<Throwable> uncaught = new AtomicReference<>();
        final CountDownLatch handled = new CountDownLatch(1);
        final Thread.UncaughtExceptionHandler original = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, t) -> {
            uncaught.set(t);
            handled.countDown();
        });
        try {
            CommonPoolUtil.execute(() -> {
                throw new NoClassDefFoundError("test");
            });
            handled.await(1, TimeUnit.SECONDS);
            assertThat(uncaught.get(), is(nullValue()));
        } finally {
            Thread.setDefaultUncaughtExceptionHandler(original);
        }
        testExecute();
    }

    /**
     * Blocked tasks do not hold up the next task, even if they take up the parallelism of the pool.
     *
     * @throws Exception
     */
    @Test
    public void testExecute_BlockedTasks() throws Exception {
        // no more tasks than the pool adds threads for
        final int parallelism = Math.min(ForkJoinPool.getCommonPoolParallelism(), 16);
        final CountDownLatch started = new CountDownLatch(parallelism);
        final CountDownLatch release = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(1);
        try {
            for (int i = 0; i < parallelism; ++i) {
                CommonPoolUtil.execute(() -> {
                    started.countDown();
                    await(release);
                });
            }
            assertTrue(started.await(10, TimeUnit.SECONDS));
            CommonPoolUtil.execute(done::countDown);
            assertTrue(done.await(10, TimeUnit.SECONDS));
        } finally {
            release.countDown();
        }
    }

    /**
     * Many blocking tasks are all run.
     *
     * @throws Exception
     */
    @Test
    public void testExecute_ManyTasks() throws Exception {
        final int count = 500;
        final CountDownLatch done = new CountDownLatch(count);
        for (int i = 0; i < count; ++i) {
            CommonPoolUtil.execute(() -> {
                sleep();
                done.countDown();
            });
        }
        assertTrue(done.await(30, TimeUnit.SECONDS));
    }

    /**
     * The number of threads that blocking tasks add to the pool is bounded.
     *
     * @throws Exception
     */
    @Test
    public void testExecute_AddedThreadsAreBounded() throws Exception {
        final int limit = ForkJoinPool.getCommonPoolParallelism() + 16;
        final int count = limit + 50;
        final AtomicInteger running = new AtomicInteger();
        final CountDownLatch release = new CountDownLatch(1);
        final CountDownLatch done = new CountDownLatch(count);
        try {
            for (int i = 0; i < count; ++i) {
                CommonPoolUtil.execute(() -> {
                    running.incrementAndGet();
                    await(release);
                    done.countDown();
                });
            }
            Thread.sleep(500); // the time for a pool without a bound to start them all
            assertTrue(running.get() <= limit);
        } finally {
            release.countDown();
        }
        assertTrue(done.await(30, TimeUnit.SECONDS));
    }

    private static void await(final CountDownLatch latch) {
        try {
            latch.await(30, TimeUnit.SECONDS);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void sleep() {
        try {
            Thread.sleep(5);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
