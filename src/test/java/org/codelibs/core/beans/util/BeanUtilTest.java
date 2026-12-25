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
package org.codelibs.core.beans.util;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Consumer;

import org.codelibs.core.beans.converter.DateConverter;
import org.codelibs.core.beans.converter.NumberConverter;
import org.codelibs.core.collection.LruHashMap;
import org.codelibs.core.exception.NullArgumentException;
import org.codelibs.core.misc.TimeZoneUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * @author higa
 */
public class BeanUtilTest {

    @After
    public void resetTimeZone() {
        TimeZoneUtil.setDefault(null);
    }

    @Before
    public void useJvmTimeZone() {
        // the expected values of these tests are in the time zone of the JVM
        TimeZoneUtil.setDefault(TimeZone::getDefault);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_BeanToBean() throws Exception {
        final MyClass src = new MyClass();
        src.setAaa("111");
        src.setCcc("333");

        final MyClass2 dest = new MyClass2();
        dest.setAaa("aaa");
        dest.setBbb("bbb");
        dest.setDdd("ddd");

        BeanUtil.copyBeanToBean(src, dest);
        assertThat(dest.getAaa(), is("111"));
        assertThat(dest.getBbb(), is(nullValue()));
        assertThat(dest.getDdd(), is("ddd"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_BeanToBean_ExcludeNull() throws Exception {
        final MyClass src = new MyClass();
        src.setAaa("111");
        src.setCcc("333");

        final MyClass2 dest = new MyClass2();
        dest.setAaa("aaa");
        dest.setBbb("bbb");
        dest.setDdd("ddd");

        BeanUtil.copyBeanToBean(src, dest, op -> op.excludeNull());
        assertThat(dest.getAaa(), is("111"));
        assertThat(dest.getBbb(), is("bbb"));
        assertThat(dest.getDdd(), is("ddd"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_BeanToMap() throws Exception {
        final HogeDto hoge = new HogeDto();
        hoge.setA("A");
        hoge.setB(true);
        hoge.setC(3);
        final Map<String, Object> map = new HashMap<>();
        BeanUtil.copyBeanToMap(hoge, map);
        assertThat(map, is(notNullValue()));
        assertThat(map.get("a"), is((Object) "A"));
        assertThat(map.get("b"), is((Object) true));
        assertThat(map.get("c"), is((Object) 3));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_MapToBean() throws Exception {
        final Map<String, Object> map = new HashMap<>();
        map.put("a", "A");
        map.put("b", true);
        map.put("c", 3);
        map.put("d", 1.4);
        final HogeDto hoge = new HogeDto();
        BeanUtil.copyMapToBean(map, hoge);
        assertThat(hoge.getA(), is("A"));
        assertThat(hoge.isB(), is(true));
        assertThat(hoge.getC(), is(3));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean() throws Exception {
        final SrcBean src = new SrcBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        src.ccc = "ccc";
        src.eee = "1";
        final DestBean dest = new DestBean();
        BeanUtil.copyBeanToBean(src, dest);
        assertThat(dest.bbb, is(nullValue()));
        assertThat(dest.ccc, is("ccc"));
        assertThat(dest.ddd, is(nullValue()));
        assertThat(dest.eee, is(1));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean_includes() throws Exception {
        final MyBean src = new MyBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        final MyBean dest = new MyBean();
        BeanUtil.copyBeanToBean(src, dest, op -> op.include(BeanNames.aaa()));
        assertThat(dest.aaa, is("aaa"));
        assertThat(dest.bbb, is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean_excludes() throws Exception {
        final MyBean src = new MyBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        final MyBean dest = new MyBean();
        BeanUtil.copyBeanToBean(src, dest, op -> op.exclude(BeanNames.bbb()));
        assertThat(dest.aaa, is("aaa"));
        assertThat(dest.bbb, is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean_null() throws Exception {
        final SrcBean src = new SrcBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        src.ccc = null;
        final DestBean dest = new DestBean();
        dest.ccc = "ccc";
        BeanUtil.copyBeanToBean(src, dest);
        assertThat(dest.ccc, is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean_excludesNull() throws Exception {
        final SrcBean src = new SrcBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        src.ccc = null;
        final DestBean dest = new DestBean();
        dest.ccc = "ccc";
        BeanUtil.copyBeanToBean(src, dest, op -> op.excludeNull());
        assertThat(dest.ccc, is("ccc"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean_whitespace() throws Exception {
        final SrcBean src = new SrcBean();
        src.ccc = " ";
        final DestBean dest = new DestBean();
        BeanUtil.copyBeanToBean(src, dest);
        assertThat(dest.ccc, is(" "));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean_excludesWhitespace() throws Exception {
        final SrcBean src = new SrcBean();
        src.ccc = " ";
        final DestBean dest = new DestBean();
        dest.ccc = "ccc";
        BeanUtil.copyBeanToBean(src, dest, op -> op.excludeWhitespace());
        assertThat(dest.ccc, is("ccc"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean_prefix() throws Exception {
        final SrcBean src = new SrcBean();
        src.search_eee$fff = "hoge";
        final DestBean dest = new DestBean();
        BeanUtil.copyBeanToBean(src, dest, op -> op.prefix(BeanNames.search_()));
        assertThat(dest.eee$fff, is("hoge"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToBean_converter() throws Exception {
        final Bean bean = new Bean();
        bean.aaa = "1,000";
        final Bean2 bean2 = new Bean2();
        BeanUtil.copyBeanToBean(bean, bean2, op -> op.converter(new NumberConverter("#,##0")));
        assertThat(bean2.aaa, is(Integer.valueOf(1000)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap() throws Exception {
        final SrcBean src = new SrcBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        src.ccc = "ccc";
        final Map<String, Object> dest = new HashMap<>();
        BeanUtil.copyBeanToMap(src, dest);
        assertThat(dest.get("aaa"), is((Object) "aaa"));
        assertThat(dest.get("bbb"), is(nullValue()));
        assertThat(dest.get("ccc"), is((Object) "ccc"));
        assertThat(dest.get("ddd"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_includes() throws Exception {
        final SrcBean src = new SrcBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        src.ccc = "ccc";
        final Map<String, Object> dest = new HashMap<>();
        BeanUtil.copyBeanToMap(src, dest, op -> op.include(BeanNames.aaa()));
        assertThat(dest.get("aaa"), is((Object) "aaa"));
        assertThat(dest.get("ccc"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_excludes() throws Exception {
        final SrcBean src = new SrcBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        src.ccc = "ccc";
        final Map<String, Object> dest = new HashMap<>();
        BeanUtil.copyBeanToMap(src, dest, op -> op.exclude(BeanNames.ccc()));
        assertThat(dest.get("aaa"), is((Object) "aaa"));
        assertThat(dest.get("ccc"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_null() throws Exception {
        final SrcBean src = new SrcBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        src.ccc = null;
        final Map<String, Object> dest = new HashMap<>();
        dest.put("ccc", "ccc");
        BeanUtil.copyBeanToMap(src, dest);
        assertThat(dest.get("ccc"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_excludesNull() throws Exception {
        final SrcBean src = new SrcBean();
        src.aaa = "aaa";
        src.bbb = "bbb";
        src.ccc = null;
        final Map<String, Object> dest = new HashMap<>();
        dest.put("ccc", "ccc");
        BeanUtil.copyBeanToMap(src, dest, op -> op.excludeNull());
        assertThat(dest.get("ccc"), is((Object) "ccc"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_whitespace() throws Exception {
        final SrcBean src = new SrcBean();
        src.ccc = " ";
        final Map<String, Object> dest = new HashMap<>();
        dest.put("ccc", "ccc");
        BeanUtil.copyBeanToMap(src, dest);
        assertThat(dest.get("ccc"), is((Object) " "));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_excludesWhitespace() throws Exception {
        final SrcBean src = new SrcBean();
        src.ccc = " ";
        final Map<String, Object> dest = new HashMap<>();
        dest.put("ccc", "ccc");
        BeanUtil.copyBeanToMap(src, dest, op -> op.excludeWhitespace());
        assertThat(dest.get("ccc"), is((Object) "ccc"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_prefix() throws Exception {
        final SrcBean src = new SrcBean();
        src.search_eee$fff = "hoge";
        final Map<String, Object> dest = new HashMap<>();
        BeanUtil.copyBeanToMap(src, dest, op -> op.prefix(BeanNames.search_()));
        assertThat(dest.get("eee.fff"), is((Object) "hoge"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_converter() throws Exception {
        final Bean bean = new Bean();
        bean.aaa = "1,000";
        final Map<String, Object> map = new HashMap<>();
        BeanUtil.copyBeanToMap(bean, map, op -> op.converter(new NumberConverter("#,##0")));
        assertEquals("1,000", map.get("aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_converter2() throws Exception {
        final Bean bean = new Bean();
        bean.aaa = "1,000";
        final Map<String, Object> map = new HashMap<>();
        BeanUtil.copyBeanToMap(bean, map, op -> op.converter(new NumberConverter("#,##0"), BeanNames.aaa()));
        assertThat(map.get("aaa"), is((Object) 1000L));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyBeanToMap_converter3() throws Exception {
        final Bean2 bean2 = new Bean2();
        bean2.aaa = Integer.valueOf(1000);
        final Map<String, Object> map = new HashMap<>();
        BeanUtil.copyBeanToMap(bean2, map, op -> op.converter(new NumberConverter("#,##0")));
        assertThat(map.get("aaa"), is((Object) "1,000"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_converter() throws Exception {
        final Map<String, Object> map = new HashMap<>();
        map.put("aaa", Integer.valueOf(1000));
        final Bean bean = new Bean();
        BeanUtil.copyMapToBean(map, bean, op -> op.converter(new NumberConverter("#,##0")));
        assertThat(bean.aaa, is((Object) "1,000"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_converter2() throws Exception {
        final Map<String, Object> map = new HashMap<>();
        map.put("aaa", "1,000");
        final Bean2 bean2 = new Bean2();
        BeanUtil.copyMapToBean(map, bean2, op -> op.converter(new NumberConverter("#,##0")));
        assertThat(bean2.aaa, is(Integer.valueOf(1000)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean() throws Exception {
        final Map<String, String> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", "bbb");
        src.put("ccc", "ccc");
        final DestBean dest = new DestBean();
        BeanUtil.copyMapToBean(src, dest);
        assertThat(dest.bbb, is("bbb"));
        assertThat(dest.ccc, is("ccc"));
        assertThat(dest.ddd, is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_includes() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", "bbb");
        src.put("ccc", "ccc");
        final DestBean dest = new DestBean();
        BeanUtil.copyMapToBean(src, dest, op -> op.include(BeanNames.bbb()));
        assertThat(dest.bbb, is("bbb"));
        assertThat(dest.ccc, is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_excludes() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", "bbb");
        src.put("ccc", "ccc");
        final DestBean dest = new DestBean();
        BeanUtil.copyMapToBean(src, dest, op -> op.exclude(BeanNames.ccc()));
        assertThat(dest.bbb, is("bbb"));
        assertThat(dest.ccc, is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_null() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", "bbb");
        src.put("ccc", null);
        final DestBean dest = new DestBean();
        dest.ccc = "ccc";
        BeanUtil.copyMapToBean(src, dest);
        assertThat(dest.ccc, is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_excludesNull() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", "bbb");
        src.put("ccc", null);
        final DestBean dest = new DestBean();
        dest.ccc = "ccc";
        BeanUtil.copyMapToBean(src, dest, op -> op.excludeNull());
        assertThat(dest.ccc, is("ccc"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_whitespace() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("ccc", " ");
        final DestBean dest = new DestBean();
        dest.ccc = "ccc";
        BeanUtil.copyMapToBean(src, dest);
        assertThat(dest.ccc, is(" "));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_excludesWhitespace() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("ccc", " ");
        final DestBean dest = new DestBean();
        dest.ccc = "ccc";
        BeanUtil.copyMapToBean(src, dest, op -> op.excludeWhitespace());
        assertThat(dest.ccc, is("ccc"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToBean_prefix() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("search_eee.fff", "hoge");
        final DestBean dest = new DestBean();
        BeanUtil.copyMapToBean(src, dest, op -> op.prefix(BeanNames.search_()));
        assertThat(dest.eee$fff, is("hoge"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", new Date(0));
        final Map<String, Object> dest = new HashMap<>();
        BeanUtil.copyMapToMap(src, dest);
        assertThat(dest.get("aaa"), is((Object) "aaa"));
        assertThat(dest.get("bbb"), is((Object) new Date(0)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_includes() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", "bbb");
        final Map<String, Object> dest = new HashMap<>();
        BeanUtil.copyMapToMap(src, dest, op -> op.include(BeanNames.aaa()));
        assertThat(dest.get("aaa"), is((Object) "aaa"));
        assertThat(dest.get("bbb"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_excludes() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", "bbb");
        final Map<String, Object> dest = new HashMap<>();
        BeanUtil.copyMapToMap(src, dest, op -> op.exclude(BeanNames.bbb()));
        assertThat(dest.get("aaa"), is((Object) "aaa"));
        assertThat(dest.get("bbb"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_null() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", null);
        final Map<String, Object> dest = new HashMap<>();
        dest.put("bbb", "bbb");
        BeanUtil.copyMapToMap(src, dest);
        assertThat(dest.get("bbb"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_excludesNull() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("aaa", "aaa");
        src.put("bbb", null);
        final Map<String, Object> dest = new HashMap<>();
        dest.put("bbb", "bbb");
        BeanUtil.copyMapToMap(src, dest, op -> op.excludeNull());
        assertThat(dest.get("bbb"), is((Object) "bbb"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_whitespace() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("bbb", " ");
        final Map<String, Object> dest = new HashMap<>();
        dest.put("bbb", "bbb");
        BeanUtil.copyMapToMap(src, dest);
        assertThat(dest.get("bbb"), is((Object) " "));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_excludesWhitespace() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("bbb", " ");
        final Map<String, Object> dest = new HashMap<>();
        dest.put("bbb", "bbb");
        BeanUtil.copyMapToMap(src, dest, op -> op.excludeWhitespace());
        assertThat(dest.get("bbb"), is((Object) "bbb"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_prefix() throws Exception {
        final Map<String, Object> src = new HashMap<>();
        src.put("search_eee.fff", "hoge");
        final Map<String, Object> dest = new HashMap<>();
        BeanUtil.copyMapToMap(src, dest, op -> op.prefix(BeanNames.search_()));
        assertThat(dest.get("eee.fff"), is((Object) "hoge"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_converter() throws Exception {
        final Map<String, Object> map = new HashMap<>();
        map.put("aaa", Integer.valueOf(1000));
        final Map<String, Object> map2 = new HashMap<>();
        BeanUtil.copyMapToMap(map, map2, op -> op.converter(new NumberConverter("#,##0")));
        assertEquals("1,000", map2.get("aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_converter2() throws Exception {
        final Map<String, Object> map = new HashMap<>();
        map.put("aaa", "1,000");
        final Map<String, Object> map2 = new HashMap<>();
        BeanUtil.copyMapToMap(map, map2, op -> op.converter(new NumberConverter("#,##0")));
        assertEquals("1,000", map2.get("aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopyMapToMap_converter3() throws Exception {
        final Map<String, Object> map = new HashMap<>();
        map.put("aaa", "1,000");
        final Map<String, Object> map2 = new HashMap<>();
        BeanUtil.copyMapToMap(map, map2, op -> op.converter(new NumberConverter("#,##0"), "aaa"));
        assertThat(map2.get("aaa"), is((Object) 1000L));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_BeanToNewMap() throws Exception {
        final HogeDto2 hoge = new HogeDto2();
        hoge.aaa = "1";
        hoge.search_bbb = "2";
        hoge.search_ccc$ddd = "3";
        final Map<String, Object> map = BeanUtil.copyBeanToNewMap(hoge);
        assertThat(map.size(), is(4));
        assertThat(map.get("aaa"), is((Object) "1"));
        assertThat(map.get("search_bbb"), is((Object) "2"));
        assertThat(map.get("search_ccc.ddd"), is((Object) "3"));
        assertThat(map.get("employee.name"), is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_BeanToNewMap_Prefix() throws Exception {
        final HogeDto2 hoge = new HogeDto2();
        hoge.aaa = "1";
        hoge.search_bbb = "2";
        hoge.search_ccc$ddd = "3";
        hoge.search_employee$name = "4";
        final Map<String, Object> map = BeanUtil.copyBeanToNewMap(hoge, op -> op.prefix("search_"));
        assertThat(map.size(), is(3));
        assertThat(map.get("bbb"), is((Object) "2"));
        assertThat(map.get("ccc.ddd"), is((Object) "3"));
        assertThat(map.get("employee.name"), is((Object) "4"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_beanToBean() throws Exception {
        final MyBean src = new MyBean();
        src.aaa = "aaa";
        final MyBean dest = new MyBean();
        BeanUtil.copyBeanToBean(src, dest);
        assertThat(dest.aaa, is("aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_beanToBean_converter() throws Exception {
        final MyBean src = new MyBean();
        src.aaa = "2008/01/17";
        final MyBean2 dest = new MyBean2();
        BeanUtil.copyBeanToBean(src, dest, op -> op.converter(new DateConverter("yyyy/MM/dd")));
        assertThat(dest.aaa.getTime(), is(java.sql.Date.valueOf("2008-01-17").getTime()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_beanToMap() throws Exception {
        final MyBean src = new MyBean();
        src.aaa = "aaa";
        final BeanMap dest = new BeanMap();
        BeanUtil.copyBeanToMap(src, dest);
        assertThat(dest.get("aaa"), is((Object) "aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_mapToBean() throws Exception {
        final BeanMap src = new BeanMap();
        src.put("aaa", "aaa");
        final MyBean dest = new MyBean();
        BeanUtil.copyMapToBean(src, dest);
        assertThat(dest.aaa, is("aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_mapToMap() throws Exception {
        final BeanMap src = new BeanMap();
        src.put("aaa", "aaa");
        final BeanMap dest = new BeanMap();
        BeanUtil.copyMapToMap(src, dest);
        assertThat(dest.get("aaa"), is((Object) "aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_beanToNewBean() throws Exception {
        final MyBean src = new MyBean();
        src.aaa = "aaa";
        final MyBean dest = BeanUtil.copyBeanToNewBean(src, MyBean.class);
        assertThat(dest.aaa, is("aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_beanToNewMap() throws Exception {
        final MyBean src = new MyBean();
        src.aaa = "aaa";
        final Map<String, Object> dest = BeanUtil.copyBeanToNewMap(src);
        assertThat(dest.get("aaa"), is((Object) "aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_beanToNewMap_specificClass() throws Exception {
        final MyBean src = new MyBean();
        src.aaa = "aaa";
        @SuppressWarnings("unchecked")
        final Map<String, Object> dest = BeanUtil.copyBeanToNewMap(src, HashMap.class);
        assertThat(dest.get("aaa"), is((Object) "aaa"));
        final BeanMap dest2 = BeanUtil.copyBeanToNewMap(src, BeanMap.class);
        assertThat(dest2.get("aaa"), is((Object) "aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_mapToNewBean() throws Exception {
        final BeanMap src = new BeanMap();
        src.put("aaa", "aaa");
        final MyBean dest = BeanUtil.copyMapToNewBean(src, MyBean.class);
        assertThat(dest.aaa, is("aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_mapToNewMap() throws Exception {
        final BeanMap src = new BeanMap();
        src.put("aaa", "aaa");
        final Map<String, Object> dest = BeanUtil.copyMapToNewMap(src);
        assertThat(dest.get("aaa"), is((Object) "aaa"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCopy_mapToNewMap_specificClass() throws Exception {
        final BeanMap src = new BeanMap();
        src.put("aaa", "aaa");
        @SuppressWarnings("unchecked")
        final Map<String, Object> dest = BeanUtil.copyMapToNewMap(src, HashMap.class);
        assertThat(dest.get("aaa"), is((Object) "aaa"));
        final BeanMap dest2 = BeanUtil.copyMapToNewMap(src, BeanMap.class);
        assertThat(dest2.get("aaa"), is((Object) "aaa"));
    }

    /**
     *
     */
    @Test
    public void testCopyMapToBean_SrcNull() {
        final NullArgumentException e = assertThrows(NullArgumentException.class, () -> BeanUtil.copyMapToBean(null, new Object()));
        assertThat(e.getMessage(), is("[ECL0008]argument[src] is null."));
    }

    /**
     *
     */
    @Test
    public void testCopyBeanToMap_DestNull() {
        final NullArgumentException e = assertThrows(NullArgumentException.class, () -> BeanUtil.copyBeanToMap(new Object(), null));
        assertThat(e.getMessage(), is("[ECL0008]argument[dest] is null."));
    }

    /**
     *
     */
    @Test
    public void testCopyBeanToNewBean_DestClassNull() {
        final NullArgumentException e =
                assertThrows(NullArgumentException.class, () -> BeanUtil.copyBeanToNewBean(new Object(), (Class<?>) null));
        assertThat(e.getMessage(), is("[ECL0008]argument[destClass] is null."));
    }

    /**
     *
     */
    @Test
    public void testCopyMapToNewBean_SrcNull() {
        final NullArgumentException e = assertThrows(NullArgumentException.class, () -> BeanUtil.copyMapToNewBean(null, Bean.class));
        assertThat(e.getMessage(), is("[ECL0008]argument[src] is null."));
    }

    /**
     * The default converters accept the formats that the property types accept.
     */
    @Test
    public void testCopyMapToBean_defaultDateTimeFormats() {
        final DateBean bean = new DateBean();
        BeanUtil.copyMapToBean(Map.of("date", "2020-01-02 03:04:05", "timestamp", "2020-01-02 03:04:05.123", "time", "13:34:56"), bean);
        assertThat(bean.date, is(new Date(Timestamp.valueOf("2020-01-02 03:04:05").getTime())));
        assertThat(bean.timestamp, is(Timestamp.valueOf("2020-01-02 03:04:05.123")));
        assertThat(bean.time, is(Time.valueOf("13:34:56")));
    }

    /**
     *
     */
    @Test
    public void testCopyMapToBean_defaultDateOnlyFormat() {
        final DateBean bean = new DateBean();
        BeanUtil.copyMapToBean(Map.of("date", "2020-01-02", "timestamp", "2020-01-02"), bean);
        final long midnight = java.sql.Date.valueOf("2020-01-02").getTime();
        assertThat(bean.date.getTime(), is(midnight));
        assertThat(bean.timestamp.getTime(), is(midnight));
    }

    /**
     * A name that is empty, or becomes empty without the prefix, is skipped.
     */
    @Test
    public void testCopyMapToBean_emptyName() {
        final Map<String, Object> src = new HashMap<>();
        src.put("", "v");
        src.put(null, "v");
        src.put("aaa", "1");
        final Bean dest = new Bean();
        BeanUtil.copyMapToBean(src, dest);
        assertThat(dest.aaa, is("1"));
    }

    /**
     *
     */
    @Test
    public void testCopyMapToBean_nameEqualToPrefix() {
        final Bean dest = new Bean();
        BeanUtil.copyMapToBean(Map.of("a", "1"), dest, op -> op.prefix("a"));
        assertThat(dest.aaa, is(nullValue()));
    }

    /**
     *
     */
    @Test
    public void testCopyBeanToBean_nameEqualToPrefix() {
        final Bean src = new Bean();
        src.aaa = "1";
        final Bean dest = new Bean();
        BeanUtil.copyBeanToBean(src, dest, op -> op.prefix("aaa"));
        assertThat(dest.aaa, is(nullValue()));
    }

    /**
     * Copying must not reorder an access-ordered map while it is iterated.
     */
    @Test
    public void testCopyMapToMap_accessOrderedMap() {
        final LruHashMap<String, Object> src = new LruHashMap<>(3);
        src.put("a", 1);
        src.put("b", 2);
        src.put("c", 3);
        assertThat(BeanUtil.copyMapToNewMap(src), is((Object) Map.of("a", 1, "b", 2, "c", 3)));
    }

    /**
     * A converter must not turn a String into the toString() of a date or number when the destination is a String.
     */
    @Test
    public void testCopyBeanToBean_converterForStringToString() {
        final Bean src = new Bean();
        final Bean dest = new Bean();
        src.aaa = "2020/01/02";
        BeanUtil.copyBeanToBean(src, dest, op -> op.dateConverter("yyyy/MM/dd", "aaa"));
        assertThat(dest.aaa, is("2020/01/02"));
        src.aaa = "1,000";
        BeanUtil.copyBeanToBean(src, dest, op -> op.numberConverter("#,##0", "aaa"));
        assertThat(dest.aaa, is("1,000"));
    }

    /**
     * A converter registered without property names also applies to a primitive destination.
     */
    @Test
    public void testCopyMapToBean_converterForPrimitive() {
        final HogeDto dest = new HogeDto();
        BeanUtil.copyMapToBean(Map.of("c", "12%"), dest, op -> op.numberConverter("0'%'"));
        assertThat(dest.getC(), is(12));
    }

    /**
     * A String can be copied to a property whose type is an interface.
     */
    @Test
    public void testCopyMapToBean_interfaceProperty() {
        final CharSequenceBean dest = new CharSequenceBean();
        BeanUtil.copyMapToBean(Map.of("aaa", "n"), dest);
        assertThat(dest.aaa, is((Object) "n"));
    }

    /**
     *
     */
    @Test
    public void testCopyBeanToBean_nullOption() {
        final NullArgumentException e = assertThrows(NullArgumentException.class,
                () -> BeanUtil.copyBeanToBean(new Bean(), new Bean(), (Consumer<CopyOptions>) null));
        assertThat(e.getMessage(), is("[ECL0008]argument[option] is null."));
    }

    /** */
    public static class DateBean {
        /** */
        public Date date;
        /** */
        public Timestamp timestamp;
        /** */
        public Time time;
    }

    /** */
    public static class CharSequenceBean {
        /** */
        public CharSequence aaa;
    }

    /**
     *
     */
    public static class HogeDto {

        private String a;

        private boolean b;

        private int c;

        /**
         * @return String
         */
        public String getA() {
            return a;
        }

        /**
         * @param a
         */
        public void setA(final String a) {
            this.a = a;
        }

        /**
         * @return boolean
         */
        public boolean isB() {
            return b;
        }

        /**
         * @param b
         */
        public void setB(final boolean b) {
            this.b = b;
        }

        /**
         * @return int
         */
        public int getC() {
            return c;
        }

        /**
         * @param c
         */
        public void setC(final int c) {
            this.c = c;
        }

    }

    /**
     *
     */
    public static class HogeDto2 {

        /**
         *
         */
        public String aaa;

        /**
         *
         */
        public String search_bbb;

        /**
         *
         */
        public String search_ccc$ddd;

        /**
         *
         */
        public String search_employee$name;

    }

    /**
     *
     */
    public static class MyClass {

        private String aaa;

        private String bbb;

        private String ccc;

        /**
         * @return Returns the aaa.
         */
        public String getAaa() {
            return aaa;
        }

        /**
         * @param aaa
         *            The aaa to set.
         */
        public void setAaa(final String aaa) {
            this.aaa = aaa;
        }

        /**
         * @return Returns the bbb.
         */
        public String getBbb() {
            return bbb;
        }

        /**
         * @param bbb
         *            The bbb to set.
         */
        public void setBbb(final String bbb) {
            this.bbb = bbb;
        }

        /**
         * @return Returns the ccc.
         */
        public String getCcc() {
            return ccc;
        }

        /**
         * @param ccc
         *            The ccc to set.
         */
        public void setCcc(final String ccc) {
            this.ccc = ccc;
        }

    }

    /**
     *
     */
    public static class MyClass2 {

        private String aaa;

        private String bbb;

        private String ddd;

        /**
         * @return Returns the aaa.
         */
        public String getAaa() {
            return aaa;
        }

        /**
         * @param aaa
         *            The aaa to set.
         */
        public void setAaa(final String aaa) {
            this.aaa = aaa;
        }

        /**
         * @return Returns the bbb.
         */
        public String getBbb() {
            return bbb;
        }

        /**
         * @param bbb
         *            The bbb to set.
         */
        public void setBbb(final String bbb) {
            this.bbb = bbb;
        }

        /**
         * @return Returns the ddd.
         */
        public String getDdd() {
            return ddd;
        }

        /**
         * @param ddd
         *            The ddd to set.
         */
        public void setDdd(final String ddd) {
            this.ddd = ddd;
        }

    }

    /**
     *
     */
    @SuppressWarnings("unused")
    public static class SrcBean {

        private String aaa;

        private String bbb;

        private String ccc;

        /**
         *
         */
        public String eee;

        /**
         *
         */
        public String search_eee$fff;

        /**
         * @return String
         */
        public String getAaa() {
            return aaa;
        }

        /**
         * @param aaa
         */
        public void setAaa(final String aaa) {
            this.aaa = aaa;
        }

        /**
         * @param bbb
         */
        public void setBbb(final String bbb) {
            this.bbb = bbb;
        }

        /**
         * @return String
         */
        public String getCcc() {
            return ccc;
        }

    }

    /**
     *
     */
    public static class DestBean {

        private String bbb;

        private String ccc;

        private String ddd;

        /**
         *
         */
        public int eee;

        /**
         *
         */
        public String eee$fff;

        /**
         * @param bbb
         */
        public void setBbb(final String bbb) {
            this.bbb = bbb;
        }

        /**
         * @param ccc
         */
        public void setCcc(final String ccc) {
            this.ccc = ccc;
        }

        /**
         * @return String
         */
        public String getDdd() {
            return ddd;
        }

        /**
         * @param ddd
         */
        public void setDdd(final String ddd) {
            this.ddd = ddd;
        }

    }

    /**
     *
     */
    public static class Bean {

        /**
         *
         */
        public String aaa;
    }

    /**
     *
     */
    public static class Bean2 {

        /**
         *
         */
        public Integer aaa;

    }

    /**
     * @author kato
     */
    public static class BeanNames {

        /**
         * CharSequenceを作成します。
         *
         * @param name
         * @return CharSequence
         */
        protected static CharSequence createCharSequence(final String name) {
            return new CharSequence() {

                @Override
                public String toString() {
                    return name;
                }

                @Override
                public char charAt(final int index) {
                    return name.charAt(index);
                }

                @Override
                public int length() {
                    return name.length();
                }

                @Override
                public CharSequence subSequence(final int start, final int end) {
                    return name.subSequence(start, end);
                }

            };
        }

        /**
         * @return CharSequence
         */
        public static CharSequence aaa() {
            return createCharSequence("aaa");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence bbb() {
            return createCharSequence("bbb");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence ccc() {
            return createCharSequence("ccc");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence hoge() {
            return createCharSequence("hoge");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence hoge2() {
            return createCharSequence("hoge2");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence hoge3() {
            return createCharSequence("hoge3");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence search_aaa() {
            return createCharSequence("search_aaa");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence abc_exclude() {
            return createCharSequence("abc_exclude");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence search_() {
            return createCharSequence("search_");
        }

        /**
         * @return CharSequence
         */
        public static CharSequence abc_() {
            return createCharSequence("abc_");
        }

    }

}
