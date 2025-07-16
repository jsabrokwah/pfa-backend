package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.service.transaction.ImageUpload;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

public class LocalImageUpload implements ImageUpload {
    @Override
    public String saveImage(MultipartFile file, String uploadDir) throws IOException {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(fileName);

        Files.copy(file.getInputStream(), filePath);


        return "/" + Paths.get(uploadDir).getFileName().toString() + "/" + fileName;
    }
}
