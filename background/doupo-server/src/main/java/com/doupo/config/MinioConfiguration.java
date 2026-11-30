package com.doupo.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 对象存储客户端配置
 */
@Configuration
public class MinioConfiguration {

    @Bean
    public MinioClient minioClient(
            @Value("${doupo.minio.endpoint}") String endpoint,
            @Value("${doupo.minio.access-key}") String accessKey,
            @Value("${doupo.minio.secret-key}") String secretKey) {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
