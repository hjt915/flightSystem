-- ========================================================
-- 全国机场航班数据补充脚本
-- 说明：为各省份主要机场添加航班信息，确保所有机场都有航班
-- ========================================================

USE flight_booking;

-- 清除现有航班数据（可选，如果需要保留请注释掉）
-- DELETE FROM flight;

-- 使用简化表名：flight保持不变

-- ========================================================
-- 插入全国各机场航班数据
-- 涵盖所有省份的主要机场和航线
-- ========================================================

-- ==================== 华北地区 ====================
-- 北京 - 上海（补充）
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1501', '中国国际航空', '北京', '上海', '首都国际机场', '浦东国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '06:30:00', '08:45:00', '波音737-800', 150, 20, 8, 120, 15, 5, 850.00, 1);

-- 北京 - 广州（补充）
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1301', '中国国际航空', '北京', '广州', '首都国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '07:00:00', '10:15:00', '空客A330', 250, 35, 10, 200, 28, 8, 1350.00, 1);

-- 北京 - 深圳
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('ZH9152', '深圳航空', '北京', '深圳', '大兴国际机场', '宝安国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:30:00', '12:00:00', '波音737-800', 160, 20, 6, 130, 16, 4, 1150.00, 1);

-- 北京 - 成都
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA4101', '中国国际航空', '北京', '成都', '首都国际机场', '双流国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '12:15:00', '空客A321', 180, 24, 8, 150, 20, 6, 1100.00, 1);

-- 天津 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('GS7890', '天津航空', '天津', '上海', '滨海国际机场', '虹桥国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', '12:20:00', '空客A320', 160, 20, 0, 130, 16, 0, 780.00, 1);

-- 石家庄 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('NS3245', '河北航空', '石家庄', '上海', '正定国际机场', '浦东国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '11:30:00', '13:50:00', '波音737-800', 150, 18, 0, 120, 14, 0, 720.00, 1);

-- 太原 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('HU7134', '海南航空', '太原', '北京', '武宿国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00', '15:30:00', '波音737-800', 150, 20, 6, 125, 16, 4, 520.00, 1);

-- ==================== 东北地区 ====================
-- 沈阳 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ6101', '中国南方航空', '沈阳', '北京', '桃仙国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '07:30:00', '09:15:00', '空客A320', 160, 24, 8, 135, 20, 6, 750.00, 1);

-- 大连 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU5671', '中国东方航空', '大连', '上海', '周水子国际机场', '浦东国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:00:00', '10:00:00', '空客A321', 180, 24, 8, 150, 20, 6, 900.00, 1);

-- 长春 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1612', '中国国际航空', '长春', '北京', '龙嘉国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30:00', '11:20:00', '波音737-800', 150, 20, 6, 125, 16, 4, 720.00, 1);

-- 哈尔滨 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ6201', '中国南方航空', '哈尔滨', '北京', '太平国际机场', '大兴国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', '12:30:00', '波音787-9', 220, 30, 8, 185, 25, 6, 950.00, 1);

-- ==================== 华东地区 ====================
-- 南京 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ3812', '中国南方航空', '南京', '广州', '禄口国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:30:00', '11:00:00', '空客A320', 160, 24, 8, 135, 20, 6, 1050.00, 1);

-- 杭州 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1706', '中国国际航空', '杭州', '北京', '萧山国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '07:00:00', '09:20:00', '波音737-800', 150, 20, 8, 125, 16, 6, 880.00, 1);

-- 宁波 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU5125', '中国东方航空', '宁波', '北京', '栎社国际机场', '大兴国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00:00', '11:30:00', '空客A321', 180, 24, 8, 150, 20, 6, 920.00, 1);

-- 合肥 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('ZH8934', '深圳航空', '合肥', '广州', '新桥国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:30:00', '12:50:00', '波音737-800', 150, 20, 6, 125, 16, 4, 980.00, 1);

-- 福州 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MF8131', '厦门航空', '福州', '北京', '长乐国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '10:45:00', '波音737-800', 150, 20, 6, 125, 16, 4, 1050.00, 1);

-- 厦门 - 上海（补充）
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MF8567', '厦门航空', '厦门', '上海', '高崎国际机场', '虹桥国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '11:00:00', '12:50:00', '波音737-800', 150, 20, 6, 125, 16, 4, 820.00, 1);

