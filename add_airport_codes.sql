-- ========================================================
-- 添加机场信息字段到航班表
-- 说明：为出发机场和到达机场添加更详细的信息支持
-- ========================================================

USE flight_booking;

-- 检查并添加出发机场代码字段
ALTER TABLE `flight` 
ADD COLUMN `departure_airport_code` VARCHAR(10) DEFAULT NULL COMMENT '出发机场代码（如：PEK）' AFTER `departure_airport`;

-- 检查并添加到达机场代码字段
ALTER TABLE `flight` 
ADD COLUMN `arrival_airport_code` VARCHAR(10) DEFAULT NULL COMMENT '到达机场代码（如：PVG）' AFTER `arrival_airport`;

-- 更新现有数据的机场代码
UPDATE `flight` SET `departure_airport_code` = 'PEK' WHERE `departure_airport` LIKE '%首都国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'PKX' WHERE `departure_airport` LIKE '%大兴国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'PVG' WHERE `departure_airport` LIKE '%浦东国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'SHA' WHERE `departure_airport` LIKE '%虹桥国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'CAN' WHERE `departure_airport` LIKE '%白云国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'SZX' WHERE `departure_airport` LIKE '%宝安国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'CTU' WHERE `departure_airport` LIKE '%双流国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'TFU' WHERE `departure_airport` LIKE '%天府国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'HGH' WHERE `departure_airport` LIKE '%萧山国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'WUH' WHERE `departure_airport` LIKE '%天河国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'XIY' WHERE `departure_airport` LIKE '%咸阳国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'CKG' WHERE `departure_airport` LIKE '%江北国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'NKG' WHERE `departure_airport` LIKE '%禄口国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'TSN' WHERE `departure_airport` LIKE '%滨海国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'CSX' WHERE `departure_airport` LIKE '%黄花国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'CGO' WHERE `departure_airport` LIKE '%新郑国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'SHE' WHERE `departure_airport` LIKE '%桃仙国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'TAO' WHERE `departure_airport` LIKE '%胶东国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'XMN' WHERE `departure_airport` LIKE '%高崎国际机场%';
UPDATE `flight` SET `departure_airport_code` = 'KMG' WHERE `departure_airport` LIKE '%长水国际机场%';

-- 到达机场代码同样更新
UPDATE `flight` SET `arrival_airport_code` = 'PEK' WHERE `arrival_airport` LIKE '%首都国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'PKX' WHERE `arrival_airport` LIKE '%大兴国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'PVG' WHERE `arrival_airport` LIKE '%浦东国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'SHA' WHERE `arrival_airport` LIKE '%虹桥国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'CAN' WHERE `arrival_airport` LIKE '%白云国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'SZX' WHERE `arrival_airport` LIKE '%宝安国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'CTU' WHERE `arrival_airport` LIKE '%双流国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'TFU' WHERE `arrival_airport` LIKE '%天府国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'HGH' WHERE `arrival_airport` LIKE '%萧山国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'WUH' WHERE `arrival_airport` LIKE '%天河国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'XIY' WHERE `arrival_airport` LIKE '%咸阳国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'CKG' WHERE `arrival_airport` LIKE '%江北国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'NKG' WHERE `arrival_airport` LIKE '%禄口国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'TSN' WHERE `arrival_airport` LIKE '%滨海国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'CSX' WHERE `arrival_airport` LIKE '%黄花国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'CGO' WHERE `arrival_airport` LIKE '%新郑国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'SHE' WHERE `arrival_airport` LIKE '%桃仙国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'TAO' WHERE `arrival_airport` LIKE '%胶东国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'XMN' WHERE `arrival_airport` LIKE '%高崎国际机场%';
UPDATE `flight` SET `arrival_airport_code` = 'KMG' WHERE `arrival_airport` LIKE '%长水国际机场%';

-- 添加索引以提升查询性能
ALTER TABLE `flight` ADD INDEX `idx_departure_airport_code` (`departure_airport_code`);
ALTER TABLE `flight` ADD INDEX `idx_arrival_airport_code` (`arrival_airport_code`);

SELECT '机场信息字段添加完成！' AS message;
