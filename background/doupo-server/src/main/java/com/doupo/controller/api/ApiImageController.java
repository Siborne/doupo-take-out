package com.doupo.controller.api;

import com.doupo.entity.Image;
import com.doupo.service.ImageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * 图片读取接口，兼容数据库中带 /api 前缀的图片地址。
 */
@RestController
@RequestMapping({"/api/common/image", "/common/image"})
@Api(tags = "图片读取接口")
@RequiredArgsConstructor
public class ApiImageController {

    private final ImageService imageService;

    @GetMapping("/{id}")
    @ApiOperation("读取图片")
    public ResponseEntity<byte[]> image(@PathVariable Long id) {
        Image image = imageService.getById(id);
        if (image == null || image.getData() == null) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(image.getContentType());
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
                .body(image.getData());
    }
}
