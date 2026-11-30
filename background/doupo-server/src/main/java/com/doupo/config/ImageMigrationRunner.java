package com.doupo.config;

import com.doupo.service.ImageStorage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 将早期存储在 MySQL 中的图片迁移到 MinIO，迁移后释放数据库空间。
 */
@Component
@Slf4j
@Order(2)
@RequiredArgsConstructor
public class ImageMigrationRunner implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;
    private final ImageStorage imageStorage;

    @Override
    public void run(ApplicationArguments args) {
        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                    "select id, file_name, content_type, data from image_store " +
                            "where object_key is null and data is not null");
            if (rows.isEmpty()) {
                return;
            }

            int migrated = 0;
            for (Map<String, Object> row : rows) {
                byte[] data = (byte[]) row.get("data");
                if (data == null || data.length == 0) {
                    continue;
                }
                String objectKey = imageStorage.store(
                        data,
                        (String) row.get("file_name"),
                        (String) row.get("content_type"));
                jdbcTemplate.update(
                        "update image_store set object_key = ?, data = null where id = ?",
                        objectKey, row.get("id"));
                migrated++;
            }
            log.info("历史图片迁移到 MinIO 完成：{} 张", migrated);
        } catch (Exception e) {
            log.error("历史图片迁移失败", e);
        }
    }
}
