package com.doupo.controller.user;

import com.doupo.entity.Image;
import com.doupo.result.Result;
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
 * 用户端图片读取接口。
 *
 * <p>数据库中的图片路径为 /api/common/image/{id}，H5 和小程序无需通过 /api 前缀访问。</p>
 */
@RestController("userCommonImageController")
@RequestMapping("/user/common")
@Api(tags = "C端-通用接口")
@RequiredArgsConstructor
public class CommonImageController {

    private final ImageService imageService;

    @GetMapping("/image/{id}")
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
