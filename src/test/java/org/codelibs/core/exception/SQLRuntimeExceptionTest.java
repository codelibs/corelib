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
package org.codelibs.core.exception;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

import org.codelibs.core.misc.LocaleUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * @author manhole
 */
public class SQLRuntimeExceptionTest {

    @Before
    public void setUp() throws Exception {
        LocaleUtil.setDefault(() -> Locale.JAPANESE);
    }

    @After
    public void tearDown() throws Exception {
        LocaleUtil.setDefault(null);
    }

    /**
     * @throws Exception
     */
    @Test
    public void testErrorMessage_ja() throws Exception {
        // ## Arrange ##
        final SQLException sqlException = new SQLException("some reason", "fooState", 7650);
        final SQLException sqlException2 = new SQLException("hoge reason", "barState", 7660);
        final SQLException sqlException3 = new SQLException("fuga reason", "bazState", 7670);
        sqlException.setNextException(sqlException2);
        sqlException2.setNextException(sqlException3);

        final SQLRuntimeException sqlRuntimeException = new SQLRuntimeException(sqlException);

        // ## Act ##
        final String message = sqlRuntimeException.getMessage();

        // ## Assert ##
        assertContains(message, "ErrorCode=7650");
        assertContains(message, "SQLState=fooState");
        assertContains(message, "some reason");
        assertContains(message, "ErrorCode=7660");
        assertContains(message, "SQLState=barState");
        assertContains(message, "hoge reason");
        assertContains(message, "ErrorCode=7670");
        assertContains(message, "SQLState=bazState");
        assertContains(message, "fuga reason");
    }

    /**
     * @throws Exception
     */
    @Test
    public void testErrorMessage_en() throws Exception {
        // ## Arrange ##
        LocaleUtil.setDefault(() -> Locale.ENGLISH);
        final SQLException sqlException = new SQLException("manyReason", "barState", 1234);

        final SQLRuntimeException sqlRuntimeException = new SQLRuntimeException(sqlException);

        // ## Act ##
        final String message = sqlRuntimeException.getMessage();

        // ## Assert ##
        assertContains(message, "ErrorCode=1234");
        assertContains(message, "SQLState=barState");
        assertContains(message, "manyReason");
    }

    /**
     * @throws Exception
     */
    @Test
    public void testNextException() throws Exception {
        final SQLException sqlException = new SQLException("a", "s1", 1);
        sqlException.setNextException(new SQLException("b", "s2", 2));

        assertThat(new SQLRuntimeException(sqlException).getMessage(), is("[ECL0072]SQLException(SQL=[], "
                + "Message=[a : [SQLException(Message=[b], ErrorCode=2, SQLState=s2) occurred]], ErrorCode=1, SQLState=s1) occurred"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCauseChain() throws Exception {
        final SQLException sqlException = new SQLException("a", "s1", 1, new IOException("b", new IOException("c")));

        assertThat(new SQLRuntimeException(sqlException).getMessage(),
                is("[ECL0072]SQLException(SQL=[], Message=[a : [b], [c]], ErrorCode=1, SQLState=s1) occurred"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testSql() throws Exception {
        final ClSQLException sqlException = new ClSQLException("ECL0001", new Object[] { "x" }, "s1", 1, "select 1");

        assertThat(new SQLRuntimeException(sqlException).getMessage(),
                is("[ECL0072]SQLException(SQL=[select 1], Message=[[ECL0001]x not found], ErrorCode=1, SQLState=s1) occurred"));
    }

    /**
     * @throws Exception
     */
    @Test(timeout = 10000)
    public void testCyclicCauseChain() throws Exception {
        final SQLException p = new SQLException("p", "s1", 1);
        final SQLException q = new SQLException("q", "s2", 2);
        p.initCause(q);
        q.initCause(p);

        assertContains(new SQLRuntimeException(p).getMessage(), "Message=[p : [q]]");
    }

    /**
     * @throws Exception
     */
    @Test(timeout = 10000)
    public void testCyclicNextExceptionChain() throws Exception {
        final SQLException p = new SQLException("p", "s1", 1);
        final SQLException q = new SQLException("q", "s2", 2);
        p.setNextException(q);
        q.setNextException(p);

        assertContains(new SQLRuntimeException(p).getMessage(),
                "Message=[p : [SQLException(Message=[q], ErrorCode=2, SQLState=s2) occurred]]");
    }

    private void assertContains(final String s, final String contained) {
        assertThat(s, s.indexOf(contained) > -1, is(true));
    }

}
