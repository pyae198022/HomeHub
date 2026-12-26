package com.ojt.config;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UploadConfig implements WebMvcConfigurer {

    private static final long MB = 1024L * 1024L;

    // /uploads/... URL ကို project ထဲက uploads folder နဲ့ ချိတ်
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }

    // ပုံတစ်ပုံ 5MB၊ form တစ်ခုလုံး 55MB အထိ လက်ခံ (မူလက 1MB ပဲ ရတယ်)
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        return new MultipartConfigElement("", 5 * MB, 55 * MB, 0);
    }
}
