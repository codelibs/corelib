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

import java.util.concurrent.TimeUnit;

import org.codelibs.core.exception.ClIllegalStateException;

/**
 * This class manages timeouts.
 *
 * @author higa
 *
 */
public class TimeoutTask {

    private static final int ACTIVE = 0;

    private static final int STOPPED = 1;

    private static final int CANCELED = 2;

    private final TimeoutTarget timeoutTarget;

    private final long timeoutNanos;

    private final boolean permanent;

    /** The start of the current interval, as {@link System#nanoTime()}, which changes of the wall clock do not affect. */
    private volatile long startNanos;

    private volatile int status = ACTIVE;

    private volatile boolean running;

    TimeoutTask(final TimeoutTarget timeoutTarget, final int timeout, final boolean permanent) {
        this.timeoutTarget = timeoutTarget;
        this.timeoutNanos = TimeUnit.SECONDS.toNanos(timeout);
        this.permanent = permanent;
        this.startNanos = System.nanoTime();
    }

    /**
     * Returns whether the task has expired.
     *
     * @return whether the task has expired
     */
    public boolean isExpired() {
        return System.nanoTime() - startNanos >= timeoutNanos;
    }

    /**
     * Returns whether the task is permanent.
     *
     * @return whether the task is permanent
     */
    public boolean isPermanent() {
        return permanent;
    }

    /**
     * Returns whether the task has been canceled.
     *
     * @return whether the task has been canceled
     */
    public boolean isCanceled() {
        return status == CANCELED;
    }

    /**
     * Cancels the task. A canceled task cannot be restarted.
     */
    public synchronized void cancel() {
        status = CANCELED;
    }

    /**
     * Returns whether the task is stopped.
     *
     * @return whether the task is stopped
     */
    public boolean isStopped() {
        return status == STOPPED;
    }

    /**
     * Stops the timer.
     */
    public synchronized void stop() {
        if (status != ACTIVE) {
            throw new ClIllegalStateException(String.valueOf(status));
        }
        status = STOPPED;
    }

    /**
     * Restarts the timer. This does nothing if the task has been canceled.
     */
    public synchronized void restart() {
        if (status == CANCELED) {
            return;
        }
        status = ACTIVE;
        startNanos = System.nanoTime();
    }

    void expired() {
        timeoutTarget.expired();
    }

    boolean isRunning() {
        return running;
    }

    /**
     * Begins a run, unless one is in progress.
     *
     * @return {@code true} if the run has begun
     */
    synchronized boolean startRun() {
        if (running) {
            return false;
        }
        running = true;
        return true;
    }

    /**
     * Ends a run that {@link #startRun()} began. The next interval of a permanent task starts here. The status is
     * left as it is, so that a task stopped or canceled during the run stays so.
     */
    void endRun() {
        if (permanent) {
            startNanos = System.nanoTime();
        }
        running = false;
    }
}
