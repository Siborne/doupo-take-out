USE `doupo_take_out`;

-- 先清理旧演示数据，保证脚本可重复执行
DELETE FROM `order_detail`
WHERE `order_id` IN (SELECT `id` FROM `orders` WHERE `number` LIKE 'DEMO%');
DELETE FROM `orders` WHERE `number` LIKE 'DEMO%';
DELETE FROM `user` WHERE `openid` LIKE 'demo\_%';

-- 近 30 天演示用户：每天 3 ~ 5 人
INSERT INTO `user` (`openid`, `name`, `phone`, `sex`, `id_number`, `avatar`, `create_time`)
WITH RECURSIVE `days` AS (
    SELECT 0 AS `n`
    UNION ALL
    SELECT `n` + 1 FROM `days` WHERE `n` < 29
),
`slots` AS (
    SELECT 0 AS `n`
    UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
)
SELECT
    CONCAT('demo_', `d`.`n`, '_', `s`.`n`),
    CONCAT('演示用户', LPAD(`d`.`n` * 5 + `s`.`n` + 1, 3, '0')),
    CONCAT('139', LPAD(`d`.`n` * 5 + `s`.`n` + 1, 8, '0')),
    IF(MOD(`d`.`n` + `s`.`n`, 2) = 0, '1', '0'),
    NULL,
    NULL,
    TIMESTAMP(
        DATE_SUB(CURDATE(), INTERVAL `d`.`n` DAY),
        MAKETIME(9 + `s`.`n`, MOD(`d`.`n` * 7 + `s`.`n` * 11, 60), 0)
    )
FROM `days` `d`
JOIN `slots` `s` ON `s`.`n` < 3 + MOD(`d`.`n`, 3);

-- 近 30 天演示订单：每天 12 ~ 17 单，约 85% 已完成
INSERT INTO `orders` (
    `number`, `status`, `user_id`, `address_book_id`, `order_time`, `checkout_time`,
    `pay_method`, `pay_status`, `amount`, `remark`, `phone`, `address`, `user_name`,
    `consignee`, `cancel_reason`, `rejection_reason`, `cancel_time`,
    `estimated_delivery_time`, `delivery_status`, `delivery_time`,
    `pack_amount`, `tableware_number`, `tableware_status`
)
WITH RECURSIVE `days` AS (
    SELECT 0 AS `n`
    UNION ALL
    SELECT `n` + 1 FROM `days` WHERE `n` < 29
),
`slots` AS (
    SELECT 0 AS `n`
    UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
    UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8
    UNION ALL SELECT 9 UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12
    UNION ALL SELECT 13 UNION ALL SELECT 14 UNION ALL SELECT 15 UNION ALL SELECT 16
    UNION ALL SELECT 17 UNION ALL SELECT 18 UNION ALL SELECT 19
),
`computed` AS (
    SELECT
        `d`.`n` AS `day_offset`,
        `s`.`n` AS `slot`,
        TIMESTAMP(
            DATE_SUB(CURDATE(), INTERVAL `d`.`n` DAY),
            MAKETIME(10 + MOD(`s`.`n`, 11), MOD(`d`.`n` * 13 + `s`.`n` * 7, 60), 0)
        ) AS `order_time`,
        CASE
            WHEN `d`.`n` = 0 AND MOD(`s`.`n`, 4) IN (0, 1) THEN 2
            WHEN `d`.`n` = 0 AND MOD(`s`.`n`, 4) = 2 THEN 3
            WHEN MOD(`d`.`n` * 7 + `s`.`n` * 3, 20) < 17 THEN 5
            WHEN MOD(`d`.`n` + `s`.`n`, 3) = 0 THEN 6
            ELSE 2
        END AS `status`,
        ROUND(38 + MOD(`d`.`n` * 17 + `s`.`n` * 23, 150) + MOD(`s`.`n`, 4) * 0.5, 2) AS `amount`
    FROM `days` `d`
    JOIN `slots` `s` ON `s`.`n` < 12 + MOD(`d`.`n`, 6)
)
SELECT
    CONCAT('DEMO', DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL `day_offset` DAY), '%Y%m%d'), LPAD(`slot` + 1, 3, '0')),
    `status`,
    COALESCE((SELECT MIN(`id`) FROM `user` WHERE `openid` LIKE 'demo\_%'), 1),
    1,
    `order_time`,
    IF(`status` = 5, DATE_ADD(`order_time`, INTERVAL 15 MINUTE), NULL),
    1,
    IF(`status` = 2, 0, 1),
    `amount`,
    IF(MOD(`slot`, 4) = 0, '不要香菜', NULL),
    CONCAT('138', LPAD(MOD(`day_offset` * 11 + `slot` * 7, 100000000), 8, '0')),
    '北京市朝阳区建国路88号SOHO现代城A座',
    '演示顾客',
    '演示顾客',
    IF(`status` = 6, '用户取消', NULL),
    NULL,
    IF(`status` = 6, DATE_ADD(`order_time`, INTERVAL 10 MINUTE), NULL),
    DATE_ADD(`order_time`, INTERVAL 45 MINUTE),
    1,
    IF(`status` = 5, DATE_ADD(`order_time`, INTERVAL 45 MINUTE), NULL),
    2,
    2,
    1
FROM `computed`;

-- 已完成订单的订单明细：每单 3 个菜品
INSERT INTO `order_detail` (
    `name`, `image`, `order_id`, `dish_id`, `setmeal_id`, `dish_flavor`, `number`, `amount`
)
SELECT
    `dd`.`name`,
    `dd`.`image`,
    `o`.`id`,
    `dd`.`id`,
    NULL,
    NULL,
    1 + MOD(`o`.`id` + `k`.`n`, 2),
    `dd`.`price`
FROM `orders` `o`
JOIN (
    SELECT 0 AS `n` UNION ALL SELECT 1 UNION ALL SELECT 2
) `k`
JOIN (
    SELECT
        `id`, `name`, `image`, `price`,
        ROW_NUMBER() OVER (ORDER BY `id`) AS `rn`,
        COUNT(*) OVER () AS `total`
    FROM `dish`
) `dd` ON `dd`.`rn` = 1 + MOD(`o`.`id` * 3 + `k`.`n` * 7, `dd`.`total`)
WHERE `o`.`number` LIKE 'DEMO%'
  AND `o`.`status` = 5;
