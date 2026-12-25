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
package org.codelibs.core.beans.impl;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.io.IOException;
import java.lang.module.Configuration;
import java.lang.module.ModuleFinder;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Set;
import java.util.TimeZone;

import javax.tools.ToolProvider;

import org.codelibs.core.beans.BeanDesc;
import org.codelibs.core.beans.PropertyDesc;
import org.codelibs.core.beans.factory.BeanDescFactory;
import org.codelibs.core.beans.impl.sub.MogeBean;
import org.codelibs.core.beans.impl.sub.MogeBeanFactory;
import org.codelibs.core.exception.BeanMethodSetAccessibleFailureException;
import org.codelibs.core.exception.ClIllegalArgumentException;
import org.codelibs.core.exception.IllegalPropertyRuntimeException;
import org.codelibs.core.misc.TimeZoneUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * @author higa
 *
 */
public class PropertyDescImplTest {

    @After
    public void resetTimeZone() {
        TimeZoneUtil.setDefault(null);
    }

    @Before
    public void useJvmTimeZone() {
        // the expected values of these tests are in the time zone of the JVM
        TimeZoneUtil.setDefault(TimeZone::getDefault);
    }

    /** */
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * @throws Exception
     */
    @Test
    public void testSetValue() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("fff");
        propDesc.setValue(myBean, new BigDecimal(2));
        assertThat(myBean.getFff(), is(2));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSetValue_null() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("fff");
        propDesc.setValue(myBean, null);
        assertThat(myBean.getFff(), is(0));
    }

    /**
     * @throws Exception
     */
    @Test(expected = IllegalPropertyRuntimeException.class)
    public void testSetValue_notWritable() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("aaa");
        propDesc.setValue(myBean, null);
    }

    /**
     * @throws Exception
     */
    @Test(expected = IllegalPropertyRuntimeException.class)
    public void testSetValue_notWritableWithField() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("jjj");
        propDesc.setValue(myBean, null);
    }

    /**
     * @throws Exception
     */
    @Test(expected = IllegalPropertyRuntimeException.class)
    public void testSetValue_invalidType() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("url");
        propDesc.setValue(myBean, new Object());
    }

    /**
     * @throws Exception
     */
    @Test(expected = IllegalPropertyRuntimeException.class)
    public void testGetValue_notReable() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("iii");
        propDesc.getValue(myBean);
    }

    /**
     * @throws Exception
     */
    @Test(expected = IllegalPropertyRuntimeException.class)
    public void testGetValue_notReableWithField() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("kkk");
        propDesc.getValue(myBean);
    }

    /**
     * @throws Exception
     */
    @Test(expected = IllegalPropertyRuntimeException.class)
    public void testSetIllegalValue() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("fff");
        propDesc.setValue(myBean, "hoge");
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSetBigDecimalValue() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("ggg");
        propDesc.setValue(myBean, Integer.valueOf(1));
        assertThat(myBean.getGgg(), is(new BigDecimal(1)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSetTimestampValue() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("hhh");
        propDesc.setValue(myBean, "2024-06-20 12:08:00");
        assertThat(myBean.getHhh(), is(Timestamp.valueOf("2024-06-20 12:08:00")));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSetCalendarValue() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("cal");
        final Date date = new Date();
        propDesc.setValue(myBean, date);
        assertThat(myBean.getCal().getTime(), is(date));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSetIntegerValueToString() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("str");
        propDesc.setValue(myBean, Integer.valueOf(1));
        assertThat(myBean.str, is("1"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSetNullToString() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("str");
        propDesc.setValue(myBean, null);
        assertThat(myBean.str, is(nullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testConvertWithStringConstructor() throws Exception {
        final MyBean myBean = new MyBean();
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("URL");
        propDesc.setValue(myBean, "http://www.seasar.org");
        assertThat(myBean.getURL().toString(), is("http://www.seasar.org"));
    }

    /**
     *
     */
    @Test
    public void testConvertWithString() {
        final BeanDesc beanDesc = BeanDescFactory.getBeanDesc(MyDto.class);
        final PropertyDesc pd = beanDesc.getPropertyDesc("myEnum");
        final MyDto dto = new MyDto();
        pd.setValue(dto, "ONE");
        assertEquals(MyEnum.ONE, dto.myEnum);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetBeanDesc() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("URL");
        assertThat(propDesc.getBeanDesc(), is(notNullValue()));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testPackagePrivateBean() throws Exception {
        final MogeBean moge = MogeBeanFactory.create("moge");
        final BeanDesc beanDesc = new BeanDescImpl(moge.getClass());
        final PropertyDesc propDesc = beanDesc.getPropertyDesc("name");
        assertThat(propDesc, is(notNullValue()));
        assertThat((String) propDesc.getValue(moge), is("moge"));
    }

    /**
     * A public final field must not be overwritten.
     */
    @Test
    public void testPublicFinalField() {
        final PropertyDesc pd = BeanDescFactory.getBeanDesc(FinalFieldBean.class).getPropertyDesc("x");
        final FinalFieldBean bean = new FinalFieldBean();
        assertThat(pd.isReadable(), is(true));
        assertThat(pd.isWritable(), is(false));
        assertThrows(IllegalPropertyRuntimeException.class, () -> pd.setValue(bean, "new"));
        assertThat(bean.x, is("orig"));
    }

    /**
     * The failure to make an accessor accessible must be reported as such.
     *
     * @throws Exception
     */
    @Test
    public void testAccessorThatCannotBeMadeAccessible() throws Exception {
        final Class<?> clazz = loadClassOfClosedPackage();
        assertThrows(BeanMethodSetAccessibleFailureException.class, () -> new BeanDescImpl(clazz));
    }

    /**
     * Compiles and loads a public class in a package that its named module does not export.
     */
    private Class<?> loadClassOfClosedPackage() throws IOException, ClassNotFoundException {
        final Path root = temporaryFolder.getRoot().toPath();
        final Path module = Files.writeString(root.resolve("module-info.java"), "module closed {}");
        final Path source = Files.createDirectories(root.resolve("closed")).resolve("Closed.java");
        Files.writeString(source, "package closed; public class Closed { public String getName() { return null; } }");
        final Path classes = root.resolve("classes");
        final int result =
                ToolProvider.getSystemJavaCompiler().run(null, null, null, "-d", classes.toString(), module.toString(), source.toString());
        assertThat(result, is(0));
        final Configuration configuration =
                ModuleLayer.boot().configuration().resolve(ModuleFinder.of(classes), ModuleFinder.of(), Set.of("closed"));
        final ModuleLayer layer = ModuleLayer.boot().defineModulesWithOneLoader(configuration, ClassLoader.getSystemClassLoader());
        return layer.findLoader("closed").loadClass("closed.Closed");
    }

    /**
     *
     */
    @Test
    public void testTemporalTypes() {
        final TemporalBean bean = new TemporalBean();
        set(bean, "localDate", "2020-01-02");
        set(bean, "localDateTime", "2020-01-02T03:04:05");
        set(bean, "localTime", "03:04:05");
        set(bean, "instant", "2020-01-02T03:04:05Z");
        set(bean, "offsetDateTime", "2020-01-02T03:04:05+09:00");
        set(bean, "zonedDateTime", "2020-01-02T03:04:05+09:00[Asia/Tokyo]");
        assertThat(bean.localDate, is(LocalDate.of(2020, 1, 2)));
        assertThat(bean.localDateTime, is(LocalDateTime.of(2020, 1, 2, 3, 4, 5)));
        assertThat(bean.localTime, is(LocalTime.of(3, 4, 5)));
        assertThat(bean.instant, is(Instant.parse("2020-01-02T03:04:05Z")));
        assertThat(bean.offsetDateTime, is(OffsetDateTime.parse("2020-01-02T03:04:05+09:00")));
        assertThat(bean.zonedDateTime, is(ZonedDateTime.parse("2020-01-02T03:04:05+09:00[Asia/Tokyo]")));

        set(bean, "localDate", Timestamp.valueOf("2021-02-03 04:05:06"));
        assertThat(bean.localDate, is(LocalDate.of(2021, 2, 3)));
        set(bean, "localDate", "");
        assertThat(bean.localDate, is(nullValue()));
    }

    /**
     *
     */
    @Test
    public void testTemporalValuesIntoDateTypes() {
        final TemporalBean bean = new TemporalBean();
        final LocalDateTime dateTime = LocalDateTime.of(2020, 1, 2, 3, 4, 5, 123456789);
        final Instant instant = dateTime.atZone(ZoneId.systemDefault()).toInstant();
        set(bean, "date", LocalDate.of(2020, 1, 2));
        assertThat(bean.date, is(new Date(Timestamp.valueOf("2020-01-02 00:00:00").getTime())));
        set(bean, "date", instant);
        assertThat(bean.date, is(new Date(instant.toEpochMilli())));
        set(bean, "timestamp", dateTime);
        assertThat(bean.timestamp, is(Timestamp.valueOf("2020-01-02 03:04:05.123456789")));
        set(bean, "timestamp", OffsetDateTime.ofInstant(instant, ZoneId.of("UTC")));
        assertThat(bean.timestamp, is(Timestamp.valueOf("2020-01-02 03:04:05.123456789")));
        set(bean, "sqlDate", ZonedDateTime.ofInstant(instant, ZoneId.systemDefault()));
        assertThat(bean.sqlDate.toString(), is("2020-01-02"));
        set(bean, "time", LocalTime.of(3, 4, 5));
        assertThat(bean.time, is(Time.valueOf("03:04:05")));
    }

    /**
     *
     */
    @Test
    public void testCharProperties() {
        final CharBean bean = new CharBean();
        set(bean, "c", "x");
        set(bean, "w", "y");
        assertThat(bean.c, is('x'));
        assertThat(bean.w, is(Character.valueOf('y')));
        set(bean, "c", null);
        set(bean, "w", "");
        assertThat(bean.c, is('\0'));
        assertThat(bean.w, is(nullValue()));
        set(bean, "c", Character.valueOf('z'));
        assertThat(bean.c, is('z'));
        assertThrows(IllegalPropertyRuntimeException.class, () -> set(bean, "c", "ab"));
        assertThrows(IllegalPropertyRuntimeException.class, () -> set(bean, "w", "ab"));
    }

    /**
     *
     */
    @Test
    public void testSetCalendarValueFromString() {
        final MyBean myBean = new MyBean();
        set(myBean, "cal", "2020-01-02");
        assertThat(myBean.getCal().getTimeInMillis(), is(java.sql.Date.valueOf("2020-01-02").getTime()));
    }

    /**
     * Errors of accessors are not wrapped.
     */
    @Test
    public void testErrorOfAccessor() {
        final PropertyDesc pd = BeanDescFactory.getBeanDesc(ErrorBean.class).getPropertyDesc("boom");
        final ErrorBean bean = new ErrorBean();
        assertThrows(StackOverflowError.class, () -> pd.getValue(bean));
        assertThrows(AssertionError.class, () -> pd.setValue(bean, "x"));
    }

    /**
     * The exception of a setter is kept as the cause, and the value is shown as it is.
     */
    @Test
    public void testExceptionOfSetter() {
        final FailingSetter bean = new FailingSetter();
        final IllegalPropertyRuntimeException e = assertThrows(IllegalPropertyRuntimeException.class, () -> set(bean, "number", 1234567L));
        assertThat(e.getCause(), is(instanceOf(ClIllegalArgumentException.class)));
        assertThat(e.getCause().getCause().getMessage(), is("root cause in setter"));
        assertThat(e.getCause().getMessage().contains("value(1234567)"), is(true));
    }

    private static void set(final Object bean, final String propertyName, final Object value) {
        BeanDescFactory.getBeanDesc(bean.getClass()).getPropertyDesc(propertyName).setValue(bean, value);
    }

    /** */
    public static class FinalFieldBean {
        /** */
        public final String x = new String("orig");
    }

    /** */
    public static class TemporalBean {
        /** */
        public LocalDate localDate;
        /** */
        public LocalDateTime localDateTime;
        /** */
        public LocalTime localTime;
        /** */
        public Instant instant;
        /** */
        public OffsetDateTime offsetDateTime;
        /** */
        public ZonedDateTime zonedDateTime;
        /** */
        public Date date;
        /** */
        public Timestamp timestamp;
        /** */
        public java.sql.Date sqlDate;
        /** */
        public Time time;
    }

    /** */
    public static class CharBean {
        /** */
        public char c;
        /** */
        public Character w;
    }

    /** */
    public static class ErrorBean {
        public String getBoom() {
            throw new StackOverflowError("boom");
        }

        public void setBoom(final String boom) {
            throw new AssertionError(boom);
        }
    }

    /** */
    public static class FailingSetter {
        public void setNumber(final Long number) {
            throw new IllegalStateException("root cause in setter");
        }
    }

    /**
     *
     */
    public static class MyBean {

        private int fff_;

        private BigDecimal ggg_;

        private Timestamp hhh_;

        private String jjj;

        String kkk;

        private URL url_;

        private Calendar cal;

        /**
         *
         */
        public String str;

        /**
         * @return String
         */
        public String getAaa() {
            return null;
        }

        /**
         * @param a
         * @return String
         */
        public String getBbb(final Object a) {
            return null;
        }

        /**
         * @return boolean
         */
        public boolean isCCC() {
            return true;
        }

        /**
         * @return Object
         */
        public Object isDdd() {
            return null;
        }

        /**
         * @return String
         */
        public String getEee() {
            return null;
        }

        /**
         * @param eee
         */
        public void setEee(final String eee) {
        }

        /**
         * @return int
         */
        public int getFff() {
            return fff_;
        }

        /**
         * @param fff
         */
        public void setFff(final int fff) {
            fff_ = fff;
        }

        /**
         * @return String
         */
        public String getJjj() {
            return jjj;
        }

        /**
         * @param kkk
         */
        public void setKkk(final String kkk) {
            this.kkk = kkk;
        }

        /**
         * @param arg1
         * @param arg2
         * @return Number
         */
        public Number add(final Number arg1, final Number arg2) {
            return Integer.valueOf(3);
        }

        /**
         * @return BigDecimal
         */
        public BigDecimal getGgg() {
            return ggg_;
        }

        /**
         * @param ggg
         */
        public void setGgg(final BigDecimal ggg) {
            ggg_ = ggg;
        }

        /**
         * @return Timestamp
         */
        public Timestamp getHhh() {
            return hhh_;
        }

        /**
         * @param hhh
         */
        public void setHhh(final Timestamp hhh) {
            hhh_ = hhh;
        }

        /**
         * @param iii
         */
        public void setIii(final String iii) {
        }

        /**
         * @return URL
         */
        public URL getURL() {
            return url_;
        }

        /**
         * @param url
         */
        public void setURL(final URL url) {
            url_ = url;
        }

        /**
         * @return Returns the cal.
         */
        public Calendar getCal() {
            return cal;
        }

        /**
         * @param cal
         *            The cal to set.
         */
        public void setCal(final Calendar cal) {
            this.cal = cal;
        }
    }

    /**
     *
     */
    public enum MyEnum {
        /**
         *
         */
        ONE,
        /**
         *
         */
        TWO
    }

    /**
     *
     */
    private class MyDto {

        /**
         *
         */
        public MyEnum myEnum;
    }

}
