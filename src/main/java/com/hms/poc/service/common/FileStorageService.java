package com.hms.poc.service.common;

import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.Exceptions.StorageException;
import com.hms.poc.utilities.configs.StorageConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.stream.Stream;

/**
 * Service for  handling file storage
 */
@Service
public class FileStorageService {

    private final Path rootLocation;
    private final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    @Autowired
    public FileStorageService(StorageConfig config) {

        if(config.getLocalLocation().trim().length() == 0){
            throw new StorageException("File upload location can not be Empty.");
        }

        this.rootLocation = Paths.get(config.getLocalLocation());
    }

    public Path storeInLocal(Long patientId, MultipartFile file) {
        logger.info("Storing file locally at " + this.rootLocation.toString());
        try {
            if (file.isEmpty()) {
                throw new StorageException("Failed to store empty file.");
            }
            Path directory = this.rootLocation.resolve(patientId.toString());
            Files.createDirectories(directory);
            Path destinationFile = directory.resolve(
                                                    Paths.get(file.getOriginalFilename())
                                            ).normalize().toAbsolutePath();

            if (!destinationFile.getParent().getParent().equals(this.rootLocation.toAbsolutePath())) {
                // This is a security check
                throw new StorageException("Cannot store file outside current directory.");
            }
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return destinationFile;
        }
        catch (IOException e) {
            throw new StorageException("Failed to store file." + e);
        }
    }

    public Path storeTemplate(String templateId, String content) {

        logger.info(String.format("Storing template %s locally at %s/templates ", templateId, this.rootLocation.toString()));
        try {
            if (content == null) {
                throw new StorageException("template content in empty");
            }
            Path directory = this.rootLocation.resolve("templates");
            Files.createDirectories(directory);
            Path destinationFile = directory.resolve(
                    Paths.get(templateId)
            ).normalize().toAbsolutePath();

            if (!destinationFile.getParent().getParent().equals(this.rootLocation.toAbsolutePath())) {
                // This is a security check
                throw new StorageException("Cannot store file outside current directory.");
            }
            try (InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
                Files.copy(inputStream, destinationFile);
            } catch (FileAlreadyExistsException ex) {
                // TO DO: To throw exception or prevent upload from user.
                logger.info("File already exists in given path.. skipping storage");
            }

            return destinationFile;
        }
        catch (IOException e) {
            throw new StorageException("Failed to store file." + e);
        }
    }

    public byte[] readTemplate(String templateId) {
        Path directory = this.rootLocation.resolve("templates");
        Path fileToRead = directory.resolve(
                Paths.get(templateId)
        ).normalize().toAbsolutePath();

        try {
            return Files.readAllBytes(fileToRead);
        } catch (IOException e) {
            throw new InternalServerException(String.format("Couldn't read the local template file - %s", templateId));
        }
    }

    public Stream<Path> loadAll(Long patientId) throws IOException {
        Path directoryPath = this.rootLocation.resolve(patientId.toString());
        Files.createDirectories(directoryPath);
        try {
            return Files.walk(directoryPath, 1)
                    .filter(path -> !path.equals(directoryPath))
                    .map(directoryPath::relativize);
        }
        catch (IOException e) {
            throw new StorageException("Failed to read stored files" + e);
        }

    }

    public Resource loadAsResource(Long patientId, String filename) {
        try {
            Path file = this.rootLocation.resolve(patientId.toString()).resolve(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            }
            else {
                throw new StorageException("Could not read file: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new StorageException("Could not read file: " + filename + e);
        }
    }
}
