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
public class FloatConversionUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testToFloat() throws Exception {
        assertEquals(Float.valueOf("1000.5"), FloatConversionUtil.toFloat("1,000.5"));
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveFloat() throws Exception {
        assertEquals(1000.5, FloatConversionUtil.toPrimitiveFloat("1,000.5"), 0);
    }

    /**
     * @throws Exception
     */
    public void testToPrimitiveFloatForEmptyString() throws Exception {
        assertEquals(0, FloatConversionUtil.toPrimitiveFloat(""), 0);
    }

    /**
     * @throws Exception
     */
    public void testToFloatForEmptyString() throws Exception {
        assertNull(FloatConversionUtil.toFloat(""));
    }

    public void testToFloatForBoolean() throws Exception {
        assertEquals(Float.valueOf(1), FloatConversionUtil.toFloat(Boolean.TRUE));
        assertEquals(0f, FloatConversionUtil.toPrimitiveFloat(Boolean.FALSE), 0);
        assertEquals(1f, FloatConversionUtil.toPrimitiveFloat(Boolean.TRUE), 0);
    }

    public void testToFloatFromOtherTypes() throws Exception {
        assertNull(FloatConversionUtil.toFloat(null));
        assertEquals(0f, FloatConversionUtil.toPrimitiveFloat(null), 0);
        assertEquals(Float.valueOf(10), FloatConversionUtil.toFloat(Integer.valueOf(10)));
        assertEquals(Float.valueOf(1000), FloatConversionUtil.toFloat(new Date(1000L)));
        assertEquals(1000f, FloatConversionUtil.toPrimitiveFloat(new Date(1000L)), 0);
        assertEquals(12f, FloatConversionUtil.toPrimitiveFloat(new StringBuilder("12")), 0);
    }
}
