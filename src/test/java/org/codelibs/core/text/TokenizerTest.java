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
package org.codelibs.core.text;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import org.junit.Test;

/**
 * @author higa
 *
 */
public class TokenizerTest {

    /**
     * @throws Exception
     */
    @Test
    public void testEOF() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("");
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_EOF));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_EOF));
    }

    /**
     * {@code getReadString} must not throw when called before any token has been read.
     *
     * @throws Exception
     */
    @Test
    public void testGetReadStringBeforeNextToken() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("abc");
        assertThat(tokenizer.getReadString(), is(""));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testWhitespace() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("\t       \n");
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_EOF));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testHyphen() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("       - ");
        assertThat(tokenizer.nextToken(), is((int) '-'));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_EOF));
    }

    /**
     * @throws Exception
     */
    @Test
    public void pend_testDot() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("abc.hoge");
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_WORD));
        assertThat(tokenizer.getStringValue(), is("abc.hoge"));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_EOF));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testGetReadString() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("abc def");
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_WORD));
        assertThat(tokenizer.getReadString(), is("abc"));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_WORD));
        assertThat(tokenizer.getReadString(), is("abc def"));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_EOF));
        assertThat(tokenizer.getReadString(), is("abc def"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testQuote() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("'a b''c' d");
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_QUOTE));
        assertThat(tokenizer.getStringValue(), is("a b'c"));
        assertThat(tokenizer.getReadString(), is("'a b''c'"));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_WORD));
        assertThat(tokenizer.getReadString(), is("'a b''c' d"));
    }

    /**
     * @throws Exception
     */
    @Test
    public void testUnterminatedQuote() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("'abc");
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_QUOTE));
        assertThat(tokenizer.getStringValue(), is("abc"));
        assertThat(tokenizer.getReadString(), is("'abc"));
    }

    /**
     * Letters from U+00C0 to U+00FF are word characters.
     *
     * @throws Exception
     */
    @Test
    public void testLatin1Letters() throws Exception {
        final Tokenizer tokenizer = new Tokenizer("caf\u00e9 \u00c0\u00ff \u0151r");
        for (final String word : new String[] { "caf\u00e9", "\u00c0\u00ff", "\u0151r" }) {
            assertThat(tokenizer.nextToken(), is(Tokenizer.TT_WORD));
            assertThat(tokenizer.getStringValue(), is(word));
        }
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_EOF));
    }

    /**
     * Characters beyond the character type array are word characters.
     *
     * @throws Exception
     */
    @Test
    public void testShortCtype() throws Exception {
        final byte[] ctype = new byte[128];
        Tokenizer.setup(ctype);
        final Tokenizer tokenizer = new Tokenizer("\u00e9 caf\u00e9 -\u00e9", ctype);
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_WORD));
        assertThat(tokenizer.getStringValue(), is("\u00e9"));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_WORD));
        assertThat(tokenizer.getStringValue(), is("caf\u00e9"));
        assertThat(tokenizer.nextToken(), is((int) '-'));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_WORD));
        assertThat(tokenizer.getStringValue(), is("\u00e9"));
        assertThat(tokenizer.nextToken(), is(Tokenizer.TT_EOF));
    }

}
