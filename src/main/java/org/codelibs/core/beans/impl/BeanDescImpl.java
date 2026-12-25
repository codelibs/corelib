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

import static java.util.Collections.unmodifiableCollection;
import static org.codelibs.core.lang.GenericsUtil.getActualClass;
import static org.codelibs.core.lang.GenericsUtil.getGenericParameters;
import static org.codelibs.core.lang.GenericsUtil.getTypeVariableMap;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentArrayIndex;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotEmpty;
import static org.codelibs.core.misc.AssertionUtil.assertArgumentNotNull;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.codelibs.core.beans.BeanDesc;
import org.codelibs.core.beans.ConstructorDesc;
import org.codelibs.core.beans.FieldDesc;
import org.codelibs.core.beans.MethodDesc;
import org.codelibs.core.beans.ParameterizedClassDesc;
import org.codelibs.core.beans.PropertyDesc;
import org.codelibs.core.beans.factory.ParameterizedClassDescFactory;
import org.codelibs.core.collection.ArrayMap;
import org.codelibs.core.collection.CaseInsensitiveMap;
import org.codelibs.core.convert.ByteConversionUtil;
import org.codelibs.core.convert.DoubleConversionUtil;
import org.codelibs.core.convert.FloatConversionUtil;
import org.codelibs.core.convert.IntegerConversionUtil;
import org.codelibs.core.convert.LongConversionUtil;
import org.codelibs.core.convert.ShortConversionUtil;
import org.codelibs.core.exception.BeanFieldSetAccessibleFailureException;
import org.codelibs.core.exception.ConstructorNotFoundRuntimeException;
import org.codelibs.core.exception.FieldNotFoundRuntimeException;
import org.codelibs.core.exception.MethodNotFoundRuntimeException;
import org.codelibs.core.exception.PropertyNotFoundRuntimeException;
import org.codelibs.core.lang.ClassUtil;
import org.codelibs.core.lang.FieldUtil;
import org.codelibs.core.lang.StringUtil;

/**
 * Implementation class of {@link BeanDesc}.
 *
 * @author higa
 */
public class BeanDescImpl implements BeanDesc {

    /** Empty object array */
    protected static final Object[] EMPTY_ARGS = new Object[0];

    /** Empty class array */
    protected static final Class<?>[] EMPTY_PARAM_TYPES = new Class<?>[0];

    /** The class of the bean */
    protected final Class<?> beanClass;

    /** Map of type arguments and type variables */
    protected final Map<TypeVariable<?>, Type> typeVariables;

    /** Map from property name to {@link PropertyDesc} */
    protected final CaseInsensitiveMap<PropertyDesc> propertyDescCache = new CaseInsensitiveMap<>();

    /** Map from field name to {@link FieldDescImpl} */
    protected final ArrayMap<String, FieldDesc> fieldDescCache = new ArrayMap<>();

    /** Array of {@link ConstructorDesc} */
    protected final List<ConstructorDesc> constructorDescs = new ArrayList<>();

    /** Map from method name to array of {@link MethodDesc} */
    protected final Map<String, MethodDesc[]> methodDescsCache = new HashMap<>();

    /** Set of invalid property names */
    protected final Set<String> invalidPropertyNames = new HashSet<>();

