package com.ojt.services;

import org.springframework.web.multipart.MultipartFile;

public interface ImageStorageService {

    // တကယ့် JPG / PNG ပုံ ဟုတ်မဟုတ် စစ်
    boolean isJpgOrPng(MultipartFile file);

    // ပုံကို သိမ်းပြီး browser မှာ ဖွင့်လို့ရတဲ့ URL ကို ပြန်ပေး
    String save(MultipartFile file);
}
