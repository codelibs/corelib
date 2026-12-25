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
package org.codelibs.core.collection;

import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * {@link ArrayMap} that is case-insensitive for keys.
 * <p>
 * Keys are converted to lower case with {@link Locale#ROOT} when they are stored; the original spelling is not kept.
 * Use {@code new TreeMap<>(String.CASE_INSENSITIVE_ORDER)} if it must be kept.
 * </p>
 *
 * @author higa
 * @param <V> the type of values
 */
public class CaseInsensitiveMap<V> extends ArrayMap<String, V> {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a {@link CaseInsensitiveMap}.
     */
    public CaseInsensitiveMap() {
    }

    /**
     * Creates a {@link CaseInsensitiveMap}.
     *
     * @param capacity the initial capacity
     */
    public CaseInsensitiveMap(final int capacity) {
        super(capacity);
    }

    /**
     * Returns whether the key is contained.
     *
     * @param key the key
     * @return whether the key is contained
     */
    public boolean containsKey(final String key) {
        return super.containsKey(convertKey(key));
    }

    @Override
    public V get(final Object key) {
        return super.get(convertKey(key));
    }

    @Override
    public final V put(final String key, final V value) {
        return super.put(convertKey(key), value);
    }

    @Override
    public void putAll(final Map<? extends String, ? extends V> map) {
        for (final Map.Entry<? extends String, ? extends V> entry : map.entrySet()) {
            put(convertKey(entry.getKey()), entry.getValue());
        }
    }

    @Override
    public final V remove(final Object key) {
        return super.remove(convertKey(key));
    }

    @Override
    public boolean containsKey(final Object key) {
        return super.containsKey(convertKey(key));
    }

    /**
     * Returns a view of the keys whose {@code contains}, {@code remove}, {@code removeAll} and {@code retainAll}
     * methods are case-insensitive.
     *
     * @return the keys of this map
     */
    @Override
    public Set<String> keySet() {
        final Set<String> keys = super.keySet();
        return new AbstractSet<>() {
            @Override
            public Iterator<String> iterator() {
                return keys.iterator();
            }

            @Override
            public int size() {
                return keys.size();
            }

            @Override
            public boolean contains(final Object o) {
                return containsKey(o);
            }

            @Override
            public boolean remove(final Object o) {
                if (!containsKey(o)) {
                    return false;
                }
                CaseInsensitiveMap.this.remove(o);
                return true;
            }

            @Override
            public boolean removeAll(final Collection<?> c) {
                boolean modified = false;
                for (final Object o : c.toArray()) {
                    modified |= remove(o);
                }
                return modified;
            }

            @Override
            public boolean retainAll(final Collection<?> c) {
                final CaseInsensitiveMap<Boolean> retained = new CaseInsensitiveMap<>();
                for (final Object o : c) {
                    retained.put(Objects.toString(o, null), Boolean.TRUE);
                }
                return removeIf(key -> !retained.containsKey(key));
            }

            @Override
            public void clear() {
                keys.clear();
            }
        };
    }

    private static String convertKey(final Object key) {
        if (key == null) {
            return null;
        }
        return key.toString().toLowerCase(Locale.ROOT);
    }

}
