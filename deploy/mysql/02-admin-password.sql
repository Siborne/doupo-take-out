USE `doupo_take_out`;

UPDATE `employee`
SET `password` = MD5('123456')
WHERE `username` = 'admin';
