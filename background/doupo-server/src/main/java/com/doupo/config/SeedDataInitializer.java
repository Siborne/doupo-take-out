package com.doupo.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import com.doupo.service.ImageService;

import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 首次启动初始化演示图片与套餐数据。
 * 图片来源于 Unsplash，打包在 resources/seed-images 下，启动时写入 image_store 表。
 */
@Component
@Slf4j
@Order(1)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "doupo.seed.enabled", havingValue = "true", matchIfMissing = true)
public class SeedDataInitializer implements ApplicationRunner {

    private static final String SEED_VERSION = "v1";

    private static final String[][] SETMEALS = {
            {"单人工作餐", "39.90", "13", "一荤一素一主食，工作日午餐首选", "setmeal_1.jpg"},
            {"双人超值餐", "79.90", "13", "两人分享的经典组合，荤素搭配", "setmeal_2.jpg"},
            {"家庭欢聚餐", "128.00", "15", "三荤两素，适合家庭聚餐", "setmeal_3.jpg"},
            {"朋友聚会餐", "168.00", "15", "多人分享，分量充足", "setmeal_4.jpg"},
            {"豪华尊享餐", "228.00", "15", "招牌菜品组合，宴请首选", "setmeal_5.jpg"}
    };

    private final JdbcTemplate jdbcTemplate;
    private final ImageService imageService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            initTables();
            Integer seeded = jdbcTemplate.queryForObject(
                    "select count(*) from app_seed where name = ?", Integer.class, SEED_VERSION);
            if (seeded != null && seeded > 0) {
                return;
            }

            Map<String, String> imageUrls = seedImages();
            seedSetmeals(imageUrls);

            jdbcTemplate.update("insert into app_seed(name, created_at) values(?, now())", SEED_VERSION);
            log.info("演示数据初始化完成：图片 {} 张，套餐 {} 个", imageUrls.size(), SETMEALS.length);
        } catch (Exception e) {
            log.error("演示数据初始化失败", e);
        }
    }

    private void initTables() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS image_store (" +
                "id bigint NOT NULL AUTO_INCREMENT," +
                "file_name varchar(255) DEFAULT NULL," +
                "content_type varchar(100) NOT NULL," +
                "file_size bigint NOT NULL," +
                "object_key varchar(255) DEFAULT NULL," +
                "data longblob NULL," +
                "create_time datetime NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                "PRIMARY KEY (id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS app_seed (" +
                "name varchar(64) NOT NULL," +
                "created_at datetime NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                "PRIMARY KEY (name)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

        Integer objectKeyColumn = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.columns where table_schema = database() " +
                        "and table_name = 'image_store' and column_name = 'object_key'",
                Integer.class);
        if (objectKeyColumn == null || objectKeyColumn == 0) {
            jdbcTemplate.execute("alter table image_store add column object_key varchar(255) null after file_size");
        }

        String dataNullable = jdbcTemplate.queryForObject(
                "select is_nullable from information_schema.columns where table_schema = database() " +
                        "and table_name = 'image_store' and column_name = 'data'",
                String.class);
        if ("NO".equalsIgnoreCase(dataNullable)) {
            jdbcTemplate.execute("alter table image_store modify column data longblob null");
        }
    }

    private Map<String, String> seedImages() throws Exception {
        Map<String, String> urls = new HashMap<>();
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath*:seed-images/*.jpg");

        for (Resource resource : resources) {
            String fileName = resource.getFilename();
            if (fileName == null) {
                continue;
            }

            byte[] data;
            try (InputStream inputStream = resource.getInputStream()) {
                data = inputStream.readAllBytes();
            }

            String url = imageService.save(data, fileName, "image/jpeg");
            urls.put(fileName, url);

            if (fileName.startsWith("dish_")) {
                long dishId = Long.parseLong(fileName.substring("dish_".length(), fileName.length() - 4));
                jdbcTemplate.update("update dish set image = ?, update_time = now() where id = ?", url, dishId);
            }
        }
        return urls;
    }

    private void seedSetmeals(Map<String, String> imageUrls) {
        List<Map<String, Object>> dishes = jdbcTemplate.queryForList(
                "select id, name, price from dish where status = 1 order by id");
        if (dishes.isEmpty()) {
            return;
        }

        int offset = 0;
        for (String[] definition : SETMEALS) {
            String name = definition[0];
            Integer exists = jdbcTemplate.queryForObject(
                    "select count(*) from setmeal where name = ?", Integer.class, name);
            if (exists != null && exists > 0) {
                continue;
            }

            String imageUrl = imageUrls.getOrDefault(definition[4], "");
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement statement = connection.prepareStatement(
                        "insert into setmeal(category_id, name, price, status, description, image, " +
                                "create_time, update_time, create_user, update_user) " +
                                "values(?, ?, ?, 1, ?, ?, now(), now(), 1, 1)",
                        Statement.RETURN_GENERATED_KEYS);
                statement.setLong(1, Long.parseLong(definition[2]));
                statement.setString(2, name);
                statement.setBigDecimal(3, new BigDecimal(definition[1]));
                statement.setString(4, definition[3]);
                statement.setString(5, imageUrl);
                return statement;
            }, keyHolder);

            Number key = keyHolder.getKey();
            if (key == null) {
                continue;
            }
            long setmealId = key.longValue();

            for (int i = 0; i < 3; i++) {
                Map<String, Object> dish = dishes.get((offset + i) % dishes.size());
                jdbcTemplate.update(
                        "insert into setmeal_dish(setmeal_id, dish_id, name, price, copies) values(?, ?, ?, ?, ?)",
                        setmealId, dish.get("id"), dish.get("name"), dish.get("price"), 1);
            }
            offset += 3;
        }
    }
}
