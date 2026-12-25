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

import org.slf4j.LoggerFactory;
import org.slf4j.helpers.NOPLoggerFactory;

/**
 * Factory for creating adapters that use SLF4J loggers.
 */
class Slf4jLoggerAdapterFactory implements LoggerAdapterFactory {

    /**
     * Returns whether SLF4J has a provider. Without one it drops every message.
     *
     * @return {@literal true} if SLF4J has a provider
     */
    static boolean hasProvider() {
        return !(LoggerFactory.getILoggerFactory() instanceof NOPLoggerFactory);
    }

    @Override
    public LoggerAdapter getLoggerAdapter(final Class<?> clazz) {
        return new Slf4jLoggerAdapter(clazz);
    }

    @Override
    public void releaseAll() {
        // SLF4J has nothing to release.
    }

}
