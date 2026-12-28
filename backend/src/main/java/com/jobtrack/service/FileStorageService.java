package com.jobtrack.service;

import com.jobtrack.config.AppProperties;
import com.jobtrack.exception.FileStorageException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final long MAX_PDF_BYTES = 5L * 1024 * 1024;
    private static final byte[] PDF_MAGIC = new byte[]{0x25, 0x50, 0x44, 0x46, 0x2D}; // %PDF-

    private final AppProperties appProperties;
    private Path storageRoot;

    @PostConstruct
    void init() {
        this.storageRoot = Paths.get(appProperties.getStorage().getUploadDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.storageRoot);
        } catch (IOException ex) {
            throw new FileStorageException("Could not initialize resume upload directory.", ex);
        }
    }

    public StoredFile storePdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Please select a PDF resume file to upload.");
        }
        if (file.getSize() > MAX_PDF_BYTES) {
            throw new FileStorageException("Resume file size must not exceed 5 MB.");
        }

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "resume.pdf");
        if (originalName.contains("..") || !originalName.toLowerCase().endsWith(".pdf")) {
            throw new FileStorageException("Only valid PDF files (.pdf) are allowed.");
        }

        String contentType = file.getContentType();
        if (contentType != null && !contentType.equalsIgnoreCase("application/pdf")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new FileStorageException("Invalid file content type. Please upload a PDF file.");
        }

        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[PDF_MAGIC.length];
            int read = is.read(header);
            if (read < PDF_MAGIC.length || !Arrays.equals(header, PDF_MAGIC)) {
                throw new FileStorageException("Uploaded file is not a valid PDF document.");
            }
        } catch (IOException ex) {
            throw new FileStorageException("Unable to inspect uploaded PDF file.", ex);
        }

        String storedFilename = UUID.randomUUID() + ".pdf";
        Path target = this.storageRoot.resolve(storedFilename).normalize();
        if (!target.startsWith(this.storageRoot)) {
            throw new FileStorageException("Invalid file storage path.");
        }

        try (InputStream is = file.getInputStream()) {
            Files.copy(is, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new FileStorageException("Failed to save resume file.", ex);
        }

        return new StoredFile(originalName, storedFilename, "application/pdf", file.getSize(), target.toString());
    }

    public Resource loadAsResource(String storedFilename) {
        try {
            Path filePath = this.storageRoot.resolve(storedFilename).normalize();
            if (!filePath.startsWith(this.storageRoot)) {
                throw new FileStorageException("Invalid file path.");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new FileStorageException("Resume file could not be found on server.");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Unable to load resume file.", ex);
        }
    }

    public void deleteQuietly(String storedFilename) {
        if (storedFilename == null || storedFilename.isBlank()) return;
        try {
            Path filePath = this.storageRoot.resolve(storedFilename).normalize();
            if (filePath.startsWith(this.storageRoot)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException ignored) {
        }
    }

    public record StoredFile(
            String originalFilename,
            String storedFilename,
            String contentType,
            long fileSize,
            String storagePath
    ) {}
}
