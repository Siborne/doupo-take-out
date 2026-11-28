package com.doupo.service.impl;

import com.doupo.constant.MessageConstant;
import com.doupo.entity.Image;
import com.doupo.exception.BaseException;
import com.doupo.mapper.ImageMapper;
import com.doupo.service.ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * 图片存储业务层
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    private final ImageMapper imageMapper;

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
            Image image = Image.builder()
                    .fileName(file.getOriginalFilename())
                    .contentType(contentType)
                    .fileSize(file.getSize())
                    .data(file.getBytes())
                    .createTime(LocalDateTime.now())
                    .build();
            imageMapper.insert(image);
            log.info("图片已保存到数据库，id：{}，文件名：{}", image.getId(), image.getFileName());
            return "/api/common/image/" + image.getId();
        } catch (IOException e) {
            log.error("图片读取失败", e);
            throw new BaseException(MessageConstant.UPLOAD_FAILED);
        }
    }

    @Override
    public Image getById(Long id) {
        return imageMapper.getById(id);
    }
}
