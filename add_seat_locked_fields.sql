-- ========================================================
-- 添加座位锁定字段到航班表
-- 说明：为已存在的flight表添加座位锁定相关字段
-- 前提：已执行 flight-booking.sql 初始化数据库
-- ========================================================

-- 确保数据库存在
CREATE DATABASE IF NOT EXISTS flight_booking DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE flight_booking;

-- 添加经济舱锁定座位字段（如果不存在）
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.columns 
WHERE table_schema = 'flight_booking' 
  AND table_name = 'flight' 
  AND column_name = 'economy_locked';

SET @sql = IF(@col_exists = 0,
  'ALTER TABLE `flight` ADD COLUMN `economy_locked` INT DEFAULT 0 COMMENT ''经济舱锁定座位'' AFTER `first_remain`',
  'SELECT ''Column economy_locked already exists'' AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加商务舱锁定座位字段（如果不存在）
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.columns 
WHERE table_schema = 'flight_booking' 
  AND table_name = 'flight' 
  AND column_name = 'business_locked';

SET @sql = IF(@col_exists = 0,
  'ALTER TABLE `flight` ADD COLUMN `business_locked` INT DEFAULT 0 COMMENT ''商务舱锁定座位'' AFTER `economy_locked`',
  'SELECT ''Column business_locked already exists'' AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加头等舱锁定座位字段（如果不存在）
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM information_schema.columns 
WHERE table_schema = 'flight_booking' 
  AND table_name = 'flight' 
  AND column_name = 'first_locked';

SET @sql = IF(@col_exists = 0,
  'ALTER TABLE `flight` ADD COLUMN `first_locked` INT DEFAULT 0 COMMENT ''头等舱锁定座位'' AFTER `business_locked`',
  'SELECT ''Column first_locked already exists'' AS message'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- @init_database
-- 显示表结构（忽略IDE的"无法解析表"警告，这是IDE静态检查限制）
DESCRIBE `flight`;

SELECT '座位锁定字段添加完成！' AS message;
