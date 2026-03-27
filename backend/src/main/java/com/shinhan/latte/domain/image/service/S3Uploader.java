package com.shinhan.latte.domain.image.service;

import com.shinhan.latte.domain.letter.entity.Letter;
import com.shinhan.latte.domain.letter.repository.LetterRepository;
import com.shinhan.latte.global.excpetion.CustomException;
import com.shinhan.latte.global.excpetion.ErrorCode;
import java.io.IOException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.net.URLConnection;
import java.time.Instant;
import java.util.Base64;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@Slf4j
@RequiredArgsConstructor
public class S3Uploader {

    private final S3Client s3;
    private final LetterRepository letterRepository;

    //public S3Uploader(S3Client s3) {
    //    this.s3 = s3;
    //}

    @Value("${cloud.aws.region.static}")
    private String region;

    @Value("${cloud.aws.s3.bucket}")
    private String bucket;

    @Value("${cloud.aws.cloudfront.domain}")
    private String cloudFrontDomain;

    public String uploadBase64Png(String base64, String keyPrefix) {

        byte[] bytes = Base64.getDecoder().decode(base64);
        String key = "%s/%d.png".formatted(keyPrefix != null ? keyPrefix : "generated", Instant.now().toEpochMilli());

        String contentType = URLConnection.guessContentTypeFromName(key); // image/png

        s3.putObject(
            PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType != null ? contentType : "image/png")
                .build(),
            RequestBody.fromBytes(bytes)
        );

        String keyWithoutPrefix = key.replaceFirst("^[^/]+/", "");

        // CloudFront URL 반환
        return "https://" + cloudFrontDomain + "/" + keyWithoutPrefix;
    }

    // 파일 업로드
    public String uploadImage(MultipartFile file) throws IOException {
        String key = "dalle3/" + UUID.randomUUID() + "-" + file.getOriginalFilename();

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
            .bucket(bucket)
            .key(key)
            .contentType(file.getContentType())
            .build();

        s3.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));
        String keyWithoutPrefix = key.replaceFirst("^[^/]+/", "");
        return "https://" + cloudFrontDomain + "/" + keyWithoutPrefix;
    }

    @Transactional
    public void deleteImage(String url) {

        if (url == null || !url.startsWith("https://" + bucket)) {
            return;
        }

        try {
            // URL 파싱
            java.net.URL parsedUrl = new java.net.URL(url);

            // 버킷 이름 확인
            if (!parsedUrl.getHost().contains(bucket)) {
                return;
            }

            // 키 추출 (".com/" 이후 경로 부분)
            String fileName = parsedUrl.getPath().startsWith("/")
                ? parsedUrl.getPath().substring(1)
                : parsedUrl.getPath();

            // 삭제 요청
        DeleteObjectRequest request = DeleteObjectRequest.builder()
            .bucket(bucket)
            .key("dalle3/" + fileName)
            .build();

        s3.deleteObject(request);

    } catch (Exception e) {
        // URL 파싱 실패나 삭제 실패 시 로그
        log.error("Failed to delete S3 object: {}", url, e);
    }
    }
}
