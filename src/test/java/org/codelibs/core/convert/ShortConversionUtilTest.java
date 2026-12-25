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
public class ShortConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToShort() throws Exception {
        assertEquals(Short.valueOf("1000"), ShortConversionUtil.toShort("1,000"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveShort() throws Exception {
        assertEquals(1000, ShortConversionUtil.toPrimitiveShort("1,000"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveShortForEmptyString() throws Exception {
        assertEquals(0, ShortConversionUtil.toPrimitiveShort(""));
    }

    /**
     * @throws Exception
     */
    public void testToShortForEmptyString() throws Exception {
        assertNull(ShortConversionUtil.toShort(""));
    }

    public void testToShortOutOfRange() throws Exception {
        for (final Object o : new Object[] { 40000, -32769L, 32768.0f, Double.NaN, BigInteger.valueOf(32768),
                new BigDecimal("1E1000000000"), new Date(1283820544000L) }) {
            assertThrows(String.valueOf(o), NumberFormatException.class, () -> ShortConversionUtil.toShort(o));
            assertThrows(String.valueOf(o), NumberFormatException.class, () -> ShortConversionUtil.toPrimitiveShort(o));
        }
    }

    public void testToShortTruncatesFraction() throws Exception {
        assertEquals(Short.valueOf((short) 32767), ShortConversionUtil.toShort(32767.9d));
        assertEquals(Short.valueOf((short) -32768), ShortConversionUtil.toShort(new BigDecimal("-32768.5")));
        assertEquals(Short.valueOf((short) 10), ShortConversionUtil.toShort(Long.valueOf(10)));
    }

    public void testToShortFromOtherTypes() throws Exception {
        assertNull(ShortConversionUtil.toShort(null));
        assertEquals((short) 0, ShortConversionUtil.toPrimitiveShort(null));
        assertEquals(Short.valueOf((short) 1), ShortConversionUtil.toShort(Boolean.TRUE));
        assertEquals((short) 0, ShortConversionUtil.toPrimitiveShort(Boolean.FALSE));
        assertEquals(Short.valueOf((short) 100), ShortConversionUtil.toShort(new Date(100L)));
        assertEquals((short) 100, ShortConversionUtil.toPrimitiveShort(new Date(100L)));
        assertEquals(Short.valueOf((short) 12), ShortConversionUtil.toShort(new StringBuilder("12")));
        assertEquals((short) 12, ShortConversionUtil.toPrimitiveShort(new StringBuilder("12")));
    }
}
