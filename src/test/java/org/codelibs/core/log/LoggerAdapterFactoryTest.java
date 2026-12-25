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
package org.codelibs.core.log;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.lang.reflect.Field;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/**
 * Tests which logging framework {@link Logger} selects. SLF4J and Commons Logging bind once per class loader, so each
 * test loads the class path again in a class loader of its own.
 */
public class LoggerAdapterFactoryTest {

    private static final String SLF4J_PROVIDER = "slf4j.provider";

    private static final String JCL_FACTORY = "org.apache.commons.logging.LogFactory";

    /**
     * @throws Exception
     */
    @Test
    public void testSlf4jWithProvider() throws Exception {
        final Map<String, String> properties = Map.of(SLF4J_PROVIDER, CapturingSlf4jProvider.class.getName());
        withNewClassLoader(properties, loader -> {
            assertThat(getFactoryName(loader), is("Slf4jLoggerAdapterFactory"));

            final Class<?> loggerClass = loader.loadClass(Logger.class.getName());
            final Object logger = loggerClass.getMethod("getLogger", Class.class).invoke(null, String.class);
            loggerClass.getMethod("info", Object.class).invoke(logger, "a {}");
            loggerClass.getMethod("fatal", Object.class, Throwable.class).invoke(logger, "b", new Exception("cause"));
            loggerClass.getMethod("debug", Object.class).invoke(logger, "disabled");

            final Object entries = loader.loadClass(CapturingSlf4jProvider.class.getName()).getField("ENTRIES").get(null);
            assertThat(entries, is((Object) List.of("INFO java.lang.String a {}", "ERROR java.lang.String b cause")));
        });
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSlf4jWithoutProvider() throws Exception {
        final Map<String, String> properties = Map.of(JCL_FACTORY, "org.apache.commons.logging.impl.LogFactoryImpl");
        withNewClassLoader(properties, loader -> assertThat(getFactoryName(loader), is("JclLoggerAdapterFactory")));
    }

    /**
     * Commons Logging 1.3 writes through SLF4J when it is on the class path, which drops the messages without a provider.
     *
     * @throws Exception
     */
    @Test
    public void testCommonsLoggingOnSlf4jWithoutProvider() throws Exception {
        withNewClassLoader(Map.of(), loader -> assertThat(getFactoryName(loader), is("JulLoggerAdapterFactory")));
    }

    private static String getFactoryName(final ClassLoader loader) throws ReflectiveOperationException {
        final Field field = loader.loadClass(Logger.class.getName()).getDeclaredField("factory");
        field.setAccessible(true);
        return field.get(null).getClass().getSimpleName();
    }

    private interface Action {
        void run(ClassLoader loader) throws Exception;
    }

    private static void withNewClassLoader(final Map<String, String> properties, final Action action) throws Exception {
        final Map<String, String> saved = new HashMap<>();
        for (final String key : List.of(SLF4J_PROVIDER, JCL_FACTORY)) {
            saved.put(key, System.getProperty(key));
            setProperty(key, properties.get(key));
        }
        final Thread thread = Thread.currentThread();
        final ClassLoader contextClassLoader = thread.getContextClassLoader();
        try (URLClassLoader loader = new URLClassLoader(getClassPath(), ClassLoader.getPlatformClassLoader())) {
            thread.setContextClassLoader(loader);
            action.run(loader);
        } finally {
            thread.setContextClassLoader(contextClassLoader);
            saved.forEach(LoggerAdapterFactoryTest::setProperty);
        }
    }

    private static void setProperty(final String key, final String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    private static URL[] getClassPath() throws MalformedURLException {
        final String[] entries = System.getProperty("java.class.path").split(File.pathSeparator);
        final URL[] urls = new URL[entries.length];
        for (int i = 0; i < entries.length; i++) {
            urls[i] = new File(entries[i]).toURI().toURL();
        }
        return urls;
    }

}
