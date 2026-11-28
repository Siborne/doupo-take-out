package com.doupo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 为 H5 端提供跨域访问能力。
 *
 * <p>允许的来源通过 DOUPO_CORS_ALLOWED_ORIGINS 配置，多个来源用逗号分隔；
 * 开发环境默认放开本地来源，生产环境请显式限制为站点域名。</p>
 */
@Configuration
public class CorsConfiguration implements WebMvcConfigurer {

    private final String[] allowedOriginPatterns;

    public CorsConfiguration(
            @Value("${doupo.cors.allowed-origin-patterns:http://localhost:[*],http://127.0.0.1:[*]}")
            String allowedOriginPatterns) {
        this.allowedOriginPatterns = allowedOriginPatterns.split("\\s*,\\s*");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns(allowedOriginPatterns)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Content-Disposition")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
