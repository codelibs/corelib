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

import java.math.BigDecimal;

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class BooleanConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToBoolean() throws Exception {
        assertEquals("1", Boolean.TRUE, BooleanConversionUtil.toBoolean(Integer.valueOf(1)));
        assertEquals("2", Boolean.FALSE, BooleanConversionUtil.toBoolean(Integer.valueOf(0)));
        assertEquals("3", Boolean.FALSE, BooleanConversionUtil.toBoolean("0"));
        assertEquals("4", Boolean.TRUE, BooleanConversionUtil.toBoolean("1"));
        assertEquals("5", Boolean.TRUE, BooleanConversionUtil.toBoolean("2"));
        assertEquals("6", Boolean.TRUE, BooleanConversionUtil.toBoolean("true"));
        assertEquals("7", Boolean.FALSE, BooleanConversionUtil.toBoolean("false"));
        assertEquals("8", Boolean.TRUE, BooleanConversionUtil.toBoolean("fase")); // typo
    }

    public void testToBooleanForEmptyString() throws Exception {
        assertNull(BooleanConversionUtil.toBoolean(""));
        assertFalse(BooleanConversionUtil.toPrimitiveBoolean(""));
        assertFalse(BooleanConversionUtil.toPrimitiveBoolean(null));
    }

    public void testToBooleanForNumber() throws Exception {
        assertEquals(Boolean.TRUE, BooleanConversionUtil.toBoolean(0.5d));
        assertEquals(Boolean.TRUE, BooleanConversionUtil.toBoolean(new BigDecimal("0.1")));
        assertEquals(Boolean.TRUE, BooleanConversionUtil.toBoolean(4294967296L));
        assertEquals(Boolean.FALSE, BooleanConversionUtil.toBoolean(0.0d));
        assertEquals(Boolean.FALSE, BooleanConversionUtil.toBoolean(Double.NaN));
    }
}
