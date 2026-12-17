/*
 * Copyright 2026 The Netty Project
 *
 * The Netty Project licenses this file to you under the Apache License,
 * version 2.0 (the "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at:
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */
package org.jboss.netty.handler.codec.http.multipart;

import org.junit.Test;

import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;

import static org.junit.Assert.*;
import static org.junit.Assume.*;

public class DiskAttributeTempFileTest {

    @Test
    public void testTempFileIsReadableOnlyByOwner() throws Exception {
        assumeTrue(FileSystems.getDefault().supportedFileAttributeViews().contains("posix"));
        assertTempFileIsReadableOnlyByOwner();
    }

    @Test
    public void testTempFileInBaseDirectoryIsReadableOnlyByOwner() throws Exception {
        assumeTrue(FileSystems.getDefault().supportedFileAttributeViews().contains("posix"));
        File dir = Files.createTempDirectory("netty-disk-http-data").toFile();
        String oldBaseDirectory = DiskAttribute.baseDirectory;
        DiskAttribute.baseDirectory = dir.getPath();
        try {
            assertTempFileIsReadableOnlyByOwner();
        } finally {
            DiskAttribute.baseDirectory = oldBaseDirectory;
            assertTrue(dir.delete());
        }
    }

    private static void assertTempFileIsReadableOnlyByOwner() throws Exception {
        DiskAttribute attribute = new DiskAttribute("name", "value");
        try {
            Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(attribute.getFile().toPath());
            assertFalse(permissions.toString(), permissions.contains(PosixFilePermission.GROUP_READ));
            assertFalse(permissions.toString(), permissions.contains(PosixFilePermission.OTHERS_READ));
        } finally {
            attribute.delete();
        }
    }
}