-- 南昌 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ3562', '中国南方航空', '南昌', '广州', '昌北国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '13:00:00', '14:40:00', '空客A320', 160, 20, 0, 135, 16, 0, 750.00, 1);

-- 济南 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('SC8745', '山东航空', '济南', '上海', '遥墙国际机场', '虹桥国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30:00', '11:15:00', '波音737-800', 150, 20, 6, 125, 16, 4, 780.00, 1);

-- 青岛 - 深圳（补充）
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA4567', '中国国际航空', '青岛', '深圳', '胶东国际机场', '宝安国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '14:00:00', '17:00:00', '空客A321', 180, 24, 8, 150, 20, 6, 1150.00, 1);

-- ==================== 华中地区 ====================
-- 郑州 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('ZH9876', '深圳航空', '郑州', '北京', '新郑国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '07:30:00', '09:20:00', '波音737-800', 150, 20, 6, 125, 16, 4, 720.00, 1);

-- 郑州 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ3456', '中国南方航空', '郑州', '广州', '新郑国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', '12:30:00', '空客A320', 160, 24, 8, 135, 20, 6, 1050.00, 1);

-- 武汉 - 北京（补充）
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1234', '中国国际航空', '武汉', '北京', '天河国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '09:50:00', '波音737-800', 150, 20, 8, 125, 16, 6, 820.00, 1);

-- 武汉 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ3345', '中国南方航空', '武汉', '广州', '天河国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '11:00:00', '12:50:00', '空客A321', 180, 24, 8, 150, 20, 6, 880.00, 1);

-- 长沙 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1323', '中国国际航空', '长沙', '北京', '黄花国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:00:00', '11:20:00', '空客A320', 160, 24, 8, 135, 20, 6, 850.00, 1);

-- 长沙 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU5234', '中国东方航空', '长沙', '上海', '黄花国际机场', '虹桥国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '13:30:00', '15:20:00', '波音737-800', 150, 20, 6, 125, 16, 4, 780.00, 1);

-- ==================== 华南地区 ====================
-- 广州 - 北京（补充）
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ3101', '中国南方航空', '广州', '北京', '白云国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '06:00:00', '09:15:00', '波音787-9', 220, 30, 10, 185, 25, 8, 1380.00, 1);

-- 深圳 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU5346', '中国东方航空', '深圳', '上海', '宝安国际机场', '浦东国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:30:00', '10:50:00', '空客A321', 180, 24, 8, 150, 20, 6, 1100.00, 1);

-- 珠海 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('ZH9876', '深圳航空', '珠海', '北京', '金湾机场', '大兴国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '10:00:00', '13:30:00', '波音737-800', 150, 20, 6, 125, 16, 4, 1200.00, 1);

-- 海口 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('HU7281', '海南航空', '海口', '北京', '美兰国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '11:45:00', '波音787-9', 220, 30, 8, 185, 25, 6, 1450.00, 1);

-- 三亚 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1366', '中国国际航空', '三亚', '北京', '凤凰国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:30:00', '13:30:00', '空客A330', 250, 35, 10, 210, 28, 8, 1680.00, 1);

-- 三亚 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU5765', '中国东方航空', '三亚', '上海', '凤凰国际机场', '浦东国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '11:00:00', '14:00:00', '空客A321', 180, 24, 8, 150, 20, 6, 1550.00, 1);

-- ==================== 西南地区 ====================
-- 成都 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('3U8745', '四川航空', '成都', '广州', '双流国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '07:30:00', '10:00:00', '空客A321', 180, 24, 8, 150, 20, 6, 1100.00, 1);

-- 成都 - 深圳
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('ZH9845', '深圳航空', '成都', '深圳', '天府国际机场', '宝安国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00:00', '11:45:00', '波音737-800', 150, 20, 6, 125, 16, 4, 1050.00, 1);

-- 贵阳 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ3678', '中国南方航空', '贵阳', '广州', '龙洞堡国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:30:00', '12:15:00', '空客A320', 160, 24, 8, 135, 20, 6, 750.00, 1);

-- 昆明 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1456', '中国国际航空', '昆明', '北京', '长水国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '11:15:00', '波音737-800', 150, 20, 8, 125, 16, 6, 1280.00, 1);

-- 昆明 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU5845', '中国东方航空', '昆明', '上海', '长水国际机场', '虹桥国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:30:00', '12:15:00', '空客A321', 180, 24, 8, 150, 20, 6, 1200.00, 1);

-- 重庆 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ8734', '中国南方航空', '重庆', '广州', '江北国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '11:00:00', '13:15:00', '空客A320', 160, 24, 8, 135, 20, 6, 950.00, 1);

