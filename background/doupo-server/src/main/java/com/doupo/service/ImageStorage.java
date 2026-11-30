package com.doupo.service;

/**
 * 图片对象存储抽象
 */
public interface ImageStorage {

    /**
     * 保存图片并返回对象键
     */
    String store(byte[] data, String fileName, String contentType);

    /**
     * 根据对象键读取图片
     */
    byte[] load(String objectKey);
}
