package za.co.alps.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    private final Path rootLocation = Paths.get("uploads/applications");

    public FileStorageService() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    public String storeFile(Long applicationId, String filename, MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("Failed to store empty file.");
            }
            if (file.getSize() > MAX_FILE_SIZE) {
                throw new IllegalArgumentException("File size exceeds 5MB limit.");
            }
            if (filename.endsWith(".pdf") && (file.getContentType() == null || !file.getContentType().equalsIgnoreCase("application/pdf"))) {
                throw new IllegalArgumentException("Only PDF files are allowed for documents.");
            }
            if (filename.endsWith(".png") && (file.getContentType() == null || !file.getContentType().equalsIgnoreCase("image/png"))) {
                throw new IllegalArgumentException("Only PNG files are allowed for signatures.");
            }

            Path applicationFolder = rootLocation.resolve(String.valueOf(applicationId));
            Files.createDirectories(applicationFolder);
            
            Path destinationFile = applicationFolder.resolve(Paths.get(filename)).normalize().toAbsolutePath();
            
            if (!destinationFile.getParent().equals(applicationFolder.toAbsolutePath())) {
                throw new IllegalArgumentException("Cannot store file outside current directory.");
            }
            
            Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
            return destinationFile.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file.", e);
        }
    }

    public org.springframework.core.io.Resource loadFileAsResource(Long applicationId, String filename) {
        try {
            Path file = rootLocation.resolve(String.valueOf(applicationId)).resolve(filename).normalize();
            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read file: " + filename);
            }
        } catch (java.net.MalformedURLException e) {
            throw new RuntimeException("Could not read file: " + filename, e);
        }
    }
}
