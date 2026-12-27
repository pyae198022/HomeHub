package com.ojt.services;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {

    // Saves the photo and returns its URL
    String save(MultipartFile photo);
}
