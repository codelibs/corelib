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

import java.util.Locale;

import org.apache.commons.logging.LogFactory;

/**
 * Factory for creating adapters that use (Jakarta) Commons Logging loggers.
 *
 * @author koichik
 */
class JclLoggerAdapterFactory implements LoggerAdapterFactory {

    /**
     * Returns whether Commons Logging writes through SLF4J, by its own factory or by the one of jcl-over-slf4j.
     *
     * @return {@literal true} if Commons Logging writes through SLF4J
     */
    static boolean usesSlf4j() {
        return LogFactory.getFactory().getClass().getName().toLowerCase(Locale.ROOT).endsWith(".slf4jlogfactory");
    }

    @Override
    public LoggerAdapter getLoggerAdapter(final Class<?> clazz) {
        return new JclLoggerAdapter(clazz);
    }

    @Override
    public void releaseAll() {
        LogFactory.releaseAll();
    }

}
