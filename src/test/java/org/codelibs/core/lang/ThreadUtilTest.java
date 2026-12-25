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
package org.codelibs.core.lang;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.codelibs.core.exception.InterruptedRuntimeException;
import org.junit.After;
import org.junit.Test;

/**
 * The tests interrupt the current thread first, so that nothing really waits.
 */
public class ThreadUtilTest {

    /**
     * Does not leave the interrupt status to the other tests.
     */
    @After
    public void tearDown() {
        Thread.interrupted();
    }

    /**
     *
     */
    @Test
    public void test_sleep() {
        Thread.currentThread().interrupt();
        assertThrows(InterruptedRuntimeException.class, () -> ThreadUtil.sleep(1000L));
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     *
     */
    @Test
    public void test_sleepQuietly() {
        Thread.currentThread().interrupt();
        ThreadUtil.sleepQuietly(1000L);
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * Nothing is done for zero and negative values, so the interrupt status is kept.
     */
    @Test
    public void test_sleep_notPositive() {
        Thread.currentThread().interrupt();
        ThreadUtil.sleep(0L);
        ThreadUtil.sleep(-1L);
        ThreadUtil.sleepQuietly(0L);
        ThreadUtil.sleepQuietly(-1L);
        assertTrue(Thread.currentThread().isInterrupted());
    }

}