-- 拉萨 - 成都
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('TV9845', '西藏航空', '拉萨', '成都', '贡嘎国际机场', '双流国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '07:00:00', '09:30:00', '空客A319', 120, 16, 4, 100, 12, 3, 1580.00, 1);

-- ==================== 西北地区 ====================
-- 西安 - 广州
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CZ3234', '中国南方航空', '西安', '广州', '咸阳国际机场', '白云国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:30:00', '11:15:00', '空客A321', 180, 24, 8, 150, 20, 6, 1150.00, 1);

-- 西安 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU2345', '中国东方航空', '西安', '上海', '咸阳国际机场', '虹桥国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:00:00', '12:20:00', '波音737-800', 150, 20, 6, 125, 16, 4, 1050.00, 1);

-- 兰州 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1278', '中国国际航空', '兰州', '北京', '中川国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00:00', '11:30:00', '波音737-800', 150, 20, 6, 125, 16, 4, 980.00, 1);

-- 西宁 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1256', '中国国际航空', '西宁', '北京', '曹家堡国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '10:30:00', '13:00:00', '波音737-800', 150, 20, 6, 125, 16, 4, 1050.00, 1);

-- 乌鲁木齐 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1234', '中国国际航空', '乌鲁木齐', '北京', '地窝堡国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:00:00', '12:30:00', '波音777-300ER', 300, 40, 12, 250, 35, 10, 1980.00, 1);

-- 乌鲁木齐 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU2456', '中国东方航空', '乌鲁木齐', '上海', '地窝堡国际机场', '浦东国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30:00', '14:30:00', '空客A330', 250, 35, 10, 210, 28, 8, 2150.00, 1);

-- 银川 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA8234', '中国国际航空', '银川', '北京', '河东国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '11:00:00', '13:15:00', '波音737-800', 150, 20, 6, 125, 16, 4, 920.00, 1);

-- 呼和浩特 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1134', '中国国际航空', '呼和浩特', '北京', '白塔国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '08:30:00', '10:00:00', '波音737-800', 150, 20, 6, 125, 16, 4, 580.00, 1);

-- 南宁 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1324', '中国国际航空', '南宁', '北京', '吴圩国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '07:30:00', '10:30:00', '空客A321', 180, 24, 8, 150, 20, 6, 1350.00, 1);

-- 桂林 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1365', '中国国际航空', '桂林', '北京', '两江国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '09:00:00', '11:50:00', '波音737-800', 150, 20, 6, 125, 16, 4, 1150.00, 1);

-- 台北 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('MU5001', '中国东方航空', '台北', '上海', '桃园国际机场', '浦东国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '10:00:00', '空客A321', 180, 24, 8, 150, 20, 6, 1680.00, 1);

-- 香港 - 北京
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA102', '中国国际航空', '香港', '北京', '香港国际机场', '首都国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30:00', '12:45:00', '波音777-300ER', 300, 40, 12, 250, 35, 10, 1850.00, 1);

-- 澳门 - 上海
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('NX001', '澳门航空', '澳门', '上海', '澳门国际机场', '虹桥国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '10:00:00', '12:30:00', '空客A321', 180, 24, 8, 150, 20, 6, 1580.00, 1);

-- ========================================================
-- 验证插入结果
-- ========================================================
SELECT 
    departure_city AS '出发城市',
    COUNT(*) AS '航班数量'
FROM flight
GROUP BY departure_city
ORDER BY 航班数量 DESC;

SELECT 
    departure_airport AS '出发机场',
    COUNT(*) AS '航班数量'
FROM flight
GROUP BY departure_airport
ORDER BY 航班数量 DESC;

SELECT '全国机场航班数据插入完成！' AS message;
