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

import java.util.LinkedHashMap;
import java.util.Map;

import org.codelibs.core.exception.IllegalKeyOfBeanMapException;

/**
 * A map with String keys that throws an exception when accessing (get) a non-existent key.
 * <p>
 * The {@code equals} of another map calls {@link #get(Object)}, so comparing for example a {@code HashMap} of the same size
 * with a {@code BeanMap} that lacks one of its keys throws the exception as well. Call {@code beanMap.equals(other)} instead.
 * </p>
 *
 * @author higa
 */
public class BeanMap extends LinkedHashMap<String, Object> {

    private static final long serialVersionUID = 1;

    /**
     * Creates a new {@link BeanMap}.
     */
    public BeanMap() {
    }

    @Override
    public Object get(final Object key) {
        if (!containsKey(key)) {
            throw new IllegalKeyOfBeanMapException(key, this);
        }
        return super.get(key);
    }

    @Override
    public boolean equals(final Object o) {
        // AbstractMap.equals calls get() on the other map, which throws for a missing key if that is a BeanMap
        return o == this || o instanceof final Map<?, ?> map && entrySet().equals(map.entrySet());
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

}
