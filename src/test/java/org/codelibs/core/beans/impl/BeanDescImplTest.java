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

import static org.codelibs.core.TestUtil.sameClass;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import javax.xml.namespace.QName;

import org.codelibs.core.beans.BeanDesc;
import org.codelibs.core.beans.ConstructorDesc;
import org.codelibs.core.beans.FieldDesc;
import org.codelibs.core.beans.MethodDesc;
import org.codelibs.core.beans.ParameterizedClassDesc;
import org.codelibs.core.beans.PropertyDesc;
import org.codelibs.core.beans.factory.BeanDescFactory;
import org.codelibs.core.beans.impl.sub.MogeBean;
import org.codelibs.core.beans.impl.sub.MogeBeanFactory;
import org.codelibs.core.exception.ClIllegalArgumentException;
import org.codelibs.core.exception.ConstructorNotFoundRuntimeException;
import org.codelibs.core.exception.MethodNotFoundRuntimeException;
import org.junit.Test;

/**
 * @author higa
 * @author manhole
 */
public class BeanDescImplTest {

    /**
     * @throws Exception
     */
    @Test
    public void testPropertyDesc() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        assertThat(beanDesc.getPropertyDescSize(), is(5));
        PropertyDesc propDesc = beanDesc.getPropertyDesc("aaa");
        assertThat(propDesc.getPropertyName(), is("aaa"));
        assertThat(propDesc.getPropertyType(), is(sameClass(String.class)));
        assertThat(propDesc.getReadMethod(), is(notNullValue()));
        assertThat(propDesc.getWriteMethod(), is(nullValue()));
        assertThat(propDesc.getField(), is(notNullValue()));

        propDesc = beanDesc.getPropertyDesc("CCC");
        assertThat(propDesc.getPropertyName(), is("CCC"));
        assertThat(propDesc.getPropertyType(), is(sameClass(boolean.class)));
        assertThat(propDesc.getReadMethod(), is(notNullValue()));
        assertThat(propDesc.getWriteMethod(), is(nullValue()));

        propDesc = beanDesc.getPropertyDesc("eee");
        assertThat(propDesc.getPropertyName(), is("eee"));
        assertThat(propDesc.getPropertyType(), is(sameClass(String.class)));
        assertThat(propDesc.getReadMethod(), is(notNullValue()));
        assertThat(propDesc.getWriteMethod(), is(notNullValue()));

        propDesc = beanDesc.getPropertyDesc("fff");
        assertThat(propDesc.getPropertyName(), is("fff"));
        assertThat(propDesc.getPropertyType(), is(sameClass(Boolean.class)));

