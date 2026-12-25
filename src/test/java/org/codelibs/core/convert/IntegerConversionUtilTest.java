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
public class IntegerConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToInteger() throws Exception {
        assertEquals(Integer.valueOf("1000"), IntegerConversionUtil.toInteger("1,000"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveInt() throws Exception {
        assertEquals(1000, IntegerConversionUtil.toPrimitiveInt("1,000"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveIntForEmptyString() throws Exception {
        assertEquals(0, IntegerConversionUtil.toPrimitiveInt(""));
    }

    /**
     * @throws Exception
     */
    public void testToIntegerForEmptyString() throws Exception {
        assertNull(IntegerConversionUtil.toInteger(""));
    }

    public void testToIntegerOutOfRange() throws Exception {
        for (final Object o : new Object[] { 3000000000L, 2147483648.0d, -2147483649L, Double.NaN, Double.POSITIVE_INFINITY,
                BigInteger.valueOf(2147483648L), new BigDecimal("1E1000000000"), new Date(1283820544000L) }) {
            assertThrows(String.valueOf(o), NumberFormatException.class, () -> IntegerConversionUtil.toInteger(o));
            assertThrows(String.valueOf(o), NumberFormatException.class, () -> IntegerConversionUtil.toPrimitiveInt(o));
        }
    }

    public void testToIntegerTruncatesFraction() throws Exception {
        assertEquals(Integer.valueOf(2147483647), IntegerConversionUtil.toInteger(2147483647.9d));
        assertEquals(Integer.valueOf(-2147483648), IntegerConversionUtil.toInteger(new BigDecimal("-2147483648.5")));
        assertEquals(Integer.valueOf(10), IntegerConversionUtil.toInteger(Long.valueOf(10)));
    }

    public void testToIntegerFromOtherTypes() throws Exception {
        assertNull(IntegerConversionUtil.toInteger(null));
        assertEquals(0, IntegerConversionUtil.toPrimitiveInt(null));
        assertEquals(Integer.valueOf(1), IntegerConversionUtil.toInteger(Boolean.TRUE));
        assertEquals(0, IntegerConversionUtil.toPrimitiveInt(Boolean.FALSE));
        assertEquals(Integer.valueOf(100), IntegerConversionUtil.toInteger(new Date(100L)));
        assertEquals(100, IntegerConversionUtil.toPrimitiveInt(new Date(100L)));
        assertEquals(Integer.valueOf(12), IntegerConversionUtil.toInteger(new StringBuilder("12")));
        assertEquals(12, IntegerConversionUtil.toPrimitiveInt(new StringBuilder("12")));
    }
}
