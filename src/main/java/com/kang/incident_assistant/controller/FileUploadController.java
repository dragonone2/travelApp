package com.kang.incident_assistant.controller;

import com.kang.incident_assistant.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
public class FileUploadController {

    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    @Value("${app.upload.dir}")
    private String uploadDir;

    @PostMapping("/api/upload")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, String> upload(@RequestParam(value = "photo", required = false) MultipartFile photo) throws IOException {
        if (photo == null || photo.isEmpty()) {
            throw new BadRequestException("파일이 없습니다.");
        }

        String contentType = photo.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException("이미지 파일만 업로드할 수 있습니다.");
        }

        Path uploadPath = Path.of(uploadDir);
        Files.createDirectories(uploadPath);

        String originalFilename = photo.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
        }
        String filename = UUID.randomUUID() + extension;

        Path target = uploadPath.resolve(filename).normalize();
        try (InputStream in = photo.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        return Map.of("url", "/uploads/" + filename);
    }
}
