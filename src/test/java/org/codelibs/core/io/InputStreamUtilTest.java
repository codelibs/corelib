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
package org.codelibs.core.io;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;

import junit.framework.TestCase;

/**
 * @author higa
 *
 */
public class InputStreamUtilTest extends TestCase {

    /**
     * @throws Exception
     */
    public void testGetBytes() throws Exception {
        final byte[] bytes = { 0, 1, 2, -1 };
        try (InputStream is = new ByteArrayInputStream(bytes)) {
            assertEquals("[0, 1, 2, -1]", java.util.Arrays.toString(InputStreamUtil.getBytes(is)));
        }
        assertEquals(0, InputStreamUtil.getBytes(new ByteArrayInputStream(new byte[0])).length);
    }

    /**
     * @throws Exception
     */
    public void testGetBytes_PartlyReadFileInputStream() throws Exception {
        final File file = File.createTempFile("inputstreamutil", ".dat");
        try {
            Files.writeString(file.toPath(), "HEADERbody");
            try (FileInputStream is = new FileInputStream(file)) {
                is.readNBytes(6);
                assertEquals("body", new String(InputStreamUtil.getBytes(is), "UTF-8"));
                assertEquals(-1, is.read());
            }
        } finally {
            file.delete();
        }
    }
}
