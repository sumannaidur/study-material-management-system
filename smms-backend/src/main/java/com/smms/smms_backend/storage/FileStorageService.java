package com.smms.smms_backend.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path root;

    @PostConstruct
    public void init() throws IOException {
        root = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public StoredFile store(MultipartFile file) throws IOException {
        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        String random = UUID.randomUUID().toString();
        String savedName = random + "_" + originalName;

        Path target = root.resolve(savedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        StoredFile sf = new StoredFile();
        sf.setSavedName(savedName);
        sf.setOriginalName(originalName);
        sf.setAbsolutePath(target.toString());
        sf.setRelativePath(root.relativize(target).toString());
        sf.setContentType(file.getContentType());
        sf.setSize(file.getSize());
        return sf;
    }

    public Resource loadAsResource(String savedName) {
        Path file = root.resolve(savedName).normalize();
        return new FileSystemResource(file.toFile());
    }

    public boolean delete(String savedName) {
        try {
            Path file = root.resolve(savedName).normalize();
            return Files.deleteIfExists(file);
        } catch (IOException e) {
            return false;
        }
    }

    public static class StoredFile {
        private String savedName;
        private String originalName;
        private String absolutePath;
        private String relativePath;
        private String contentType;
        private long size;

        public String getSavedName() { return savedName; }
        public void setSavedName(String savedName) { this.savedName = savedName; }

        public String getOriginalName() { return originalName; }
        public void setOriginalName(String originalName) { this.originalName = originalName; }

        public String getAbsolutePath() { return absolutePath; }
        public void setAbsolutePath(String absolutePath) { this.absolutePath = absolutePath; }

        public String getRelativePath() { return relativePath; }
        public void setRelativePath(String relativePath) { this.relativePath = relativePath; }

        public String getContentType() { return contentType; }
        public void setContentType(String contentType) { this.contentType = contentType; }

        public long getSize() { return size; }
        public void setSize(long size) { this.size = size; }
    }
}
