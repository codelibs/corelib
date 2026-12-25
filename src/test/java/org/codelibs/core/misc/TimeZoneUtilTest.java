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
package org.codelibs.core.misc;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.TimeZone;

import org.junit.After;
import org.junit.Test;

/**
 * Tests for {@link TimeZoneUtil}.
 */
public class TimeZoneUtilTest {

    @After
    public void tearDown() {
        TimeZoneUtil.setDefault(null);
    }

    @Test
    public void testGetDefault() {
        assertThat(TimeZoneUtil.getDefault().getID(), is("UTC"));
        TimeZoneUtil.setDefault(() -> TimeZone.getTimeZone("Asia/Tokyo"));
        assertThat(TimeZoneUtil.getDefault().getID(), is("Asia/Tokyo"));
        TimeZoneUtil.setDefault(() -> null);
        assertThat(TimeZoneUtil.getDefault().getID(), is("UTC"));
    }

}
