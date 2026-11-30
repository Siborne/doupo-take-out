USE `doupo_take_out`;

CREATE TABLE IF NOT EXISTS `image_store` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `file_name` varchar(255) DEFAULT NULL COMMENT '原始文件名',
  `content_type` varchar(100) NOT NULL COMMENT 'MIME类型',
  `file_size` bigint NOT NULL COMMENT '文件大小（字节）',
  `object_key` varchar(255) DEFAULT NULL COMMENT 'MinIO对象键',
  `data` longblob NULL COMMENT '历史图片数据（兼容迁移）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='图片存储';
