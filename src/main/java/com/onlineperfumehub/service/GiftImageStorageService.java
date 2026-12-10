package com.onlineperfumehub.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class GiftImageStorageService {

    private static final long MAX_FILE_SIZE =
            5L * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("jpg", "jpeg", "png", "webp");

    private final Path uploadDirectory;

    public GiftImageStorageService() {

        this.uploadDirectory = Paths.get(
                System.getProperty("user.dir"),
                "uploads",
                "gifts"
        ).toAbsolutePath().normalize();

    }

    public String store(MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please select a gift image."
            );

        }

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new IllegalArgumentException(
                    "Image size must not exceed 5 MB."
            );

        }

        String originalFilename =
                file.getOriginalFilename();

        if (originalFilename == null
                || originalFilename.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid image filename."
            );

        }

        String safeFilename = Paths.get(originalFilename)
                .getFileName()
                .toString();

        int lastDot = safeFilename.lastIndexOf('.');

        if (lastDot < 0
                || lastDot == safeFilename.length() - 1) {

            throw new IllegalArgumentException(
                    "Please upload a JPG, JPEG, PNG or WEBP image."
            );

        }

        String extension = safeFilename
                .substring(lastDot + 1)
                .toLowerCase(Locale.ROOT);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {

            throw new IllegalArgumentException(
                    "Only JPG, JPEG, PNG and WEBP images are allowed."
            );

        }

        Files.createDirectories(uploadDirectory);

        String filename =
                UUID.randomUUID() + "." + extension;

        Path destination = uploadDirectory
                .resolve(filename)
                .normalize();

        if (!destination.startsWith(uploadDirectory)) {

            throw new IllegalArgumentException(
                    "Invalid image destination."
            );

        }

        try (InputStream input = file.getInputStream()) {

            Files.copy(
                    input,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

        }

        return "/uploads/gifts/" + filename;

    }

    public void delete(String imagePath) {

        if (imagePath == null || imagePath.isBlank()) {
            return;
        }

        String prefix = "/uploads/gifts/";

        if (!imagePath.startsWith(prefix)) {
            return;
        }

        String filename =
                imagePath.substring(prefix.length());

        if (filename.contains("/")
                || filename.contains("\\")
                || filename.equals(".")
                || filename.equals("..")) {

            return;

        }

        Path target = uploadDirectory
                .resolve(filename)
                .normalize();

        if (!target.startsWith(uploadDirectory)) {
            return;
        }

        try {

            Files.deleteIfExists(target);

        } catch (IOException exception) {

            System.err.println(
                    "Could not delete gift image: "
                    + exception.getMessage()
            );

        }

    }
}