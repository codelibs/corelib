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
package org.codelibs.core.message;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.codelibs.core.misc.DisposableUtil;
import org.codelibs.core.misc.LocaleUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * @author higa
 */
public class MessageFormatterTest {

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
    public void testGetMessage() throws Exception {
        final String s = MessageFormatter.getMessage("EMSG0000");
        System.out.println(s);
        assertThat(s, is("[EMSG0000]test"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetMessageWithArgs() throws Exception {
        final String s = MessageFormatter.getMessage("EMSG0001", "hoge");
        System.out.println(s);
        assertThat(s, is("[EMSG0001]hogeが見つかりません"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetMessageIllegalSystemName() throws Exception {
        final String s = MessageFormatter.getMessage("EXXX0001");
        System.out.println(s);
        assertThat(s, is("[EXXX0001]"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetMessageIllegalMessageCode() throws Exception {
        final String s = MessageFormatter.getMessage("EMSGxxxx");
        System.out.println(s);
        assertThat(s, is("[EMSGxxxx]"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetMessageIllegalMessageCode2() throws Exception {
        final String s = MessageFormatter.getMessage(null);
        System.out.println(s);
        assertThat(s, is("[]"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetMessageIllegalArgs() throws Exception {
        final String s = MessageFormatter.getMessage("EMSG0001");
        System.out.println(s);
        assertThat(s, is("[EMSG0001]{0}が見つかりません"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetMessageLongForm() throws Exception {
        final String s = MessageFormatter.getMessage("EMsgLongSystemName0001");
        System.out.println(s);
        assertThat(s, is(notNullValue()));
        assertThat(s, is(equalTo("[EMsgLongSystemName0001]Hoge Hoge")));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testDispose() throws Exception {
        DisposableUtil.dispose();
        assertThat(MessageFormatter.initialized, is(not(true)));

        MessageFormatter.getMessage("EMSG0000");
        assertThat(MessageFormatter.initialized, is(true));

        DisposableUtil.dispose();
        assertThat(MessageFormatter.initialized, is(not(true)));
    }

    /**
     * The thread that initializes the MessageFormatter must not keep its lock while it waits for the DisposableUtil lock.
     *
     * @throws Exception
     */
    @Test(timeout = 10000)
    public void testGetMessageWhileDisposableUtilIsLocked() throws Exception {
        DisposableUtil.dispose();
        final Thread initializer = new Thread(() -> MessageFormatter.getMessage("EMSG0000"));
        initializer.setDaemon(true);
        final Thread holder = new Thread(() -> {
            synchronized (DisposableUtil.class) {
                initializer.start();
                while (initializer.getState() != Thread.State.BLOCKED && initializer.getState() != Thread.State.TERMINATED) {
                    Thread.onSpinWait();
                }
                MessageFormatter.getMessage("EMSG0000");
            }
        });
        holder.setDaemon(true);
        holder.start();

        holder.join(5000);
        assertThat(holder.isAlive(), is(false));
        initializer.join(5000);
        assertThat(initializer.isAlive(), is(false));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testArgumentsAreFormattedForTheLocaleOfThePattern() throws Exception {
        final Locale defaultLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.GERMANY);
            LocaleUtil.setDefault(() -> Locale.ENGLISH);
            assertThat(MessageFormatter.getSimpleMessage("ECL0001", 1234.5), is("1,234.5 not found"));
        } finally {
            Locale.setDefault(defaultLocale);
        }
    }

    /**
     * @throws Exception
     */
    @Test
    public void testArgumentWhoseToStringThrows() throws Exception {
        final Object arg = new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException("broken toString");
            }
        };
        assertThat(MessageFormatter.getSimpleMessage("EMSG0001", arg), is(arg.getClass().getName()));
        assertThat(MessageFormatter.getSimpleMessage("EXXX0001", "a", arg, null), is("a, " + arg.getClass().getName() + ", null"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testCoreMessages() throws Exception {
        LocaleUtil.setDefault(() -> Locale.ENGLISH);
        assertThat(MessageFormatter.getSimpleMessage("ECL0014", "i"), is("argument[i] is illegal. because the array index is negative."));
        assertThat(MessageFormatter.getSimpleMessage("ECL0015", "i", "3"),
                is("argument[i] is illegal. because the array index is not less than the array size[3]."));
        assertThat(MessageFormatter.getSimpleMessage("ECL0098", "a", "b", "c", "d", "e", "f", "g", "h", "i", "j"),
                is("Exception occurred when value(h) of class f[g] is set to c[d] property(e) of class(a)[b]. Target class is (i)[j]."));
        assertThat(MessageFormatter.getSimpleMessage("WCL0013", "p", "u"),
                is("Protocol of URL(u) corresponding to root package(p) is unknown."));
        assertThat(MessageFormatter.getSimpleMessage("WCL0014", "p"),
                is("resource corresponding to root package(p) was not found from the class path."));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testEveryMessageCodeInTheSourcesHasAPattern() throws Exception {
        final Pattern code = Pattern.compile("\"([DIWEF]CL\\d{4})\"");
        final Set<String> codes = new TreeSet<>();
        try (Stream<Path> paths = Files.walk(Path.of("src/main/java"))) {
            for (final Path path : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                code.matcher(Files.readString(path)).results().forEach(r -> codes.add(r.group(1)));
            }
        }
        assertThat(codes.contains("ECL0008"), is(true));
        for (final String messageCode : codes) {
            assertThat(messageCode, MessageFormatter.getPattern(messageCode), is(notNullValue()));
        }
    }

}