    /**
     * Creates a {@link BeanDescImpl}.
     *
     * @param beanClass
     *            the class of the bean. Must not be {@literal null}
     */
    @SuppressWarnings("this-escape")
    public BeanDescImpl(final Class<?> beanClass) {
        assertArgumentNotNull("beanClass", beanClass);

        this.beanClass = beanClass;
        typeVariables = getTypeVariableMap(beanClass);
        setupConstructorDescs();
        setupPropertyDescs();
        setupMethodDescs();
        setupFieldDescs();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> Class<T> getBeanClass() {
        return (Class<T>) beanClass;
    }

    @Override
    public Map<TypeVariable<?>, Type> getTypeVariables() {
        return typeVariables;
    }

    @Override
    public boolean hasPropertyDesc(final String propertyName) {
        assertArgumentNotEmpty("propertyName", propertyName);

        return propertyDescCache.get(propertyName) != null;
    }

    @Override
    public PropertyDesc getPropertyDesc(final String propertyName) {
        assertArgumentNotEmpty("propertyName", propertyName);

        final PropertyDesc pd = propertyDescCache.get(propertyName);
        if (pd == null) {
            throw new PropertyNotFoundRuntimeException(beanClass, propertyName);
        }
        return pd;
    }

    @Override
    public PropertyDesc getPropertyDesc(final int index) {
        assertArgumentArrayIndex("index", index, getPropertyDescSize());

        return propertyDescCache.getAt(index);
    }

    @Override
    public int getPropertyDescSize() {
        return propertyDescCache.size();
    }

    @Override
    public Iterable<PropertyDesc> getPropertyDescs() {
        return unmodifiableCollection(propertyDescCache.values());
    }

    @Override
    public boolean hasFieldDesc(final String fieldName) {
        assertArgumentNotEmpty("fieldName", fieldName);

        return fieldDescCache.containsKey(fieldName);
    }

    @Override
    public FieldDesc getFieldDesc(final String fieldName) {
        assertArgumentNotEmpty("fieldName", fieldName);

        final FieldDesc fieldDesc = fieldDescCache.get(fieldName);
        if (fieldDesc == null) {
            throw new FieldNotFoundRuntimeException(beanClass, fieldName);
        }
        return fieldDesc;
    }

    @Override
    public FieldDesc getFieldDesc(final int index) {
        assertArgumentArrayIndex("index", index, getFieldDescSize());

        return fieldDescCache.getAt(index);
    }

    @Override
    public int getFieldDescSize() {
        return fieldDescCache.size();
    }

    @Override
    public Iterable<FieldDesc> getFieldDescs() {
        return unmodifiableCollection(fieldDescCache.values());
    }

    @Override
    public <T> T newInstance(final Object... args) {
        final ConstructorDesc constructorDesc = getSuitableConstructorDesc(args);
        return constructorDesc.newInstance(args);
    }

    @Override
    public ConstructorDesc getConstructorDesc(final Class<?>... paramTypes) {
        for (final ConstructorDesc constructorDesc : constructorDescs) {
            if (Arrays.equals(paramTypes, constructorDesc.getParameterTypes())) {
                return constructorDesc;
            }
        }
        throw new ConstructorNotFoundRuntimeException(beanClass, paramTypes);
    }

    @Override
    public ConstructorDesc getSuitableConstructorDesc(final Object... args) {
        ConstructorDesc constructorDesc = findSuitableConstructorDesc(args);
        if (constructorDesc != null) {
            return constructorDesc;
        }
        constructorDesc = findSuitableConstructorDescAdjustNumber(args);
        if (constructorDesc != null) {
            return constructorDesc;
        }
        throw new ConstructorNotFoundRuntimeException(beanClass, args);
    }

    @Override
    public ConstructorDesc getConstructorDesc(final int index) {
        assertArgumentArrayIndex("index", index, getConstructorDescSize());

        return constructorDescs.get(index);
    }

    @Override
    public int getConstructorDescSize() {
        return constructorDescs.size();
    }

    @Override
    public Iterable<ConstructorDesc> getConstructorDescs() {
        return unmodifiableCollection(constructorDescs);
    }

    @Override
    public MethodDesc getMethodDesc(final String methodName, final Class<?>... paramTypes) {
        assertArgumentNotEmpty("methodName", methodName);

        final MethodDesc methodDesc = getMethodDescNoException(methodName, paramTypes);
        if (methodDesc != null) {
            return methodDesc;
        }
        throw new MethodNotFoundRuntimeException(beanClass, methodName, paramTypes);
    }

    @Override
    public MethodDesc getMethodDescNoException(final String methodName, final Class<?>... paramTypes) {
        assertArgumentNotEmpty("methodName", methodName);

        final MethodDesc[] methodDescs = methodDescsCache.get(methodName);
        if (methodDescs == null) {
            return null;
        }
        for (final MethodDesc methodDesc : methodDescs) {
            if (Arrays.equals(paramTypes, methodDesc.getParameterTypes())) {
                return methodDesc;
            }
        }
        return null;
    }

    @Override
    public MethodDesc getSuitableMethodDesc(final String methodName, final Object... args) {
        assertArgumentNotEmpty("methodName", methodName);

        final MethodDesc[] methodDescs = getMethodDescs(methodName);
        MethodDesc methodDesc = findSuitableMethod(methodDescs, args);
        if (methodDesc != null) {
            return methodDesc;
        }
        methodDesc = findSuitableMethodDescAdjustNumber(methodDescs, args);
        if (methodDesc != null) {
            return methodDesc;
        }
        throw new MethodNotFoundRuntimeException(beanClass, methodName, args);
    }

    @Override
    public MethodDesc[] getMethodDescs(final String methodName) {
        assertArgumentNotEmpty("methodName", methodName);

        final MethodDesc[] methodDescs = methodDescsCache.get(methodName);
        if (methodDescs == null) {
            throw new MethodNotFoundRuntimeException(beanClass, methodName, null);
        }
        return methodDescs.clone();
    }

    @Override
    public boolean hasMethodDesc(final String methodName) {
        assertArgumentNotEmpty("methodName", methodName);

        return methodDescsCache.containsKey(methodName);
    }

    @Override
    public String[] getMethodNames() {
        return methodDescsCache.keySet().toArray(new String[methodDescsCache.size()]);
    }

    /**
     * Returns the {@link PropertyDesc} for the specified property name.
     *
     * @param propertyName
     *            the property name
     * @return the {@link PropertyDesc}, or {@literal null} if the property does not exist
     */
    protected PropertyDesc getPropertyDescNoException(final String propertyName) {
        return propertyDescCache.get(propertyName);
    }

    /**
     * Returns a {@link ConstructorDesc} that matches the given arguments.
     *
     * @param args
     *            the constructor arguments
     * @return a {@link ConstructorDesc} that matches the arguments, or {@literal null} if none exists
     */
    protected ConstructorDesc findSuitableConstructorDesc(final Object... args) {
        for (final ConstructorDesc constructorDesc : constructorDescs) {
            if (isExactMatch(constructorDesc.getParameterTypes(), args)) {
                return constructorDesc;
            }
        }
        for (final ConstructorDesc constructorDesc : constructorDescs) {
            if (isSuitable(constructorDesc.getParameterTypes(), args, false)) {
                return constructorDesc;
            }
        }
        return null;
    }

    /**
     * Returns a {@link ConstructorDesc} that matches the given arguments.
     * <p>
     * If the parameter type is a number, it is considered a match if the argument can be converted to the number type.
     * </p>
     *
     * @param args
     *            the constructor arguments
     * @return a {@link ConstructorDesc} that matches the arguments, or {@literal null} if none exists
     */
    protected ConstructorDesc findSuitableConstructorDescAdjustNumber(final Object... args) {
        for (final ConstructorDesc constructorDesc : constructorDescs) {
            if (isSuitable(constructorDesc.getParameterTypes(), args, true)) {
                return constructorDesc;
            }
        }
        return null;
    }

    /**
     * Returns a {@link MethodDesc} that matches the given arguments.
     *
     * @param methodDescs
     *            array of methods
     * @param args
     *            array of method arguments
     * @return a {@link MethodDesc} that matches the arguments, or {@literal null} if none exists
     */
    protected MethodDesc findSuitableMethod(final MethodDesc[] methodDescs, final Object[] args) {
        for (final MethodDesc methodDesc : methodDescs) {
            if (isExactMatch(methodDesc.getParameterTypes(), args)) {
                return methodDesc;
            }
        }
        for (final MethodDesc methodDesc : methodDescs) {
            if (isSuitable(methodDesc.getParameterTypes(), args, false)) {
                return methodDesc;
            }
        }
        return null;
    }

    /**
     * Returns a {@link MethodDesc} that matches the given arguments.
     * <p>
     * If the parameter type is a number, it is considered a match if the argument can be converted to the number type.
     * </p>
     *
     * @param methodDescs
     *            array of methods
     * @param args
     *            array of method arguments
     * @return a {@link MethodDesc} that matches the arguments, or {@literal null} if none exists
     */
    protected MethodDesc findSuitableMethodDescAdjustNumber(final MethodDesc[] methodDescs, final Object[] args) {
        for (final MethodDesc methodDesc : methodDescs) {
            if (isSuitable(methodDesc.getParameterTypes(), args, true)) {
                return methodDesc;
            }
        }
        return null;
    }

    /**
     * Checks whether the arguments are suitable for the parameter types.
     *
     * @param paramTypes
     *            array of parameter types
     * @param args
     *            array of arguments
     * @param adjustNumber
     *            if {@literal true}, converts arguments to match number types if necessary
     * @return {@literal true} if the arguments are suitable for the parameter types
     */
    protected boolean isSuitable(final Class<?>[] paramTypes, final Object[] args, final boolean adjustNumber) {
        if (args == null) {
            return paramTypes.length == 0;
        }
        if (paramTypes.length != args.length) {
            return false;
        }
        // When number adjustment is enabled, evaluate the match against a copy of the arguments.
        // This prevents a partially-converted, non-matching candidate from polluting the evaluation
        // of later candidates or leaving the caller's array modified, and lets a failed conversion be
        // treated as a non-match instead of being propagated. The successful conversions are copied
        // back to the caller's array only once a candidate has fully matched.
        final Object[] work = adjustNumber ? args.clone() : args;
        for (int i = 0; i < work.length; ++i) {
            if (work[i] == null) {
                if (paramTypes[i].isPrimitive()) {
                    return false;
                }
                continue;
            }
            if (ClassUtil.isAssignableFrom(paramTypes[i], work[i].getClass())) {
                continue;
            }
            if (adjustNumber) {
                try {
                    if (adjustNumber(paramTypes, work, i)) {
                        continue;
                    }
                } catch (final RuntimeException e) {
                    return false;
                }
            }
            return false;
        }
        if (adjustNumber) {
            System.arraycopy(work, 0, args, 0, args.length);
        }
        return true;
    }

    /**
     * Returns whether every parameter type is the class of its argument, or the primitive type of that class.
     */
    private static boolean isExactMatch(final Class<?>[] paramTypes, final Object[] args) {
        if (args == null) {
            return paramTypes.length == 0;
        }
        if (paramTypes.length != args.length) {
            return false;
        }
        for (int i = 0; i < args.length; ++i) {
            if (args[i] == null
                    || paramTypes[i] != args[i].getClass() && paramTypes[i] != ClassUtil.getPrimitiveClassIfWrapper(args[i].getClass())) {
                return false;
            }
        }
        return true;
    }

    /**
     * If the argument type at the specified position is a number, converts the argument to match the type.
     *
     * @param paramTypes
     *            array of parameter types
     * @param args
     *            array of arguments
     * @param index
     *            index of the argument to operate on
     * @return {@literal true} if the argument was converted to match the type
     */
    protected static boolean adjustNumber(final Class<?>[] paramTypes, final Object[] args, final int index) {
        if (args[index] instanceof final Number number && !isInRange(paramTypes[index], number)) {
            return false;
        }
        if (paramTypes[index].isPrimitive()) {
            if (paramTypes[index] == byte.class) {
                args[index] = ByteConversionUtil.toByte(args[index]);
                return true;
            } else if (paramTypes[index] == short.class) {
                args[index] = ShortConversionUtil.toShort(args[index]);
                return true;
            } else if (paramTypes[index] == int.class) {
                args[index] = IntegerConversionUtil.toInteger(args[index]);
                return true;
            } else if (paramTypes[index] == long.class) {
                args[index] = LongConversionUtil.toLong(args[index]);
                return true;
            } else if (paramTypes[index] == float.class) {
                args[index] = FloatConversionUtil.toFloat(args[index]);
                return true;
            } else if (paramTypes[index] == double.class) {
                args[index] = DoubleConversionUtil.toDouble(args[index]);
                return true;
            }
        } else {
            if (paramTypes[index] == Byte.class) {
                args[index] = ByteConversionUtil.toByte(args[index]);
                return true;
            } else if (paramTypes[index] == Short.class) {
                args[index] = ShortConversionUtil.toShort(args[index]);
                return true;
            } else if (paramTypes[index] == Integer.class) {
                args[index] = IntegerConversionUtil.toInteger(args[index]);
                return true;
            } else if (paramTypes[index] == Long.class) {
                args[index] = LongConversionUtil.toLong(args[index]);
                return true;
            } else if (paramTypes[index] == Float.class) {
                args[index] = FloatConversionUtil.toFloat(args[index]);
                return true;
            } else if (paramTypes[index] == Double.class) {
                args[index] = DoubleConversionUtil.toDouble(args[index]);
                return true;
            }
        }
        return false;
    }

    /**
     * Returns whether the value of the number fits into the type. Types other than the integral types accept any value.
     */
    private static boolean isInRange(final Class<?> type, final Number value) {
        final Class<?> wrapper = ClassUtil.getWrapperClassIfPrimitive(type);
        final long min;
        final long max;
        if (wrapper == Byte.class) {
            min = Byte.MIN_VALUE;
            max = Byte.MAX_VALUE;
        } else if (wrapper == Short.class) {
            min = Short.MIN_VALUE;
            max = Short.MAX_VALUE;
        } else if (wrapper == Integer.class) {
            min = Integer.MIN_VALUE;
            max = Integer.MAX_VALUE;
        } else if (wrapper == Long.class) {
            min = Long.MIN_VALUE;
            max = Long.MAX_VALUE;
        } else {
            return true;
        }
        final BigDecimal decimal;
        try {
            decimal = new BigDecimal(value.toString());
        } catch (final NumberFormatException e) {
            return false; // NaN or infinity
        }
        return decimal.compareTo(BigDecimal.valueOf(min)) >= 0 && decimal.compareTo(BigDecimal.valueOf(max)) <= 0;
    }

    /**
     * Prepares {@link PropertyDesc}.
     * <p>
     * Static methods are not accessors. A property is not registered if a setter takes another type than its getter
     * returns, or, without a getter, if its setters take different types. Registering it would make copies call getters
     * and setters that they could not use as a pair.
     * </p>
     */
    protected void setupPropertyDescs() {
        if (beanClass.isRecord()) {
            setupRecordPropertyDescs();
        }
        // The accessors are grouped by property so that the setter can be chosen after all getters are known.
        final CaseInsensitiveMap<Accessors> accessorsMap = new CaseInsensitiveMap<>();
        for (final Method m : beanClass.getMethods()) {
            if (m.isBridge() || m.isSynthetic() || Modifier.isStatic(m.getModifiers())) {
                continue;
            }
            final String methodName = m.getName();
            final String propertyName;
            final boolean setter;
            if (methodName.startsWith("get")) {
                if (methodName.length() == 3 || m.getParameterTypes().length != 0 || methodName.equals("getClass")
                        || m.getReturnType() == void.class) {
                    continue;
                }
                propertyName = StringUtil.decapitalize(methodName.substring(3));
                setter = false;
            } else if (methodName.startsWith("is")) {
                if (methodName.length() == 2 || m.getParameterTypes().length != 0
                        || !m.getReturnType().equals(Boolean.TYPE) && !m.getReturnType().equals(Boolean.class)) {
                    continue;
                }
                propertyName = StringUtil.decapitalize(methodName.substring(2));
                setter = false;
            } else if (methodName.startsWith("set")) {
                if (methodName.length() == 3 || m.getParameterTypes().length != 1 || methodName.equals("setClass")
                        || m.getReturnType() != void.class) {
                    continue;
                }
                propertyName = StringUtil.decapitalize(methodName.substring(3));
                setter = true;
            } else {
                continue;
            }
            Accessors accessors = accessorsMap.get(propertyName);
            if (accessors == null) {
                accessors = new Accessors(propertyName, new ArrayList<>(), new ArrayList<>());
                accessorsMap.put(propertyName, accessors);
            }
            (setter ? accessors.setters() : accessors.getters()).add(m);
        }
        for (int i = 0; i < accessorsMap.size(); ++i) {
            final Accessors accessors = accessorsMap.getAt(i);
            for (final Method getter : accessors.getters()) {
                setupReadMethod(getter, accessors.propertyName());
            }
            final Method setter = selectWriteMethod(accessors.propertyName(), accessors.setters());
            if (setter != null) {
                setupWriteMethod(setter, accessors.propertyName());
            }
        }
        for (final String name : invalidPropertyNames) {
            propertyDescCache.remove(name);
        }
        invalidPropertyNames.clear();
    }

    /**
     * Returns the setter to use for the property, or {@literal null} if none of the setters fits.
     */
    private Method selectWriteMethod(final String propertyName, final List<Method> setters) {
        if (setters.isEmpty()) {
            return null;
        }
        final PropertyDesc propertyDesc = propertyDescCache.get(propertyName);
        if (propertyDesc == null) {
            final boolean singleType = setters.stream().map(this::getWriteType).distinct().count() == 1;
            return singleType ? setters.get(setters.size() - 1) : null;
        }
        final Class<?> propertyType = propertyDesc.getPropertyType();
        final boolean sameType = setters.stream()
                .allMatch(m -> m.getParameterTypes()[0] == propertyType || getWriteType(m) == propertyType
                        || hasSameErasure(propertyDesc, m));
        if (!sameType) {
            invalidPropertyNames.add(propertyName);
            return null;
        }
        return setters.stream().filter(m -> m.getParameterTypes()[0] == propertyType).findFirst().orElse(setters.get(setters.size() - 1));
    }

    /**
     * Returns whether the erased types of the getter of the property and of the setter are the same.
     */
    private static boolean hasSameErasure(final PropertyDesc propertyDesc, final Method writeMethod) {
        return propertyDesc.hasReadMethod() && propertyDesc.getReadMethod().getReturnType() == writeMethod.getParameterTypes()[0];
    }

    /**
     * Returns the type of the setter's parameter, with type variables replaced by the type arguments of the bean class.
     */
    private Class<?> getWriteType(final Method writeMethod) {
        return resolveClass(writeMethod.getGenericParameterTypes()[0], writeMethod.getParameterTypes()[0]);
    }

    /**
     * Returns the class that the generic type stands for in the bean class, or the erased type if there is none.
     */
    private Class<?> resolveClass(final Type genericType, final Class<?> erasedType) {
        final Class<?> actualClass = getActualClass(genericType, typeVariables);
        return actualClass != null && erasedType.isAssignableFrom(actualClass) ? actualClass : erasedType;
    }

    /**
     * Prepares read-only {@link PropertyDesc}s for the components of a {@link Record}.
     * <p>
     * Each record component is registered as a read-only property whose read method is the component's
     * accessor (the prefix-less {@code name()} form). Records are immutable, so no write method is set.
     * </p>
     */
    protected void setupRecordPropertyDescs() {
        for (final RecordComponent component : beanClass.getRecordComponents()) {
            final Method accessor = component.getAccessor();
            if (accessor == null) {
                continue;
            }
            setupReadMethod(accessor, component.getName());
        }
    }

    /**
     * Prepares the getter method.
     *
     * @param readMethod
     *            the getter method
     * @param propertyName
     *            the property name
     */
    protected void setupReadMethod(final Method readMethod, final String propertyName) {
        final Class<?> propertyType = resolveClass(readMethod.getGenericReturnType(), readMethod.getReturnType());
        PropertyDescImpl propDesc = (PropertyDescImpl) propertyDescCache.get(propertyName);
        if (propDesc == null) {
            propDesc = new PropertyDescImpl(propertyName, propertyType, readMethod, null, null, this);
            addPropertyDesc(propDesc);
        } else if (propDesc.getPropertyType() != propertyType) {
            invalidPropertyNames.add(propertyName);
        } else {
            propDesc.setReadMethod(readMethod);
        }
    }

    /**
     * Prepares the setter method.
     *
     * @param writeMethod
     *            the setter method
     * @param propertyName
     *            the property name
     */
    protected void setupWriteMethod(final Method writeMethod, final String propertyName) {
        final Class<?> propertyType = getWriteType(writeMethod);
        PropertyDescImpl propDesc = (PropertyDescImpl) propertyDescCache.get(propertyName);
        if (propDesc == null) {
            propDesc = new PropertyDescImpl(propertyName, propertyType, null, writeMethod, null, this);
            addPropertyDesc(propDesc);
        } else if (propDesc.getPropertyType() != propertyType && propDesc.getPropertyType() != writeMethod.getParameterTypes()[0]
                && !hasSameErasure(propDesc, writeMethod)) {
            invalidPropertyNames.add(propertyName);
        } else {
            propDesc.setWriteMethod(writeMethod);
        }
    }

    /**
     * Adds a {@link PropertyDesc}.
     *
     * @param propertyDesc
     *            {@link PropertyDesc}
     */
    protected void addPropertyDesc(final PropertyDescImpl propertyDesc) {
        assertArgumentNotNull("propertyDesc", propertyDesc);
        propertyDescCache.put(propertyDesc.getPropertyName(), propertyDesc);
    }

    /**
     * Prepares the constructors.
     */
    protected void setupConstructorDescs() {
        for (final Constructor<?> constructor : beanClass.getConstructors()) {
            constructorDescs.add(new ConstructorDescImpl(this, constructor));
        }
    }

    /**
     * Prepares the methods.
     */
    protected void setupMethodDescs() {
        final ArrayMap<String, List<MethodDesc>> methodDescListMap = new ArrayMap<>();
        for (final Method method : beanClass.getMethods()) {
            if (method.isBridge() || method.isSynthetic()) {
                continue;
            }
            final String methodName = method.getName();
            List<MethodDesc> list = methodDescListMap.get(methodName);
            if (list == null) {
                list = new ArrayList<>();
                methodDescListMap.put(methodName, list);
            }
            list.add(new MethodDescImpl(this, method));
        }
        for (int i = 0; i < methodDescListMap.size(); ++i) {
            final List<MethodDesc> methodDescList = methodDescListMap.getAt(i);
            methodDescsCache.put(methodDescListMap.getKeyAt(i), methodDescList.toArray(new MethodDesc[methodDescList.size()]));
        }
    }

    /**
     * Prepares the fields.
     */
    protected void setupFieldDescs() {
        if (beanClass.isInterface()) {
            setupFieldDescsByInterface(beanClass);
        } else {
            setupFieldDescsByClass(beanClass);
        }
    }

    /**
     * Prepares the fields defined in the interface.
     *
     * @param interfaceClass
     *            the target interface
     */
    protected void setupFieldDescsByInterface(final Class<?> interfaceClass) {
        addFieldDescs(interfaceClass);
        final Class<?>[] interfaces = interfaceClass.getInterfaces();
        for (final Class<?> intf : interfaces) {
            setupFieldDescsByInterface(intf);
        }
    }

    /**
     * Prepares the fields defined in the class.
     *
     * @param targetClass
     *            the target class
     */
    private void setupFieldDescsByClass(final Class<?> targetClass) {
        addFieldDescs(targetClass);
        for (final Class<?> intf : targetClass.getInterfaces()) {
            setupFieldDescsByInterface(intf);
        }
        final Class<?> superClass = targetClass.getSuperclass();
        if (superClass != Object.class && superClass != null) {
            setupFieldDescsByClass(superClass);
        }
    }

    /**
     * Adds fields defined in the class or interface.
     *
     * @param clazz
     *            the target class or interface
     */
    protected void addFieldDescs(final Class<?> clazz) {
        for (final Field field : clazz.getDeclaredFields()) {
            final String fname = field.getName();
            if (fieldDescCache.containsKey(fname)) {
                continue;
            }
            setFieldAccessible(field);
            final FieldDescImpl fieldDesc = new FieldDescImpl(this, field);
            fieldDescCache.put(fname, fieldDesc);
            if (!FieldUtil.isInstanceField(field)) {
                continue;
            }
            if (hasPropertyDesc(fname)) {
                final PropertyDescImpl pd = (PropertyDescImpl) propertyDescCache.get(field.getName());
                pd.setField(field);
                continue;
            }
            if (FieldUtil.isPublicField(field)) {
                final Class<?> propertyType = resolveClass(field.getGenericType(), field.getType());
                final PropertyDescImpl pd = new PropertyDescImpl(field.getName(), propertyType, null, null, field, this);
                propertyDescCache.put(fname, pd);
            }
        }
    }

    private void setFieldAccessible(Field field) {
        // Lasta Di does not need private access to the classes of the JDK
        if (isJdkClass(field.getDeclaringClass())) {
            return;
        }
        try {
            field.setAccessible(true);
        } catch (RuntimeException e) {
            throw new BeanFieldSetAccessibleFailureException(beanClass, field, e);
        }
    }

    /**
     * Returns whether the class belongs to a module of the JDK, whose members cannot be made accessible.
     */
    static boolean isJdkClass(final Class<?> clazz) {
        final Module module = clazz.getModule();
        return module.isNamed() && (module.getName().startsWith("java.") || module.getName().startsWith("jdk."));
    }

    /**
     * Creates and returns a {@link ParameterizedClassDesc} representing the {@link Type}.
     *
     * @param type
     *            the type
     * @param map
     *            a {@link Map} with type variables as keys and type arguments as values for the parameterized type
     * @return a {@link ParameterizedClassDesc} representing the type
     * @deprecated use the {@code createParameterizedClassDesc} methods of {@link ParameterizedClassDescFactory}
     */
    @Deprecated(since = "0.8.0", forRemoval = false)
    protected static ParameterizedClassDesc createParameterizedClassDesc(final Type type, final Map<TypeVariable<?>, Type> map) {
        final Class<?> rowClass = getActualClass(type, map);
        if (rowClass == null) {
            return null;
        }
        final ParameterizedClassDescImpl desc = new ParameterizedClassDescImpl(rowClass);
        final Type[] parameterTypes = getGenericParameters(type);
        if (parameterTypes == null) {
            return desc;
        }
        final ParameterizedClassDesc[] parameterDescs = new ParameterizedClassDesc[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; ++i) {
            parameterDescs[i] = createParameterizedClassDesc(parameterTypes[i], map);
        }
        desc.setArguments(parameterDescs);
        return desc;
    }

    /** The getters and setters found for one property */
    private record Accessors(String propertyName, List<Method> getters, List<Method> setters) {
    }

}
