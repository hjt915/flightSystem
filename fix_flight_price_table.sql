-- ========================================================
-- 修复flight_price表不存在的问题
-- ========================================================

USE flight_booking;

-- 方案1：如果prices表存在，重命名为flight_price
-- 先检查prices表是否存在
-- 如果存在则重命名
RENAME TABLE IF EXISTS `prices` TO `flight_price`;

-- 方案2：如果上述方案失败，创建新的flight_price表
-- 取消下面的注释来使用
/*
DROP TABLE IF EXISTS `flight_price`;
CREATE TABLE `flight_price` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '价格ID',
    `flight_id` BIGINT NOT NULL COMMENT '航班ID',
    `effective_date` DATE NOT NULL COMMENT '生效日期',
    `economy_price` DECIMAL(10,2) DEFAULT NULL COMMENT '经济舱价格',
    `business_price` DECIMAL(10,2) DEFAULT NULL COMMENT '商务舱价格',
    `first_price` DECIMAL(10,2) DEFAULT NULL COMMENT '头等舱价格',
    `economy_discount` DECIMAL(3,2) DEFAULT 1.00 COMMENT '经济舱折扣',
    `business_discount` DECIMAL(3,2) DEFAULT 1.00 COMMENT '商务舱折扣',
    `first_discount` DECIMAL(3,2) DEFAULT 1.00 COMMENT '头等舱折扣',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_flight_date` (`flight_id`, `effective_date`),
    KEY `idx_flight_id` (`flight_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='机票价格表';
*/

-- 验证表是否创建成功
SHOW TABLES LIKE 'flight_price';

-- 查看表结构
DESC flight_price;

SELECT 'flight_price表修复完成！' AS message;
