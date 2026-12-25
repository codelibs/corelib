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

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.codelibs.core.exception.SAXRuntimeException;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Tests for {@link DocumentBuilderFactoryUtil}.
 */
public class DocumentBuilderFactoryUtilTest {

    private static final String FACTORY_PROPERTY = DocumentBuilderFactory.class.getName();

    /** Files referred to by the documents. */
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private String externalEntity;

    private String externalDtd;

    private String externalParameterEntity;

    @Before
    public void setUp() throws IOException {
        final String secret = write("secret.txt", "secret");
        final String dtd = write("a.dtd", "<!ENTITY x \"from-dtd\">");
        final String parameter = write("p.ent", "<!ENTITY x \"from-parameter-entity\">");
        externalEntity = "<!DOCTYPE a [<!ENTITY x SYSTEM \"" + secret + "\">]><a>&x;</a>";
        externalDtd = "<!DOCTYPE a SYSTEM \"" + dtd + "\"><a>&x;</a>";
        externalParameterEntity = "<!DOCTYPE a [<!ENTITY % p SYSTEM \"" + parameter + "\"> %p;]><a>&x;</a>";
    }

    @Test
    public void testExternalAccessIsRefusedByDefault() {
        for (final String xml : new String[] { externalEntity, externalDtd, externalParameterEntity }) {
            assertThrows(xml, SAXRuntimeException.class, () -> textOf(DocumentBuilderFactoryUtil.newInstance(), xml));
            assertThrows(xml, SAXRuntimeException.class, () -> textOf(DocumentBuilderFactoryUtil.newInstance(false), xml));
        }
    }

    @Test
    public void testExternalAccessCanBeAllowed() throws Exception {
        final DocumentBuilderFactory factory = DocumentBuilderFactoryUtil.newInstance(true);
        assertThat(textOf(factory, externalEntity), is("secret"));
        assertThat(textOf(factory, externalDtd), is("from-dtd"));
        assertThat(textOf(factory, externalParameterEntity), is("from-parameter-entity"));
    }

    @Test
    public void testParserWithoutAccessPropertiesLoadsNothingExternal() throws Exception {
        final String previous = System.setProperty(FACTORY_PROPERTY, UnrestrictedFactory.class.getName());
        try {
            final DocumentBuilderFactory factory = DocumentBuilderFactoryUtil.newInstance();
            assertThat(factory.getClass() == UnrestrictedFactory.class, is(true));
            assertThat(textOf(factory, externalEntity), is(""));
            assertThat(textOf(factory, externalDtd), is(""));
            // the declaration of x has not been read, which this parser reports for a parameter entity
            assertThrows(SAXRuntimeException.class, () -> textOf(factory, externalParameterEntity));
        } finally {
            restore(previous);
        }
    }

    @Test
    public void testParserWithoutAccessPropertiesAllowsExternalAccess() throws Exception {
        final String previous = System.setProperty(FACTORY_PROPERTY, UnrestrictedFactory.class.getName());
        try {
            assertThat(textOf(DocumentBuilderFactoryUtil.newInstance(true), externalEntity), is("secret"));
        } finally {
            restore(previous);
        }
    }

    private String write(final String name, final String content) throws IOException {
        final File file = folder.newFile(name);
        Files.writeString(file.toPath(), content);
        return file.toURI().toString();
    }

    private static String textOf(final DocumentBuilderFactory factory, final String xml) throws ParserConfigurationException {
        final DocumentBuilder builder = factory.newDocumentBuilder();
        return DocumentBuilderUtil.parse(builder, new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)))
                .getDocumentElement()
                .getTextContent();
    }

    private static void restore(final String previous) {
        if (previous == null) {
            System.clearProperty(FACTORY_PROPERTY);
        } else {
            System.setProperty(FACTORY_PROPERTY, previous);
        }
    }

    /**
     * Stands in for a parser such as Apache Xerces: it does not know the JAXP access properties, and secure processing
     * does not restrict external access.
     */
    public static class UnrestrictedFactory extends DocumentBuilderFactory {

        private final DocumentBuilderFactory delegate = DocumentBuilderFactory.newDefaultInstance();

        @Override
        public DocumentBuilder newDocumentBuilder() throws ParserConfigurationException {
            return delegate.newDocumentBuilder();
        }

        @Override
        public void setAttribute(final String name, final Object value) {
            throw new IllegalArgumentException(name);
        }

        @Override
        public Object getAttribute(final String name) {
            throw new IllegalArgumentException(name);
        }

        @Override
        public void setFeature(final String name, final boolean value) throws ParserConfigurationException {
            if (!XMLConstants.FEATURE_SECURE_PROCESSING.equals(name)) {
                delegate.setFeature(name, value);
            }
        }

        @Override
        public boolean getFeature(final String name) throws ParserConfigurationException {
            return delegate.getFeature(name);
        }
    }
}
