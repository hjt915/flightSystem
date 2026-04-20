-- ========================================================
-- 补充完整全国各省份航班数据
-- 确保34个省级行政区都有对应的航班
-- ========================================================

USE flight_booking;
SET NAMES utf8mb4;

-- 检查当前已有的城市
-- SELECT DISTINCT departure_city FROM flight ORDER BY departure_city;

-- ========================================================
-- 补充缺少的省份航班
-- ========================================================

-- 河北省 - 石家庄（如已有则跳过）
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'NS5001', '河北航空', '石家庄', '北京', '正定国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '09:30:00', '波音737-800', 150, 20, 6, 120, 16, 4, 480.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'NS5001');

-- 山西省 - 太原
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'HU7201', '海南航空', '太原', '北京', '武宿国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '10:30:00', '空客A320', 160, 24, 8, 130, 18, 6, 550.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'HU7201');

-- 吉林省 - 长春
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CA1620', '中国国际航空', '长春', '北京', '龙嘉国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '07:30:00', '09:20:00', '波音737-800', 150, 20, 6, 120, 16, 4, 780.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CA1620');

-- 黑龙江省 - 哈尔滨
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CZ6210', '中国南方航空', '哈尔滨', '北京', '太平国际机场', '大兴国际机场',
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', '12:30:00', '波音787-9', 220, 30, 8, 180, 24, 6, 1050.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CZ6210');

-- 安徽省 - 合肥
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'ZH8950', '深圳航空', '合肥', '广州', '新桥国际机场', '白云国际机场',
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '11:00:00', '13:20:00', '空客A320', 160, 24, 8, 130, 18, 6, 980.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'ZH8950');

-- 江西省 - 南昌
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CZ3570', '中国南方航空', '南昌', '广州', '昌北国际机场', '白云国际机场',
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00', '15:40:00', '波音737-800', 150, 20, 6, 120, 16, 4, 720.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CZ3570');

-- 海南省 - 海口
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'HU7290', '海南航空', '海口', '北京', '美兰国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:30:00', '12:15:00', '波音787-9', 220, 30, 8, 180, 24, 6, 1580.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'HU7290');

-- 贵州省 - 贵阳
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CZ3685', '中国南方航空', '贵阳', '广州', '龙洞堡国际机场', '白云国际机场',
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30:00', '11:15:00', '空客A321', 180, 24, 8, 150, 20, 6, 820.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CZ3685');

-- 甘肃省 - 兰州
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CA1285', '中国国际航空', '兰州', '北京', '中川国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '10:00:00', '12:30:00', '波音737-800', 150, 20, 6, 120, 16, 4, 1050.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CA1285');

-- 青海省 - 西宁
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CA1265', '中国国际航空', '西宁', '北京', '曹家堡国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '11:30:00', '14:00:00', '波音737-800', 150, 20, 6, 120, 16, 4, 1120.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CA1265');

-- 宁夏 - 银川
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CA8245', '中国国际航空', '银川', '北京', '河东国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:00:00', '10:15:00', '空客A320', 160, 24, 8, 130, 18, 6, 980.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CA8245');

-- 新疆 - 乌鲁木齐
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CA1245', '中国国际航空', '乌鲁木齐', '北京', '地窝堡国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '13:30:00', '波音777-300ER', 300, 40, 12, 240, 32, 10, 2180.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CA1245');

-- 西藏 - 拉萨
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'TV9850', '西藏航空', '拉萨', '成都', '贡嘎国际机场', '双流国际机场',
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '07:30:00', '10:00:00', '空客A319', 120, 16, 4, 100, 12, 3, 1680.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'TV9850');

-- 内蒙古 - 呼和浩特
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CA1145', '中国国际航空', '呼和浩特', '北京', '白塔国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30:00', '11:00:00', '波音737-800', 150, 20, 6, 120, 16, 4, 620.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CA1145');

-- 广西 - 南宁
INSERT IGNORE INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) 
SELECT 'CA1335', '中国国际航空', '南宁', '北京', '吴圩国际机场', '首都国际机场',
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:00:00', '11:00:00', '空客A321', 180, 24, 8, 150, 20, 6, 1420.00, 1
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM flight WHERE flight_no = 'CA1335');

-- ========================================================
-- 验证结果
-- ========================================================
SELECT 
    departure_city AS '出发城市',
    departure_airport AS '出发机场',
    COUNT(*) AS '航班数量'
FROM flight
GROUP BY departure_city, departure_airport
ORDER BY departure_city;

-- 统计各省份覆盖情况
SELECT 
    COUNT(DISTINCT departure_city) AS '覆盖城市数',
    COUNT(*) AS '总航班数'
FROM flight;

SELECT '航班数据补充完成！' AS message;
