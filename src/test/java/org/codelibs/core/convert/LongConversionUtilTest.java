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
package org.codelibs.core.convert;

import static org.junit.Assert.assertThrows;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class LongConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToLong() throws Exception {
        assertEquals(Long.valueOf("1000"), LongConversionUtil.toLong("1,000"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveLong() throws Exception {
        assertEquals(1000, LongConversionUtil.toPrimitiveLong("1,000"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveLongForEmptyString() throws Exception {
        assertEquals(0, LongConversionUtil.toPrimitiveLong(""));
    }

    /**
     * @throws Exception
     */
    public void testToLongForEmptyString() throws Exception {
        assertNull(LongConversionUtil.toLong(""));
    }

    public void testToLongOutOfRange() throws Exception {
        for (final Object o : new Object[] { 1e30, -1e30, 9.223372036854775807E18, Double.NaN, BigInteger.ONE.shiftLeft(63),
                new BigDecimal("9223372036854775808"), new BigDecimal("1E1000000000") }) {
            assertThrows(String.valueOf(o), NumberFormatException.class, () -> LongConversionUtil.toLong(o));
            assertThrows(String.valueOf(o), NumberFormatException.class, () -> LongConversionUtil.toPrimitiveLong(o));
        }
    }

    public void testToLongAtTheLimits() throws Exception {
        assertEquals(Long.valueOf(Long.MIN_VALUE), LongConversionUtil.toLong(-9.223372036854775808E18));
        assertEquals(Long.valueOf(Long.MAX_VALUE), LongConversionUtil.toLong(new BigDecimal("9223372036854775807.9")));
        assertEquals(1L, LongConversionUtil.toPrimitiveLong(1.9d));
    }

    public void testToLongFromOtherTypes() throws Exception {
        assertNull(LongConversionUtil.toLong(null));
        assertEquals(Long.valueOf(1), LongConversionUtil.toLong(Boolean.TRUE));
        assertEquals(Long.valueOf(100), LongConversionUtil.toLong(new Date(100L)));
        assertEquals(10L, LongConversionUtil.toPrimitiveLong(Integer.valueOf(10)));
    }
}
