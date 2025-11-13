package com.ecommerce.backend.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@Slf4j
public class FileService {

    private static final Logger logger = LoggerFactory.getLogger(FileService.class);

    @Value("${file.upload-dir}")
    private String uploadDirConfig;

    private String uploadDir;

    @PostConstruct
    public void init() {
        this.uploadDir = Paths.get(uploadDirConfig).toAbsolutePath().toString();
        try {
            Path uploadPath = Paths.get(this.uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                logger.info("Created uploads directory at: {}", this.uploadDir);
            } else {
                logger.info("Uploads directory already exists at: {}", this.uploadDir);
            }
        } catch (IOException e) {
            logger.error("Could not initialize upload directory: {}", this.uploadDir, e);
        }
    }

    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File to save cannot be null or empty.");
        }

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID().toString() + fileExtension;

        Path destinationPath = Paths.get(uploadDir).resolve(filename).normalize();
        logger.info("Saving file to: {}", destinationPath.toAbsolutePath());

        Files.copy(file.getInputStream(), destinationPath);

        return filename;
    }

    public void delete(String filename) throws IOException {
        if (filename == null || filename.isBlank()) {
            logger.warn("Attempted to delete file with null or empty filename.");
            return;
        }

        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize().toAbsolutePath();

            if (!filePath.startsWith(Paths.get(uploadDir).toAbsolutePath())) {
                logger.error("Attempted to delete file outside designated directory: {}", filename);
                throw new IOException("Cannot delete file outside designated directory.");
            }

            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                logger.info("Successfully deleted file: {}", filePath);
            } else {
                logger.warn("File to delete not found: {}", filePath);
            }
        } catch (IOException e) {
            logger.error("Failed to delete file: {}", filename, e);
            throw e;
        }
    }
}
