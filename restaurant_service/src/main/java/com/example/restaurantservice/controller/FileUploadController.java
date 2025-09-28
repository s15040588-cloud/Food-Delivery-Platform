package com.example.restaurantservice.controller;

import com.example.restaurantservice.adapter.filestorage.FileStorageService;
import com.example.restaurantservice.adapter.filestorage.LocalFileStorageService;
import com.example.restaurantservice.service.RestaurantService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/upload")
@PreAuthorize("hasRole('ADMIN')")
public class FileUploadController {

    private final FileStorageService fileStorageService;

    public FileUploadController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping
    public String uploadFile(@RequestParam("file") @NotNull MultipartFile file) throws IOException {
        return fileStorageService.store(file, "general");
    }
}
