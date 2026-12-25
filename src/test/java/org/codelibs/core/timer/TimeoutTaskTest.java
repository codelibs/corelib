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

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.codelibs.core.exception.ClIllegalStateException;
import org.junit.Test;

/**
 * Tests for {@link TimeoutTask}.
 */
public class TimeoutTaskTest {

    private static final TimeoutTarget NOTHING = () -> {};

    @Test
    public void testIsExpired() {
        assertTrue(new TimeoutTask(NOTHING, 0, false).isExpired());
        assertFalse(new TimeoutTask(NOTHING, 100, false).isExpired());
        assertFalse(new TimeoutTask(NOTHING, Integer.MAX_VALUE, false).isExpired());
    }

    @Test
    public void testRestart() {
        final TimeoutTask task = new TimeoutTask(NOTHING, 100, false);
        task.stop();
        task.restart();
        assertFalse(task.isStopped());
        assertFalse(task.isCanceled());
    }

    @Test
    public void testRestartDoesNotReviveCanceledTask() {
        final TimeoutTask task = new TimeoutTask(NOTHING, 100, false);
        task.cancel();
        task.restart();
        assertTrue(task.isCanceled());
    }

    @Test
    public void testStartRunOnlyOnce() {
        final TimeoutTask task = new TimeoutTask(NOTHING, 0, true);
        assertTrue(task.startRun());
        assertFalse(task.startRun());
        task.endRun();
        assertTrue(task.startRun());
    }

    @Test
    public void testConcurrentStopDoesNotOverwriteCancel() throws InterruptedException {
        final TimeoutTask[] tasks = new TimeoutTask[200_000];
        for (int i = 0; i < tasks.length; i++) {
            tasks[i] = new TimeoutTask(NOTHING, 100, false);
        }
        final AtomicReference<TimeoutTask> stopping = new AtomicReference<>();
        final Thread stopper = new Thread(() -> {
            for (final TimeoutTask task : tasks) {
                stopping.set(task);
                try {
                    task.stop();
                } catch (final ClIllegalStateException e) {
                    // already canceled
                }
            }
        });

        // cancel the task that is being stopped
        final List<TimeoutTask> canceled = new ArrayList<>();
        stopper.start();
        TimeoutTask last = null;
        while (stopper.isAlive()) {
            final TimeoutTask task = stopping.get();
            if (task != last) {
                task.cancel();
                canceled.add(task);
                last = task;
            }
            Thread.onSpinWait();
        }
        stopper.join();

        assertTrue(canceled.stream().allMatch(TimeoutTask::isCanceled));
    }
}
