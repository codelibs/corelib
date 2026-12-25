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

import java.util.Date;

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class DoubleConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToDouble() throws Exception {
        assertEquals(Double.valueOf("1000.5"), DoubleConversionUtil.toDouble("1,000.5"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveDouble() throws Exception {
        assertEquals(1000.5, DoubleConversionUtil.toPrimitiveDouble("1,000.5"), 0);
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveDoubleForEmptyString() throws Exception {
        assertEquals(0, DoubleConversionUtil.toPrimitiveDouble(""), 0);
    }

    /**
     * @throws Exception
     */
    public void testToDoubleForEmptyString() throws Exception {
        assertNull(DoubleConversionUtil.toDouble(""));
    }

    public void testToDoubleForBoolean() throws Exception {
        assertEquals(Double.valueOf(1), DoubleConversionUtil.toDouble(Boolean.TRUE));
        assertEquals(0d, DoubleConversionUtil.toPrimitiveDouble(Boolean.FALSE), 0);
        assertEquals(1d, DoubleConversionUtil.toPrimitiveDouble(Boolean.TRUE), 0);
    }

    public void testToDoubleFromOtherTypes() throws Exception {
        assertNull(DoubleConversionUtil.toDouble(null));
        assertEquals(0d, DoubleConversionUtil.toPrimitiveDouble(null), 0);
        assertEquals(Double.valueOf(10), DoubleConversionUtil.toDouble(Integer.valueOf(10)));
        assertEquals(Double.valueOf(1000), DoubleConversionUtil.toDouble(new Date(1000L)));
        assertEquals(1000d, DoubleConversionUtil.toPrimitiveDouble(new Date(1000L)), 0);
        assertEquals(12d, DoubleConversionUtil.toPrimitiveDouble(new StringBuilder("12")), 0);
    }
}
