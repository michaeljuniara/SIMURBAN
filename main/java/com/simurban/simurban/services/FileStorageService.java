package com.simurban.simurban.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/jpg", "image/png", "image/webp"
    );

    private final Path rootUploadLocation;

    public FileStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.rootUploadLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootUploadLocation);
        } catch (IOException e) {
            throw new RuntimeException("Gagal membuat direktori penyimpanan file upload", e);
        }
    }

    public List<String> simpanBanyakFoto(List<MultipartFile> files, String subFolder) {
        List<String> savedPaths = new ArrayList<>();
        if (files == null || files.isEmpty()) {
            return savedPaths;
        }

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                savedPaths.add(simpanSatuFoto(file, subFolder));
            }
        }
        return savedPaths;
    }

    public String simpanSatuFoto(MultipartFile file, String subFolder) {
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Format file tidak didukung. Gunakan JPG, PNG, atau WEBP.");
        }

        try {
            Path targetFolder = this.rootUploadLocation.resolve(subFolder).normalize();
            Files.createDirectories(targetFolder);

            String originalName = file.getOriginalFilename();
            String extension = (originalName != null && originalName.contains("."))
                    ? originalName.substring(originalName.lastIndexOf("."))
                    : ".jpg";

            String uniqueFileName = UUID.randomUUID() + extension;
            Path targetFile = targetFolder.resolve(uniqueFileName);

            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + subFolder + "/" + uniqueFileName;
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyimpan file foto ke server", e);
        }
    }

    public void hapusFileFisik(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            return;
        }
        try {
            String cleaned = relativePath.replaceFirst("^/uploads/", "");
            Path filePath = this.rootUploadLocation.resolve(cleaned).normalize();
            if (filePath.startsWith(this.rootUploadLocation)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
        }
    }
}