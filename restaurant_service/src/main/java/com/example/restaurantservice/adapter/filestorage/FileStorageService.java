package com.example.restaurantservice.adapter.filestorage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileStorageService {
    /**
     * Stores file under given subfolder and returns public URL (relative).
     */
    String store(MultipartFile file, String subfolder) throws IOException;
}
