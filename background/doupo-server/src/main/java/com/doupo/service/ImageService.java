package com.doupo.service;

import com.doupo.entity.Image;
import org.springframework.web.multipart.MultipartFile;

public interface ImageService {

    /**
     * 上传图片并返回访问地址
     */
    String upload(MultipartFile file);

    /**
     * 保存图片字节并返回访问地址
     */
    String save(byte[] data, String fileName, String contentType);

    /**
     * 根据id查询图片
     */
    Image getById(Long id);
}
