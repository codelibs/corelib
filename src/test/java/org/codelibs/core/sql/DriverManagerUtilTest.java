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
package org.codelibs.core.sql;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;

import org.junit.After;
import org.junit.Test;

/**
 * Tests for {@link DriverManagerUtil}.
 */
public class DriverManagerUtilTest {

    @After
    public void tearDown() {
        DriverManager.drivers().filter(StubDriver.class::isInstance).toList().forEach(DriverManagerUtil::deregisterDriver);
    }

    @Test
    public void testRegisterDriverByNameDoesNotRegisterTwice() {
        // initializing SelfRegisteringDriver registers one instance
        DriverManagerUtil.registerDriver(SelfRegisteringDriver.class.getName());
        assertThat(countOf(SelfRegisteringDriver.class), is(1L));
    }

    @Test
    public void testRegisterDriverByName() {
        DriverManagerUtil.registerDriver(StubDriver.class.getName());
        assertThat(countOf(StubDriver.class), is(1L));
    }

    @Test
    public void testRegisterDriverByClass() {
        DriverManagerUtil.registerDriver(StubDriver.class);
        assertThat(countOf(StubDriver.class), is(1L));
    }

    @Test
    public void testDeregisterAllDrivers() {
        DriverManagerUtil.registerDriver(new StubDriver());
        DriverManagerUtil.deregisterAllDrivers();
        assertThat(countOf(StubDriver.class), is(0L));
    }

    @Test
    public void testDeregisterAllDriversKeepsDriversOfParentClassLoader() throws Exception {
        DriverManagerUtil.registerDriver(new StubDriver());

        // the library loaded again by a child of the class loader that has the driver, as in a web application
        final ClassLoader child = new LibraryClassLoader(getClass().getClassLoader());
        final Class<?> util = child.loadClass(DriverManagerUtil.class.getName());
        assertThat(util.getClassLoader() == child, is(true));
        util.getMethod("deregisterAllDrivers").invoke(null);

        assertThat(countOf(StubDriver.class), is(1L));
    }

    private static long countOf(final Class<?> driverClass) {
        return DriverManager.drivers().filter(driver -> driver.getClass() == driverClass).count();
    }

    /** Loads DriverManagerUtil and what it uses by itself, and leaves everything else to the parent. */
    private static class LibraryClassLoader extends ClassLoader {

        LibraryClassLoader(final ClassLoader parent) {
            super(parent);
        }

        @Override
        protected Class<?> loadClass(final String name, final boolean resolve) throws ClassNotFoundException {
            if (!name.startsWith("org.codelibs.core.") || name.startsWith(DriverManagerUtilTest.class.getName())) {
                return super.loadClass(name, resolve);
            }
            synchronized (getClassLoadingLock(name)) {
                Class<?> clazz = findLoadedClass(name);
                if (clazz == null) {
                    try (InputStream is = getParent().getResourceAsStream(name.replace('.', '/') + ".class")) {
                        final byte[] bytes = is.readAllBytes();
                        clazz = defineClass(name, bytes, 0, bytes.length);
                    } catch (final IOException e) {
                        throw new ClassNotFoundException(name, e);
                    }
                }
                return clazz;
            }
        }
    }

    /** A driver that does not register itself. */
    public static class StubDriver implements Driver {

        @Override
        public Connection connect(final String url, final Properties info) {
            return null;
        }

        @Override
        public boolean acceptsURL(final String url) {
            return false;
        }

        @Override
        public DriverPropertyInfo[] getPropertyInfo(final String url, final Properties info) {
            return new DriverPropertyInfo[0];
        }

        @Override
        public int getMajorVersion() {
            return 1;
        }

        @Override
        public int getMinorVersion() {
            return 0;
        }

        @Override
        public boolean jdbcCompliant() {
            return false;
        }

        @Override
        public Logger getParentLogger() {
            return Logger.getGlobal();
        }
    }

    /** A driver that registers itself when its class is initialized, as JDBC requires. */
    public static class SelfRegisteringDriver extends StubDriver {

        static {
            try {
                DriverManager.registerDriver(new SelfRegisteringDriver());
            } catch (final SQLException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }
}
