package com.personal_finance.personal_finance.service.transaction.impl;

import com.personal_finance.personal_finance.service.transaction.ImageUpload;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;


@RequiredArgsConstructor
@Slf4j
public class S3ImageUploadService implements ImageUpload {

    private final S3Client s3Client;

    @Value("${cloud.aws.s3.bucket-name}")
    private String bucketName;

    @Value("${cloud.aws.region.static}")
    private String region;

    @Override
    public String saveImage(MultipartFile image, String uploadDir) throws IOException {
        if (image.isEmpty()) {
            throw new IllegalArgumentException("Cannot upload empty file.");
        }

        String originalFilename = image.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;

        String s3Key = uploadDir + uniqueFileName;

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .contentType(image.getContentType())
                    .build();


            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(image.getInputStream(), image.getSize()));

            String fileUrl = String.format("https://%s.s3.%s.amazonaws.com/%s",
                    bucketName, region, URLEncoder.encode(s3Key, StandardCharsets.UTF_8.toString()).replace("+", "%20"));

            log.info("Successfully uploaded image to S3: {}", fileUrl);
            return fileUrl;

        } catch (S3Exception e) {
            log.error("S3 upload failed: {}", e.getMessage());
            throw new IOException("Failed to upload image to S3: " + e.getMessage(), e);
        } catch (IOException e) {
            log.error("Failed to read image input stream: {}", e.getMessage());
            throw new IOException("Failed to read image data for S3 upload: " + e.getMessage(), e);
        }
    }
}
