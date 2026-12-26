package com.ojt.servicesimpl;

import com.ojt.services.ImageStorageService;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageStorageServiceImpl implements ImageStorageService {

    // Project folder ထဲက uploads/properties-image
    private static final Path FOLDER = Path.of("uploads", "properties-image");

    @Override
    public boolean isJpgOrPng(MultipartFile file) {
        return findExtension(file) != null;
    }

    @Override
    public String save(MultipartFile file) {
        String extension = findExtension(file);
        if (extension == null) {
            throw new IllegalArgumentException("Only JPG or PNG is allowed");
        }

        // User ပေးတဲ့ file နာမည်ကို မသုံးဘဲ နာမည်အသစ် ပေး (နာမည်တူ မထပ်အောင်)
        String fileName = UUID.randomUUID() + extension;
        try (InputStream in = file.getInputStream()) {
            Files.createDirectories(FOLDER);
            Files.copy(in, FOLDER.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save image", e);
        }
        return "/uploads/properties-image/" + fileName;
    }

    // File နာမည်ကို မယုံဘဲ အထဲက data ကို ဖတ်ပြီး အမျိုးအစား စစ်
    private String findExtension(MultipartFile file) {
        try (InputStream in = file.getInputStream();
             ImageInputStream image = ImageIO.createImageInputStream(in)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(image);
            if (!readers.hasNext()) {
                return null;
            }
            String format = readers.next().getFormatName().toLowerCase();
            return switch (format) {
                case "jpeg", "jpg" -> ".jpg";
                case "png" -> ".png";
                default -> null;
            };
        } catch (IOException e) {
            return null;
        }
    }
}
