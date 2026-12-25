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

import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import junit.framework.TestCase;

import org.codelibs.core.exception.SAXRuntimeException;
import org.codelibs.core.io.ResourceUtil;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.Parser;
import org.xml.sax.SAXException;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

/**
 * {@link SAXParserFactoryUtil}のテストです。
 *
 * @author koichik
 */
public class SAXParserFactoryUtilTest extends TestCase {

    boolean included;

    /**
     * {@link SAXParserFactoryUtil#setXIncludeAware}のテストです。
     *
     * @throws Exception
     */
    public void testSetXIncludeAware() throws Exception {
        final SAXParserFactory spf = SAXParserFactoryUtil.newInstance();
        SAXParserFactoryUtil.setXIncludeAware(spf, true);
        spf.setNamespaceAware(true);
        final SAXParser parser = SAXParserFactoryUtil.newSAXParser(spf);

        final InputSource is = new InputSource(ResourceUtil.getResourceAsStream("org/codelibs/core/xml/include.xml"));
        is.setSystemId("include.xml");
        parser.parse(is, new DefaultHandler() {

            @Override
            public void startElement(final String uri, final String localName, final String qName, final Attributes attributes)
                    throws SAXException {
                if ("bar".equals(qName)) {
                    included = true;
                }
            }

            @Override
            public InputSource resolveEntity(final String publicId, final String systemId) throws IOException, SAXException {
                final InputSource is = new InputSource(ResourceUtil.getResourceAsStream("org/codelibs/core/xml/included.xml"));
                is.setSystemId("included.xml");
                return is;
            }

        });
        assertTrue(included);
    }

    /**
     * The JDK parser refuses a document with an external DTD, and an external entity is not loaded.
     *
     * @throws Exception
     */
    public void testExternalAccessIsRefused() throws Exception {
        final File secret = tempFile("secret.txt", "secret");
        final File dtd = tempFile("a.dtd", "<!ENTITY x \"from-dtd\">");

        assertEquals("", textOf("<!DOCTYPE a [<!ENTITY x SYSTEM \"" + secret.toURI() + "\">]><a>&x;</a>"));
        try {
            textOf("<!DOCTYPE a SYSTEM \"" + dtd.toURI() + "\"><a>&x;</a>");
            fail();
        } catch (final SAXRuntimeException expected) {
            // access to the external DTD is not allowed
        }
    }

    /**
     * A parser without the JAXP access property does not load the external DTD.
     *
     * @throws Exception
     */
    public void testParserWithoutAccessPropertiesDoesNotLoadExternalDtd() throws Exception {
        final File dtd = tempFile("a.dtd", "<!ENTITY x \"from-dtd\">");
        final String property = SAXParserFactory.class.getName();
        final String previous = System.setProperty(property, UnrestrictedSAXParserFactory.class.getName());
        try {
            assertEquals("", textOf("<!DOCTYPE a SYSTEM \"" + dtd.toURI() + "\"><a>&x;</a>"));
        } finally {
            if (previous == null) {
                System.clearProperty(property);
            } else {
                System.setProperty(property, previous);
            }
        }
    }

    private static File tempFile(final String name, final String content) throws IOException {
        final File file = File.createTempFile("corelib", name);
        file.deleteOnExit();
        Files.writeString(file.toPath(), content);
        return file;
    }

    private static String textOf(final String xml) {
        final StringBuilder buf = new StringBuilder();
        SAXParserUtil.parse(SAXParserFactoryUtil.newSAXParser(), new InputSource(new StringReader(xml)), new DefaultHandler() {

            @Override
            public void characters(final char[] ch, final int start, final int length) {
                buf.append(ch, start, length);
            }
        });
        return buf.toString();
    }

    /**
     * Stands in for a factory such as Apache Xerces: its parsers do not know the JAXP access properties, and secure
     * processing does not restrict external access.
     */
    /**
     * @throws Exception
     */
    public void testExternalDtdIsNotLoadedWhenSystemPropertyAllowsIt() throws Exception {
        final String key = "javax.xml.accessExternalDTD";
        final String original = System.getProperty(key);
        System.setProperty(key, "all");
        try {
            // fails with a FileNotFoundException if the DTD is read
            SAXParserFactoryUtil.newSAXParser()
                    .parse(new InputSource(new StringReader("<!DOCTYPE a SYSTEM \"file:///no/such/file.dtd\"><a/>")), new DefaultHandler());
        } finally {
            if (original == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, original);
            }
        }
    }

    public static class UnrestrictedSAXParserFactory extends SAXParserFactory {

        private final SAXParserFactory delegate = SAXParserFactory.newDefaultInstance();

        @Override
        public SAXParser newSAXParser() throws ParserConfigurationException, SAXException {
            final SAXParser parser = delegate.newSAXParser();
            return new SAXParser() {

                @SuppressWarnings("deprecation")
                @Override
                public Parser getParser() throws SAXException {
                    return parser.getParser();
                }

                @Override
                public XMLReader getXMLReader() throws SAXException {
                    return parser.getXMLReader();
                }

                @Override
                public boolean isNamespaceAware() {
                    return parser.isNamespaceAware();
                }

                @Override
                public boolean isValidating() {
                    return parser.isValidating();
                }

                @Override
                public void setProperty(final String name, final Object value) throws SAXNotRecognizedException, SAXNotSupportedException {
                    parser.setProperty(name, value);
                }

                @Override
                public Object getProperty(final String name) throws SAXNotRecognizedException, SAXNotSupportedException {
                    if (XMLConstants.ACCESS_EXTERNAL_DTD.equals(name)) {
                        throw new SAXNotRecognizedException(name);
                    }
                    return parser.getProperty(name);
                }
            };
        }

        @Override
        public void setFeature(final String name, final boolean value)
                throws ParserConfigurationException, SAXNotRecognizedException, SAXNotSupportedException {
            if (!XMLConstants.FEATURE_SECURE_PROCESSING.equals(name)) {
                delegate.setFeature(name, value);
            }
        }

        @Override
        public boolean getFeature(final String name)
                throws ParserConfigurationException, SAXNotRecognizedException, SAXNotSupportedException {
            return delegate.getFeature(name);
        }
    }
}
