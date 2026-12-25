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
package org.codelibs.core.xml;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import javax.xml.parsers.DocumentBuilder;

import junit.framework.TestCase;

import org.codelibs.core.io.ResourceUtil;
import org.w3c.dom.CDATASection;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

/**
 * @author higa
 *
 */
public class DomUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testGetContentsAsStream() throws Exception {
        final String contents = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><foo>\u3042</foo>";
        assertBytes(contents.getBytes(StandardCharsets.UTF_8), DomUtil.getContentsAsStream(contents, "UTF-8"));
        assertBytes(contents.getBytes(StandardCharsets.UTF_16), DomUtil.getContentsAsStream(contents, "UTF-16"));
        // without an encoding, UTF-8 is used whatever the default charset is
        assertBytes(contents.getBytes(StandardCharsets.UTF_8), DomUtil.getContentsAsStream(contents));
        assertBytes(contents.getBytes(StandardCharsets.UTF_8), DomUtil.getContentsAsStream(contents, null));
    }

    /**
     * @throws Exception
     */
    public void testToString() throws Exception {
        final DocumentBuilder builder = DocumentBuilderFactoryUtil.newDocumentBuilder();
        final Document doc = DocumentBuilderUtil.parse(builder, ResourceUtil.getResourceAsStream("org/codelibs/core/xml/test1.xml"));
        final Element root = doc.getDocumentElement();
        final String contents = DomUtil.toString(root);
        assertEquals("<tag1 attr1=\"aaa\" attr2=\"bbb\">\n  111\n  222\n  <tag2>c c </tag2>\n  <tag2>ddd</tag2>\n"
                + "  <tag3>\n    <tag4>eee</tag4>\n    <tag5>ddd</tag5>\n  </tag3>\n  333\n</tag1>", contents);
    }

    /**
     * Tabs and line breaks written as character references survive a round trip.
     *
     * @throws Exception
     */
    public void testToStringKeepsWhitespaceReferences() throws Exception {
        final Element root = parse("<a b=\"x&#10;y&#9;z&#13;w\">t&#13;u</a>").getDocumentElement();
        final Element reparsed = parse(DomUtil.toString(root)).getDocumentElement();
        assertEquals("x\ny\tz\rw", reparsed.getAttribute("b"));
        assertEquals("t\ru", reparsed.getTextContent());
    }

    /**
     * @throws Exception
     */
    public void testToStringEscapesMarkup() throws Exception {
        final Element root = parse("<a b=\"&lt;&gt;&amp;&quot;\">&lt;&gt;&amp;\"</a>").getDocumentElement();
        assertEquals("<a b=\"&lt;&gt;&amp;&quot;\">&lt;&gt;&amp;\"</a>", DomUtil.toString(root));
    }

    /**
     * CDATA that contains the end of a section must not turn into markup.
     *
     * @throws Exception
     */
    public void testToStringCdataWithSectionEnd() throws Exception {
        final String data = "x]]><evil/><![CDATA[y]]>";
        final Document doc = DocumentBuilderFactoryUtil.newDocumentBuilder().newDocument();
        final Element root = doc.createElement("a");
        final CDATASection cdata = doc.createCDATASection(data);
        root.appendChild(cdata);
        doc.appendChild(root);

        final Element reparsed = parse(DomUtil.toString(doc)).getDocumentElement();
        assertEquals(0, reparsed.getElementsByTagName("evil").getLength());
        assertEquals(data, reparsed.getTextContent());
    }

    private static Document parse(final String xml) {
        return DocumentBuilderUtil.parse(DocumentBuilderFactoryUtil.newDocumentBuilder(), DomUtil.getContentsAsStream(xml));
    }

    private static void assertBytes(final byte[] expected, final InputStream actual) throws Exception {
        try (actual) {
            final byte[] bytes = actual.readAllBytes();
            assertEquals(new String(expected, StandardCharsets.ISO_8859_1), new String(bytes, StandardCharsets.ISO_8859_1));
        }
    }
}
