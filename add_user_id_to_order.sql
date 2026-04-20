-- 为orders表添加user_id字段
-- 用于关联订单所属的用户
-- 表名：flight_order -> orders

ALTER TABLE `orders` 
ADD COLUMN `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID（订单所属用户）' AFTER `order_no`;

-- 为user_id字段添加索引，提高查询效率
CREATE INDEX `idx_user_id` ON `orders` (`user_id`);
