package com.ojt.servicesimpl;

import com.ojt.services.ImageStorageService;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageStorageServiceImpl implements ImageStorageService {

    private static final Path FOLDER = Path.of("uploads", "properties-image");

    @Override
    public String save(MultipartFile photo) {
        // Use a new random name so two photos never have the same name
        String extension = "image/png".equals(photo.getContentType()) ? ".png" : ".jpg";
        String fileName = UUID.randomUUID() + extension;

        try (InputStream input = photo.getInputStream()) {
            Files.createDirectories(FOLDER);
            Files.copy(input, FOLDER.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the photo", e);
        }

        return "/uploads/properties-image/" + fileName;
    }
}
