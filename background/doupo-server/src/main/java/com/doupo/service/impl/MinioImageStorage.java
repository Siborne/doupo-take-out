package com.doupo.service.impl;

import com.doupo.exception.BaseException;
import com.doupo.service.ImageStorage;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.util.UUID;

/**
 * 基于 MinIO 的图片存储实现
 */
@Component
@Slf4j
public class MinioImageStorage implements ImageStorage {

    private final MinioClient minioClient;
    private final String bucket;

    private volatile boolean bucketReady = false;

    public MinioImageStorage(MinioClient minioClient,
                             @Value("${doupo.minio.bucket}") String bucket) {
        this.minioClient = minioClient;
        this.bucket = bucket;
    }

    private synchronized void ensureBucket() {
        if (bucketReady) {
            return;
        }
        for (int attempt = 1; attempt <= 60; attempt++) {
            try {
                boolean exists = minioClient.bucketExists(
                        BucketExistsArgs.builder().bucket(bucket).build());
                if (!exists) {
                    minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                }
                bucketReady = true;
                log.info("MinIO 存储桶已就绪：{}", bucket);
                return;
            } catch (Exception e) {
                log.warn("等待 MinIO 就绪（{}/60）：{}", attempt, e.getMessage());
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        throw new BaseException("MinIO 未就绪，请检查对象存储服务");
    }

    @Override
    public String store(byte[] data, String fileName, String contentType) {
        ensureBucket();
        String objectKey = "images/" + UUID.randomUUID().toString().replace("-", "") + extension(fileName);
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .stream(new ByteArrayInputStream(data), data.length, -1)
                    .contentType(contentType == null ? "application/octet-stream" : contentType)
                    .build());
            return objectKey;
        } catch (Exception e) {
            log.error("图片写入 MinIO 失败", e);
            throw new BaseException("图片上传失败：" + e.getMessage());
        }
    }

    @Override
    public byte[] load(String objectKey) {
        try (GetObjectResponse response = minioClient.getObject(
                GetObjectArgs.builder().bucket(bucket).object(objectKey).build())) {
            return response.readAllBytes();
        } catch (Exception e) {
            log.error("从 MinIO 读取图片失败：{}", objectKey, e);
            throw new BaseException("图片读取失败：" + e.getMessage());
        }
    }

    private String extension(String fileName) {
        if (fileName == null) {
            return ".jpg";
        }
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            return ".jpg";
        }
        return fileName.substring(index).toLowerCase();
    }
}
