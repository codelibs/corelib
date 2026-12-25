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
public class ByteConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToByte() throws Exception {
        assertEquals(Byte.valueOf("100"), ByteConversionUtil.toByte("100"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveByte() throws Exception {
        assertEquals(100, ByteConversionUtil.toPrimitiveByte("100"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveByte_emptyString() throws Exception {
        assertEquals(0, ByteConversionUtil.toPrimitiveByte(""));
    }

    /**
     * @throws Exception
     */
    public void testToByteForEmptyString() throws Exception {
        assertNull(ByteConversionUtil.toByte(""));
    }

    public void testToByteOutOfRange() throws Exception {
        for (final Object o : new Object[] { 300, 3000000000L, -129, 128.0d, Double.NaN, BigInteger.valueOf(128),
                new BigDecimal("1E1000000000"), new Date(1283820544000L) }) {
            assertThrows(String.valueOf(o), NumberFormatException.class, () -> ByteConversionUtil.toByte(o));
            assertThrows(String.valueOf(o), NumberFormatException.class, () -> ByteConversionUtil.toPrimitiveByte(o));
        }
    }

    public void testToByteTruncatesFraction() throws Exception {
        assertEquals(Byte.valueOf((byte) 127), ByteConversionUtil.toByte(127.9d));
        assertEquals(Byte.valueOf((byte) -128), ByteConversionUtil.toByte(new BigDecimal("-128.5")));
        assertEquals(Byte.valueOf((byte) 10), ByteConversionUtil.toByte(Long.valueOf(10)));
    }

    public void testToByteFromOtherTypes() throws Exception {
        assertNull(ByteConversionUtil.toByte(null));
        assertEquals((byte) 0, ByteConversionUtil.toPrimitiveByte(null));
        assertEquals(Byte.valueOf((byte) 1), ByteConversionUtil.toByte(Boolean.TRUE));
        assertEquals((byte) 0, ByteConversionUtil.toPrimitiveByte(Boolean.FALSE));
        assertEquals(Byte.valueOf((byte) 100), ByteConversionUtil.toByte(new Date(100L)));
        assertEquals((byte) 100, ByteConversionUtil.toPrimitiveByte(new Date(100L)));
        assertEquals(Byte.valueOf((byte) 12), ByteConversionUtil.toByte(new StringBuilder("12")));
        assertEquals((byte) 12, ByteConversionUtil.toPrimitiveByte(new StringBuilder("12")));
    }
}
