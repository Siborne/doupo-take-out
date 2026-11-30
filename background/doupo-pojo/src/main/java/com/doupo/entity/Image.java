package com.doupo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 图片存储
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Image implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    //原始文件名
    private String fileName;

    //MIME类型
    private String contentType;

    //文件大小（字节）
    private Long fileSize;

    //对象存储中的对象键
    private String objectKey;

    //图片二进制数据
    private byte[] data;

    //上传时间
    private LocalDateTime createTime;
}
