// src/main/java/com/example/restaurantservice/adapter/filestorage/LocalFileStorageService.java
package com.example.restaurantservice.adapter.filestorage;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

@Service
@RequiredArgsConstructor
public class LocalFileStorageService implements FileStorageService {

    @Value("${app.files.base-dir:uploads}")
    private String baseDir;

    private static final long MAX_FILE_BYTES = 5L * 1024 * 1024; // 5 MB

    @Override
    public String store(MultipartFile file, String subfolder) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Empty file");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new IllegalArgumentException("File too large");
        }
        String original = file.getOriginalFilename();
        // Use charset name to be compatible with Java 8+ and Java 17
        String filename = System.currentTimeMillis() + "_" +
                URLEncoder.encode(original == null ? "file" : original, StandardCharsets.UTF_8.name());
        Path folder = Paths.get(baseDir, subfolder);
        Files.createDirectories(folder);
        Path dest = folder.resolve(filename);
        try (InputStream is = file.getInputStream()) {
            Files.copy(is, dest, StandardCopyOption.REPLACE_EXISTING);
        }
        // Return relative URL that static resource handler can serve
        return "/files/" + subfolder + "/" + filename;
    }

}
