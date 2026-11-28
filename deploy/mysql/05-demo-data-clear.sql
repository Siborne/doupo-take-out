USE `doupo_take_out`;

DELETE FROM `order_detail`
WHERE `order_id` IN (SELECT `id` FROM `orders` WHERE `number` LIKE 'DEMO%');
DELETE FROM `orders` WHERE `number` LIKE 'DEMO%';
DELETE FROM `user` WHERE `openid` LIKE 'demo\_%';
