package com.doupo.service.impl;

import com.doupo.constant.MessageConstant;
import com.doupo.entity.Image;
import com.doupo.exception.BaseException;
import com.doupo.mapper.ImageMapper;
import com.doupo.service.ImageService;
import com.doupo.service.ImageStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * 图片存储业务层：元数据存 MySQL，图片本体存 MinIO
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    private final ImageMapper imageMapper;
    private final ImageStorage imageStorage;

    @Override
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BaseException(MessageConstant.UPLOAD_FAILED);
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BaseException("仅支持上传图片文件");
        }

        if (file.getSize() > MAX_SIZE) {
            throw new BaseException("图片大小不能超过5MB");
        }

        try {
            return save(file.getBytes(), file.getOriginalFilename(), contentType);
        } catch (IOException e) {
            log.error("图片读取失败", e);
            throw new BaseException(MessageConstant.UPLOAD_FAILED);
        }
    }

    @Override
    public String save(byte[] data, String fileName, String contentType) {
        if (data == null || data.length == 0) {
            throw new BaseException(MessageConstant.UPLOAD_FAILED);
        }

        String objectKey = imageStorage.store(data, fileName, contentType);
        Image image = Image.builder()
                .fileName(fileName)
                .contentType(contentType)
                .fileSize((long) data.length)
                .objectKey(objectKey)
                .createTime(LocalDateTime.now())
                .build();
        imageMapper.insert(image);
        log.info("图片已保存到 MinIO，id：{}，object：{}", image.getId(), objectKey);
        return "/api/common/image/" + image.getId();
    }

    @Override
    public Image getById(Long id) {
        Image image = imageMapper.getById(id);
        if (image == null) {
            return null;
        }
        // 兼容尚未迁移的历史数据（图片仍在数据库中）
        if (image.getObjectKey() != null && !image.getObjectKey().isEmpty()) {
            image.setData(imageStorage.load(image.getObjectKey()));
        }
        return image;
    }
}
