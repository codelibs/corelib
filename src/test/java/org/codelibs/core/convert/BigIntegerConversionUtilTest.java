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
public class BigIntegerConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToBigIntegerForEmptyString() throws Exception {
        assertNull(BigIntegerConversionUtil.toBigInteger(""));
    }

    public void testToBigInteger() throws Exception {
        final BigInteger big = new BigInteger("123456789012345678901234567890");
        assertNull(BigIntegerConversionUtil.toBigInteger(null));
        assertSame(big, BigIntegerConversionUtil.toBigInteger(big));
        assertEquals(BigInteger.TEN, BigIntegerConversionUtil.toBigInteger(Integer.valueOf(10)));
        assertEquals(BigInteger.valueOf(1000), BigIntegerConversionUtil.toBigInteger("1,000"));
        assertEquals(BigInteger.ONE, BigIntegerConversionUtil.toBigInteger(Boolean.TRUE));
        assertEquals(BigInteger.valueOf(1000), BigIntegerConversionUtil.toBigInteger(new Date(1000L)));
    }

    public void testToBigIntegerBeyondLongRange() throws Exception {
        final BigInteger big = new BigInteger("123456789012345678901234567890");
        assertEquals(big, BigIntegerConversionUtil.toBigInteger("123456789012345678901234567890"));
        assertEquals(big, BigIntegerConversionUtil.toBigInteger(new BigDecimal("123456789012345678901234567890.9")));
        assertEquals(new BigInteger("1000000000000000000000000000000"), BigIntegerConversionUtil.toBigInteger(1e30));
        assertEquals(BigInteger.valueOf(-1), BigIntegerConversionUtil.toBigInteger(-1.9f));
        assertThrows(NumberFormatException.class, () -> BigIntegerConversionUtil.toBigInteger(Double.NaN));
    }
}
