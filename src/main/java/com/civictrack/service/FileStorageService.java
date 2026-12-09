package com.civictrack.service;

import com.civictrack.exception.InvalidWorkflowException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorageService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path root;

    public FileStorageService(@Value("${civictrack.upload-dir:./uploads}") String uploadDirectory) {
        this.root = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        if (file.getSize() > MAX_BYTES) throw new InvalidWorkflowException("Images must be 5 MB or smaller.");
        try {
            String format;
            try (var input = file.getInputStream(); var imageInput = ImageIO.createImageInputStream(input)) {
                if (imageInput == null || !ImageIO.getImageReaders(imageInput).hasNext())
                    throw new InvalidWorkflowException("Upload a valid PNG or JPEG image.");
                var reader = ImageIO.getImageReaders(imageInput).next();
                try {
                    reader.setInput(imageInput, true, true);
                    format = reader.getFormatName().toLowerCase(Locale.ROOT);
                    if (format.equals("jpeg")) format = "jpg";
                    if (!format.equals("png") && !format.equals("jpg"))
                        throw new InvalidWorkflowException("Only PNG and JPEG images are supported.");
                    int width = reader.getWidth(0);
                    int height = reader.getHeight(0);
                    if (width < 1 || height < 1 || (long) width * height > 16_000_000L)
                        throw new InvalidWorkflowException("The image dimensions are too large.");
                    String claimedType = file.getContentType();
                    if (claimedType != null && !claimedType.equalsIgnoreCase(format.equals("png") ? "image/png" : "image/jpeg"))
                        throw new InvalidWorkflowException("The file type does not match the image contents.");
                    reader.read(0);
                } finally {
                    reader.dispose();
                }
            }
            Files.createDirectories(root);
            String name = UUID.randomUUID() + "." + format;
            Path destination = root.resolve(name).normalize();
            if (!destination.getParent().equals(root)) throw new InvalidWorkflowException("Invalid upload path.");
            file.transferTo(destination);
            return name;
        } catch (IOException exception) {
            throw new InvalidWorkflowException("The image could not be saved. Please try again.");
        }
    }

    public Path resolve(String storedName) {
        if (storedName == null || !storedName.matches("[a-fA-F0-9-]{36}\\.(png|jpg)"))
            throw new InvalidWorkflowException("Invalid file reference.");
        Path path = root.resolve(storedName).normalize();
        if (!path.getParent().equals(root)) throw new InvalidWorkflowException("Invalid file reference.");
        return path;
    }
}
