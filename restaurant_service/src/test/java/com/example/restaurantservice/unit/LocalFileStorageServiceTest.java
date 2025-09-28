package com.example.restaurantservice.unit;

import com.example.restaurantservice.adapter.filestorage.LocalFileStorageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileStorageServiceTest {

    @Test
    @DisplayName("store: null or empty file -> IllegalArgumentException")
    void store_empty() {
        LocalFileStorageService svc = new LocalFileStorageService();
        ReflectionTestUtils.setField(svc, "baseDir", System.getProperty("java.io.tmpdir"));
        MockMultipartFile empty = new MockMultipartFile("file", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> svc.store(empty, "dishes"));
    }

    @Test
    @DisplayName("store: successful store returns relative path and file exists")
    void store_success() throws IOException {
        LocalFileStorageService svc = new LocalFileStorageService();
        Path tempDir = Files.createTempDirectory("filestorage-test");
        try {
            ReflectionTestUtils.setField(svc, "baseDir", tempDir.toString());
            byte[] content = "hello".getBytes();
            MockMultipartFile file = new MockMultipartFile("file", "name.txt", "text/plain", content);
            String res = svc.store(file, "dishes");
            assertNotNull(res);
            assertTrue(res.contains("/files/dishes/"));
            // check actual file exists
            String filename = res.substring(res.lastIndexOf('/') + 1);
            File f = tempDir.resolve("dishes").resolve(filename).toFile();
            assertTrue(f.exists());
            assertTrue(f.length() > 0);
        } finally {
            // cleanup
            Files.walk(tempDir).map(Path::toFile).sorted((a,b)->-a.compareTo(b)).forEach(File::delete);
        }
    }
}
