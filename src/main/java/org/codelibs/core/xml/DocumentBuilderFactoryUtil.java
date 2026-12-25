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

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.codelibs.core.exception.ParserConfigurationRuntimeException;
import org.codelibs.core.log.Logger;

/**
 * Utility class for {@link DocumentBuilderFactory}.
 *
 * @author higa
 */
public abstract class DocumentBuilderFactoryUtil {

    private static final Logger logger = Logger.getLogger(DocumentBuilderFactoryUtil.class);

    /**
     * Do not instantiate.
     */
    protected DocumentBuilderFactoryUtil() {
    }

    /**
     * Returns a new instance of {@link DocumentBuilderFactory} that does not allow external access.
     *
     * @return A new instance of {@link DocumentBuilderFactory}.
     * @see #newInstance(boolean)
     */
    public static DocumentBuilderFactory newInstance() {
        return newInstance(false);
    }

    /**
     * Returns a new instance of {@link DocumentBuilderFactory}.
     * <p>
     * Secure processing is always enabled. If external access is not allowed and the parser does not support the
     * JAXP properties that restrict it (e.g. Apache Xerces), external entities and the external DTD are not loaded.
     * That does not cover validation: such a parser still loads the DTD or schema of a document if the caller turns
     * validation on.
     * </p>
     *
     * @param external
     *            If {@code true}, external access is allowed. Use it only for trusted documents.
     * @return A new instance of {@link DocumentBuilderFactory}.
     * @throws ParserConfigurationRuntimeException
     *             If the parser cannot be configured
     */
    public static DocumentBuilderFactory newInstance(final boolean external) {
        final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        try {
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            if (external) {
                // secure processing turns external access off on the JDK parser
                try {
                    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "all");
                    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "all");
                } catch (final IllegalArgumentException e) {
                    if (logger.isDebugEnabled()) {
                        logger.debug("Failed to set a property.", e);
                    }
                }
            } else {
                try {
                    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
                    factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
                } catch (final IllegalArgumentException e) {
                    if (logger.isDebugEnabled()) {
                        logger.debug("Failed to set a property.", e);
                    }
                    factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                    factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                    factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
                }
            }
        } catch (final ParserConfigurationException e) {
            throw new ParserConfigurationRuntimeException(e);
        }
        return factory;
    }

    /**
     * Creates a new {@link DocumentBuilder}.
     *
     * @return A new {@link DocumentBuilder}.
     */
    public static DocumentBuilder newDocumentBuilder() {
        try {
            return newInstance().newDocumentBuilder();
        } catch (final ParserConfigurationException e) {
            throw new ParserConfigurationRuntimeException(e);
        }
    }
}