        assertThat(beanDesc.hasPropertyDesc("hhh"), is(not(true)));
        assertThat(beanDesc.hasPropertyDesc("iii"), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNewInstance() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(Integer.class);
        assertThat((Integer) beanDesc.newInstance(10), is(10));
        assertThat((Integer) beanDesc.newInstance("10"), is(10));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNewInstance2() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(Integer.class);
        assertThat((Integer) beanDesc.newInstance(new BigDecimal(10)), is(10));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetFieldDescs() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        assertThat(beanDesc.hasFieldDesc("HOGE"), is(true));
        final FieldDesc fieldDesc = beanDesc.getFieldDesc("HOGE");
        assertThat(fieldDesc.getFieldName(), is("HOGE"));
        assertThat(beanDesc.hasFieldDesc("aaa"), is(true));
        assertThat(beanDesc.hasFieldDesc("aaA"), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testHasMethodDesc() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        assertThat(beanDesc.hasMethodDesc("getAaa"), is(true));
        assertThat(beanDesc.hasMethodDesc("getaaa"), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test(expected = MethodNotFoundRuntimeException.class)
    public void testGetMethodDesc() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final MethodDesc methodDesc = beanDesc.getMethodDesc("getAaa");
        assertThat(methodDesc, is(notNullValue()));
        assertThat(methodDesc.getMethodName(), is("getAaa"));
        beanDesc.getMethodDesc("getaaa");
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetMethodNoException() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        MethodDesc methodDesc = beanDesc.getMethodDescNoException("getAaa");
        assertThat(methodDesc, is(notNullValue()));
        assertThat(methodDesc.getMethodName(), is("getAaa"));
        methodDesc = beanDesc.getMethodDescNoException("getaaa");
        assertThat(methodDesc, is(nullValue()));
    }

    /**
     * Regression: when number adjustment fails for a candidate method, the failure must be
     * reported as {@link MethodNotFoundRuntimeException} (not the underlying conversion
     * exception) and the caller's argument array must be left unchanged.
     */
    @Test
    public void testGetSuitableMethodDescDoesNotMutateArgsOnFailure() {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final Object[] args = { "1", "notanumber" };
        assertThrows(MethodNotFoundRuntimeException.class, () -> beanDesc.getSuitableMethodDesc("add2", args));
        assertThat(args[0], is((Object) "1"));
        assertThat(args[1], is((Object) "notanumber"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetMethodNames() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(getClass());
        final String[] names = beanDesc.getMethodNames();
        assertThat(Arrays.asList(names).contains("testGetMethodNames"), is(true));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testInvalidProperty() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean2.class);
        assertThat(beanDesc.hasPropertyDesc("aaa"), is(not(true)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testAddFields() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(MyBean.class);
        final MogeBean moge = MogeBeanFactory.create("moge");
        // a private field of a class that is not a nest mate of this one is accessible only if it was made so
        assertThat(new BeanDescImpl(moge.getClass()).getFieldDesc("name").getField().canAccess(moge), is(true));
        final PropertyDesc pd = beanDesc.getPropertyDesc("ggg");
        assertThat(pd, is(notNullValue()));
        assertThat(pd.getPropertyName(), is("ggg"));
        assertThat(pd.getPropertyType(), is(sameClass(String.class)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testFieldType() throws Exception {
        BeanDesc bd = BeanDescFactory.getBeanDesc(Hoge.class);
        PropertyDesc pd = bd.getPropertyDesc("foo");
        assertThat(pd.isParameterized(), is(true));
        assertThat(pd.getElementClassOfCollection(), is(sameClass(String.class)));

        ParameterizedClassDesc pcd = pd.getParameterizedClassDesc();
        assertThat(pcd.getRawClass(), is(sameClass(List.class)));
        assertThat(pcd.getArguments().length, is(1));
        assertThat(pcd.getArguments()[0].getRawClass(), is(sameClass(String.class)));

        pd = bd.getPropertyDesc("hoge");
        assertThat(pd.isParameterized(), is(true));
        assertThat(pd.getElementClassOfCollection(), is(sameClass(Object.class)));

        pcd = pd.getParameterizedClassDesc();
        assertThat(pcd.getRawClass(), is(sameClass(List.class)));
        assertThat(pcd.getArguments().length, is(1));
        assertThat(pcd.getArguments()[0].getRawClass(), is(sameClass(Object.class)));

        bd = BeanDescFactory.getBeanDesc(Bar.class);
        pd = bd.getPropertyDesc("list");
        assertThat(pd.isParameterized(), is(true));
        assertThat(pd.getElementClassOfCollection(), is(sameClass(String.class)));

        pcd = pd.getParameterizedClassDesc();
        assertThat(pcd.getRawClass(), is(sameClass(List.class)));
        assertThat(pcd.getArguments().length, is(1));
        assertThat(pcd.getArguments()[0].getRawClass(), is(sameClass(String.class)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetter() throws Exception {
        final BeanDesc bd = BeanDescFactory.getBeanDesc(Hoge.class);
        PropertyDesc pd = bd.getPropertyDesc("bar");
        assertThat(pd.isParameterized(), is(true));
        assertThat(pd.getElementClassOfCollection(), is(sameClass(Integer.class)));

        ParameterizedClassDesc pcd = pd.getParameterizedClassDesc();
        assertThat(pcd.getRawClass(), is(sameClass(Set.class)));
        assertThat(pcd.getArguments().length, is(1));
        assertThat(pcd.getArguments()[0].getRawClass(), is(sameClass(Integer.class)));

        pd = bd.getPropertyDesc("fuga");
        assertThat(pd.isParameterized(), is(true));
        assertThat(pd.getElementClassOfCollection(), is(sameClass(Enum.class)));

        pcd = pd.getParameterizedClassDesc();
        assertThat(pcd.getRawClass(), is(sameClass(Set.class)));
        assertThat(pcd.getArguments().length, is(1));
        assertThat(pcd.getArguments()[0].getRawClass(), is(sameClass(Enum.class)));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSetter() throws Exception {
        final BeanDesc bd = BeanDescFactory.getBeanDesc(Hoge.class);
        PropertyDesc pd = bd.getPropertyDesc("baz");
        assertThat(pd.isParameterized(), is(true));
        assertThat(pd.getKeyClassOfMap(), is(sameClass(String.class)));
        assertThat(pd.getValueClassOfMap(), is(sameClass(Date.class)));

        ParameterizedClassDesc pcd = pd.getParameterizedClassDesc();
        assertThat(pcd.getRawClass(), is(sameClass(Map.class)));
        assertThat(pcd.getArguments().length, is(2));
        assertThat(pcd.getArguments()[0].getRawClass(), is(sameClass(String.class)));
        assertThat(pcd.getArguments()[1].getRawClass(), is(sameClass(Date.class)));

        pd = bd.getPropertyDesc("hege");
        assertThat(pd.isParameterized(), is(true));
        assertThat(pd.getKeyClassOfMap(), is(sameClass(String.class)));
        assertThat(pd.getValueClassOfMap(), is(sameClass(Number.class)));

        pcd = pd.getParameterizedClassDesc();
        assertThat(pcd.getRawClass(), is(sameClass(Map.class)));
        assertThat(pcd.getArguments().length, is(2));
        assertThat(pcd.getArguments()[0].getRawClass(), is(sameClass(String.class)));
        assertThat(pcd.getArguments()[1].getRawClass(), is(sameClass(Number.class)));
    }

    /**
     *
     */
    public static interface MyInterface {
        /**
         *
         */
        String HOGE = "hoge";
    }

    /**
     *
     */
    public static interface MyInterface2 extends MyInterface {
        /**
         *
         */
        String HOGE = "hoge2";
    }

    /**
     *
     */
    public static class MyBean implements MyInterface2 {

        private String aaa;

        private String eee;

        /**
         *
         */
        public String ggg;

        /**
         * @return String
         */
        public String getAaa() {
            return aaa;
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
            return eee;
        }

        /**
         * @param eee
         */
        public void setEee(final String eee) {
            this.eee = eee;
        }

        /**
         * @return Boolean
         */
        public Boolean isFff() {
            return null;
        }

        /**
         * @param hhh
         * @return MyBean
         */
        public MyBean setHhh(final String hhh) {
            return this;
        }

        /**
         *
         */
        public void getIii() {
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
         * @param arg1
         * @param arg2
         * @return int
         */
        public int add2(final int arg1, final int arg2) {
            return arg1 + arg2;
        }

        /**
         * @param arg
         * @return Integer
         */
        public Integer echo(final Integer arg) {
            return arg;
        }

        /**
         *
         */
        public void throwException() {
            throw new IllegalStateException("hoge");
        }
    }

    /**
     *
     */
    public class MyBean2 {
        /**
         *
         */
        public MyBean2() {
        }

        /**
         * @param num
         * @param text
         * @param bean1
         * @param bean2
         */
        public MyBean2(final int num, final String text, final MyBean bean1, final MyBean2 bean2) {
        }

        /**
         * @param i
         */
        public void setAaa(final int i) {
        }

        /**
         * @param s
         */
        public void setAaa(final String s) {
        }
    }

    /** */
    public static class Hoge {

        /** */
        public List<String> foo;

        /**
         * @return Set
         */
        public Set<Integer> getBar() {
            return null;
        }

        /**
         * @param date
         */
        public void setBaz(final Map<String, Date> date) {
        }

        /** */
        public List<?> hoge;

        /**
         * @return Set
         */
        public Set<? extends Enum<?>> getFuga() {
            return null;
        }

        /**
         * @param date
         */
        public void setHege(final Map<? extends String, ? extends Number> date) {
        }

    }

    /**
     * @param <T>
     */
    public static class Foo<T> {

        /** */
        public List<T> list;

    }

    /** */
    public static class Bar extends Foo<String> {
    }

    /**
     * Methods named just get, is or set are not accessors.
     */
    @Test
    public void testBareAccessorNames() {
        final BeanDesc beanDesc = new BeanDescImpl(BareNames.class);
        assertThat(beanDesc.getPropertyDescSize(), is(1));
        assertThat(beanDesc.hasPropertyDesc("name"), is(true));
    }

    /**
     * Classes of JDK modules outside the java packages can be introspected.
     */
    @Test
    public void testJdkModuleClassOutsideJavaPackages() {
        final BeanDesc beanDesc = new BeanDescImpl(QName.class);
        assertThat(beanDesc.getPropertyDesc("localPart").getValue(new QName("a")), is((Object) "a"));
    }

    /**
     * The type of an inherited generic accessor or field is the type argument, so values are converted to it.
     */
    @Test
    public void testInheritedGenericProperty() {
        final BeanDesc beanDesc = new BeanDescImpl(LongValue.class);
        final LongValue bean = new LongValue();
        for (final String name : new String[] { "value", "item" }) {
            final PropertyDesc pd = beanDesc.getPropertyDesc(name);
            assertThat(pd.getPropertyType(), is(sameClass(Long.class)));
            pd.setValue(bean, "12");
            assertThat(pd.getValue(bean), is((Object) 12L));
        }
    }

    /**
     * A type argument that is itself parameterized keeps its type arguments.
     */
    @Test
    public void testInheritedGenericPropertyOfCollection() {
        final BeanDesc beanDesc = new BeanDescImpl(ListValue.class);
        for (final String name : new String[] { "value", "item" }) {
            final PropertyDesc pd = beanDesc.getPropertyDesc(name);
            assertThat(pd.getPropertyType(), is(sameClass(List.class)));
            assertThat(pd.isParameterized(), is(true));
            assertThat(pd.getElementClassOfCollection(), is(sameClass(String.class)));
        }
    }

    /**
     * A setter declared with the erased type of a generic getter stays usable.
     */
    @Test
    public void testSetterWithErasedTypeOfGenericGetter() {
        final PropertyDesc pd = new BeanDescImpl(StringGetter.class).getPropertyDesc("value");
        final StringGetter bean = new StringGetter();
        pd.setValue(bean, "a");
        assertThat(pd.getPropertyType(), is(sameClass(String.class)));
        assertThat(pd.getValue(bean), is((Object) "a"));
    }

    /**
     * A setter of another type than the getter removes the property, so that copies do not call the getter.
     */
    @Test
    public void testOverloadedSetter() {
        final BeanDesc beanDesc = new BeanDescImpl(OverloadedSetter.class);
        assertThat(beanDesc.hasPropertyDesc("foo"), is(false));
        assertThat(beanDesc.hasPropertyDesc("bar"), is(false));
    }

    /**
     * Static methods are not accessors.
     */
    @Test
    public void testStaticAccessors() {
        final BeanDesc beanDesc = new BeanDescImpl(StaticAccessors.class);
        assertThat(beanDesc.hasPropertyDesc("instance"), is(false));
        assertThat(beanDesc.hasPropertyDesc("global"), is(false));
        assertThat(beanDesc.getPropertyDescSize(), is(1));
    }

    /**
     * A number that does not fit into the parameter type and null for a primitive parameter are not suitable.
     */
    @Test
    public void testNumberOutOfRange() {
        final BeanDesc beanDesc = new BeanDescImpl(NumberArguments.class);
        assertThrows(MethodNotFoundRuntimeException.class, () -> beanDesc.getSuitableMethodDesc("toShort", 100000));
        assertThrows(MethodNotFoundRuntimeException.class, () -> beanDesc.getSuitableMethodDesc("toShort", Double.NaN));
        assertThrows(MethodNotFoundRuntimeException.class, () -> beanDesc.getSuitableMethodDesc("toShort", (Object) null));
        assertThrows(ConstructorNotFoundRuntimeException.class, () -> beanDesc.getSuitableConstructorDesc(3000000000L));
        assertThat(beanDesc.getSuitableMethodDesc("toShort", 100).invoke(new NumberArguments(1), (short) 100), is((Object) "100"));
        final NumberArguments bean = beanDesc.newInstance(new BigDecimal(10));
        assertThat(bean.value, is(10));
    }

    /**
     * The overload that takes exactly the class of the argument is preferred.
     */
    @Test
    public void testExactOverload() {
        final BeanDesc beanDesc = new BeanDescImpl(StringBuilder.class);
        assertThat(beanDesc.getSuitableMethodDesc("append", "x").getParameterTypes()[0], is(sameClass(String.class)));
        assertThat(beanDesc.getSuitableMethodDesc("append", 1).getParameterTypes()[0], is(sameClass(int.class)));
        assertThat(beanDesc.getSuitableConstructorDesc("x").getParameterTypes()[0], is(sameClass(String.class)));
    }

    /**
     *
     */
    @Test
    public void testGetConstructorDescIndexOutOfBounds() {
        final BeanDesc beanDesc = new BeanDescImpl(NumberArguments.class);
        assertThrows(ClIllegalArgumentException.class, () -> beanDesc.getConstructorDesc(9));
    }

    /**
     * The type arguments of a Map or Collection subclass are not those of the interface.
     *
     * @throws Exception
     */
    @Test
    public void testTypeArgumentsOfSubclasses() throws Exception {
        final BeanDesc beanDesc = new BeanDescImpl(SubclassHolder.class);
        final PropertyDesc map = beanDesc.getPropertyDesc("map");
        assertThat(map.getKeyClassOfMap(), is(sameClass(String.class)));
        assertThat(map.getValueClassOfMap(), is(sameClass(Integer.class)));
        assertThat(beanDesc.getPropertyDesc("list").getElementClassOfCollection(), is(sameClass(String.class)));

        final FieldDesc field = beanDesc.getFieldDesc("map");
        assertThat(field.getKeyClassOfMap(), is(sameClass(String.class)));
        assertThat(field.getValueClassOfMap(), is(sameClass(Integer.class)));
        assertThat(beanDesc.getFieldDesc("list").getElementClassOfCollection(), is(sameClass(String.class)));

        final MethodDesc method = beanDesc.getMethodDescs("map")[0];
        assertThat(method.getKeyClassOfMap(), is(sameClass(String.class)));
        assertThat(method.getValueClassOfMap(), is(sameClass(Integer.class)));
        assertThat(method.getKeyClassOfMap(0), is(sameClass(String.class)));
        assertThat(method.getValueClassOfMap(0), is(sameClass(Integer.class)));
        assertThat(method.getElementClassOfCollection(1), is(sameClass(String.class)));
        assertThat(beanDesc.getMethodDescs("list")[0].getElementClassOfCollection(), is(sameClass(String.class)));

        final ConstructorDesc constructor = beanDesc.getConstructorDesc(StringKeyMap.class, StringList.class);
        assertThat(constructor.getKeyClassOfMap(0), is(sameClass(String.class)));
        assertThat(constructor.getValueClassOfMap(0), is(sameClass(Integer.class)));
        assertThat(constructor.getElementClassOfCollection(1), is(sameClass(String.class)));
    }

    /** */
    public static class BareNames implements Supplier<String> {
        @Override
        public String get() {
            return "get";
        }

        public boolean is() {
            return true;
        }

        public void set(final String value) {
        }

        public String getName() {
            return "name";
        }
    }

    /**
     * @param <T>
     */
    public static class GenericBase<T> {
        private T value;

        /** */
        public T item;

        public T getValue() {
            return value;
        }

        public void setValue(final T value) {
            this.value = value;
        }
    }

    /** */
    public static class LongValue extends GenericBase<Long> {
    }

    /** */
    public static class ListValue extends GenericBase<List<String>> {
    }

    /**
     * @param <T>
     */
    public static class GenericGetter<T> {
        private Object value;

        @SuppressWarnings("unchecked")
        public T getValue() {
            return (T) value;
        }

        public void setValue(final Object value) {
            this.value = value;
        }
    }

    /** */
    public static class StringGetter extends GenericGetter<String> {
    }

    /** */
    public static class OverloadedSetter {
        private String foo;

        public String getFoo() {
            return foo;
        }

        public void setFoo(final int foo) {
            this.foo = "int";
        }

        public void setFoo(final String foo) {
            this.foo = foo;
        }

        public String getBar() {
            return "bar";
        }

        public void setBar(final int bar) {
        }
    }

    /** */
    public static class StaticAccessors {
        /** */
        public String name;

        public static StaticAccessors getInstance() {
            return new StaticAccessors();
        }

        public static void setGlobal(final String global) {
            throw new AssertionError(global);
        }
    }

    /** */
    public static class NumberArguments {
        final int value;

        public NumberArguments(final int value) {
            this.value = value;
        }

        public String toShort(final short value) {
            return String.valueOf(value);
        }
    }

    /**
     * @param <V>
     */
    public static class StringKeyMap<V> extends HashMap<String, V> {
        private static final long serialVersionUID = 1L;
    }

    /**
     * @param <X>
     */
    public static class StringList<X> extends ArrayList<String> {
        private static final long serialVersionUID = 1L;
    }

    /** */
    public static class SubclassHolder {
        /** */
        public StringKeyMap<Integer> map;

        /** */
        public StringList<Integer> list;

        public SubclassHolder(final StringKeyMap<Integer> map, final StringList<Integer> list) {
        }

        public StringKeyMap<Integer> map(final StringKeyMap<Integer> map, final StringList<Integer> list) {
            return map;
        }

        public StringList<Integer> list() {
            return list;
        }
    }

}
