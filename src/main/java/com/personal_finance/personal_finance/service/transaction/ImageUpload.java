package com.personal_finance.personal_finance.service.transaction;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ImageUpload {
    String saveImage(MultipartFile image, String uploadDir) throws IOException;
}
