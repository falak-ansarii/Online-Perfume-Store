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
public class PerfumeImageStorageService {

    private static final long MAX_FILE_SIZE =
            5L * 1024L * 1024L;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".webp");

    private final Path uploadDirectory;


    public PerfumeImageStorageService() {

        this.uploadDirectory = Paths.get(
                System.getProperty("user.dir"),
                "uploads",
                "perfumes"
        ).toAbsolutePath().normalize();

    }


    // Save an uploaded perfume image.

    public String store(MultipartFile image) throws IOException {

        if (image == null || image.isEmpty()) {
            return null;
        }

        if (image.getSize() > MAX_FILE_SIZE) {

            throw new IllegalArgumentException(
                    "Image size must be 5 MB or less."
            );

        }

        String originalFilename = image.getOriginalFilename();

        if (originalFilename == null || originalFilename.isBlank()) {

            throw new IllegalArgumentException(
                    "Please select a valid image."
            );

        }

        String cleanFilename = Paths.get(originalFilename)
                .getFileName()
                .toString();

        int extensionIndex = cleanFilename.lastIndexOf('.');

        if (extensionIndex < 0) {

            throw new IllegalArgumentException(
                    "Please upload JPG, JPEG, PNG or WEBP image."
            );

        }

        String extension = cleanFilename
                .substring(extensionIndex)
                .toLowerCase(Locale.ROOT);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {

            throw new IllegalArgumentException(
                    "Only JPG, JPEG, PNG and WEBP images are allowed."
            );

        }

        String contentType = image.getContentType();

        if (contentType != null && !contentType.isBlank()) {

            boolean validContentType =
                    contentType.equalsIgnoreCase("image/jpeg")
                    || contentType.equalsIgnoreCase("image/png")
                    || contentType.equalsIgnoreCase("image/webp");

            if (!validContentType) {

                throw new IllegalArgumentException(
                        "The uploaded file must be a valid image."
                );

            }

        }

        Files.createDirectories(uploadDirectory);

        String uniqueFilename =
                UUID.randomUUID().toString() + extension;

        Path destination = uploadDirectory
                .resolve(uniqueFilename)
                .normalize();

        if (!destination.getParent().equals(uploadDirectory)) {

            throw new IllegalArgumentException(
                    "Invalid image destination."
            );

        }

        try (InputStream inputStream = image.getInputStream()) {

            Files.copy(
                    inputStream,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

        }

        return "/uploads/perfumes/" + uniqueFilename;

    }


    // Delete an image only if it belongs to our upload directory.

    public void delete(String imagePath) {

        if (imagePath == null || imagePath.isBlank()) {
            return;
        }

        String prefix = "/uploads/perfumes/";

        if (!imagePath.startsWith(prefix)) {
            return;
        }

        String filename = imagePath.substring(prefix.length());

        if (filename.isBlank()
                || filename.contains("/")
                || filename.contains("\\")
                || filename.equals(".")
                || filename.equals("..")) {

            return;

        }

        try {

            Path imageFile = uploadDirectory
                    .resolve(filename)
                    .normalize();

            if (imageFile.getParent().equals(uploadDirectory)) {

                Files.deleteIfExists(imageFile);

            }

        } catch (IOException exception) {

            System.err.println(
                    "Could not delete perfume image: "
                    + exception.getMessage()
            );

        }

    }

}