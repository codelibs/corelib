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
import java.sql.Timestamp;
import java.util.Date;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import junit.framework.TestCase;
import org.codelibs.core.misc.LocaleUtil;

/**
 * @author shot
 *
 */
public class NumberConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testConvertNumber_byte() throws Exception {
        assertEquals(Byte.valueOf("1"), NumberConversionUtil.convertNumber(Byte.class, "1"));
    }

    /**
     * @throws Exception
     */
    public void testConvertNumber_primitiveWrapper() throws Exception {
        assertEquals(Byte.valueOf("1"), NumberConversionUtil.convertPrimitiveWrapper(byte.class, "1"));
        assertEquals(Byte.valueOf("0"), NumberConversionUtil.convertPrimitiveWrapper(byte.class, null));
    }

    /**
     * @throws Exception
     */
    public void testFindFractionDelimeter() throws Exception {
        final String delim = NumberConversionUtil.findDecimalSeparator(Locale.JAPAN);
        assertEquals(".", delim);
    }

    /**
     * @throws Exception
     */
    public void testFindFractionDelimeter2() throws Exception {
        final String delim = NumberConversionUtil.findDecimalSeparator(Locale.FRANCE);
        assertEquals(",", delim);
    }

    /**
     * @throws Exception
     */
    public void testFindFractionDelimeter3() throws Exception {
        final String delim = NumberConversionUtil.findDecimalSeparator(null);
        final char c = new DecimalFormatSymbols(LocaleUtil.getDefault()).getDecimalSeparator();
        assertEquals(Character.toString(c), delim);
    }

    /**
     * @throws Exception
     */
    public void testFindIntegerDelimeter() throws Exception {
        final String delim = NumberConversionUtil.findGroupingSeparator(Locale.JAPAN);
        assertEquals(",", delim);
    }

    /**
     * @throws Exception
     */
    public void testFindIntegerDelimeter2() throws Exception {
        final String delim = NumberConversionUtil.findGroupingSeparator(Locale.GERMANY);
        assertEquals(".", delim);
    }

    /**
     * @throws Exception
     */
    public void testFindIntegerDelimeter3() throws Exception {
        final String delim = NumberConversionUtil.findGroupingSeparator(null);
        final char c = new DecimalFormatSymbols(LocaleUtil.getDefault()).getGroupingSeparator();
        assertEquals(Character.toString(c), delim);
    }

    /**
     * @throws Exception
     */
    public void testRemoveDelimeter() throws Exception {
        assertEquals("1000000.234", NumberConversionUtil.removeDelimeter("1,000,000.234", Locale.JAPAN));
    }

    public void testConvertNumber_types() throws Exception {
        assertEquals(Short.valueOf("1"), NumberConversionUtil.convertNumber(Short.class, "1"));
        assertEquals(Integer.valueOf("1"), NumberConversionUtil.convertNumber(Integer.class, "1"));
        assertEquals(Long.valueOf("1"), NumberConversionUtil.convertNumber(Long.class, "1"));
        assertEquals(Float.valueOf("1"), NumberConversionUtil.convertNumber(Float.class, "1"));
        assertEquals(Double.valueOf("1"), NumberConversionUtil.convertNumber(Double.class, "1"));
        assertEquals(BigInteger.ONE, NumberConversionUtil.convertNumber(BigInteger.class, "1"));
        assertEquals(BigDecimal.ONE, NumberConversionUtil.convertNumber(BigDecimal.class, "1"));
        assertEquals("1", NumberConversionUtil.convertNumber(String.class, "1"));
    }

    public void testConvertPrimitiveWrapper_types() throws Exception {
        assertEquals(Short.valueOf("0"), NumberConversionUtil.convertPrimitiveWrapper(short.class, ""));
        assertEquals(Integer.valueOf("0"), NumberConversionUtil.convertPrimitiveWrapper(int.class, ""));
        assertEquals(Long.valueOf("0"), NumberConversionUtil.convertPrimitiveWrapper(long.class, null));
        assertEquals(Float.valueOf("0"), NumberConversionUtil.convertPrimitiveWrapper(float.class, null));
        assertEquals(Double.valueOf("0"), NumberConversionUtil.convertPrimitiveWrapper(double.class, null));
        assertEquals(Boolean.FALSE, NumberConversionUtil.convertPrimitiveWrapper(boolean.class, ""));
    }

    public void testConvertNumber_outOfRange() throws Exception {
        assertThrows(NumberFormatException.class, () -> NumberConversionUtil.convertNumber(Integer.class, 3000000000L));
        assertThrows(NumberFormatException.class, () -> NumberConversionUtil.convertPrimitiveWrapper(byte.class, 300));
    }

    /**
     * A Date is formatted with the locale of LocaleUtil, not the one of the JVM.
     *
     * @throws Exception
     */
    public void testDateWithPatternUsesLocaleUtil() throws Exception {
        final Date date = Timestamp.valueOf("2010-09-07 11:49:10");
        final Locale original = Locale.getDefault();
        final Locale format = Locale.getDefault(Locale.Category.FORMAT);
        final Locale display = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            // Buddhist calendar
            Locale.setDefault(Locale.of("th", "TH"));
            assertEquals(Byte.valueOf((byte) 10), ByteConversionUtil.toByte(date, "yy"));
            assertEquals((byte) 10, ByteConversionUtil.toPrimitiveByte(date, "yy"));
            assertEquals(Short.valueOf((short) 2010), ShortConversionUtil.toShort(date, "yyyy"));
            assertEquals((short) 2010, ShortConversionUtil.toPrimitiveShort(date, "yyyy"));
            assertEquals(Integer.valueOf(2010), IntegerConversionUtil.toInteger(date, "yyyy"));
            assertEquals(2010, IntegerConversionUtil.toPrimitiveInt(date, "yyyy"));
            assertEquals(Long.valueOf(20100907), LongConversionUtil.toLong(date, "yyyyMMdd"));
            assertEquals(20100907L, LongConversionUtil.toPrimitiveLong(date, "yyyyMMdd"));
            assertEquals(Float.valueOf(2010), FloatConversionUtil.toFloat(date, "yyyy"));
            assertEquals(2010f, FloatConversionUtil.toPrimitiveFloat(date, "yyyy"), 0);
            assertEquals(Double.valueOf(2010), DoubleConversionUtil.toDouble(date, "yyyy"));
            assertEquals(2010d, DoubleConversionUtil.toPrimitiveDouble(date, "yyyy"), 0);
            assertEquals(BigDecimal.valueOf(2010), BigDecimalConversionUtil.toBigDecimal(date, "yyyy"));
            assertEquals(BigInteger.valueOf(2010), BigIntegerConversionUtil.toBigInteger(date, "yyyy"));
        } finally {
            Locale.setDefault(original);
            Locale.setDefault(Locale.Category.FORMAT, format);
            Locale.setDefault(Locale.Category.DISPLAY, display);
        }
    }
}
