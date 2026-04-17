-- ========================================================
-- 航班预订系统数据库脚本
-- 数据库：flight_booking
-- 版本：1.0.0
-- 说明：包含所有表的创建语句和初始数据
-- ========================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS flight_booking DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE flight_booking;

-- ========================================================
-- 1. 用户表 (user)
-- ========================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `role` VARCHAR(20) DEFAULT 'admin' COMMENT '角色：admin-管理员',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入管理员用户（用户名：admin，密码：admin）
-- 密码使用MD5加密：21232F297A57A5A743894A0E4A801FC3
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `email`, `status`, `role`) VALUES
('admin', '21232F297A57A5A743894A0E4A801FC3', '系统管理员', '13800138000', 'admin@flightbooking.com', 1, 'admin');

-- ========================================================
-- 2. 航班信息表 (flight)
-- ========================================================
DROP TABLE IF EXISTS `flight`;
CREATE TABLE `flight` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '航班ID',
    `flight_no` VARCHAR(20) NOT NULL COMMENT '航班号（如：CA1234）',
    `airline` VARCHAR(50) NOT NULL COMMENT '航空公司名称',
    `departure_city` VARCHAR(50) NOT NULL COMMENT '出发城市',
    `arrival_city` VARCHAR(50) NOT NULL COMMENT '到达城市',
    `departure_airport` VARCHAR(100) DEFAULT NULL COMMENT '出发机场',
    `arrival_airport` VARCHAR(100) DEFAULT NULL COMMENT '到达机场',
    `flight_date` DATE NOT NULL COMMENT '出发日期',
    `departure_time` TIME NOT NULL COMMENT '起飞时间',
    `arrival_time` TIME NOT NULL COMMENT '到达时间',
    `aircraft_type` VARCHAR(50) DEFAULT NULL COMMENT '机型',
    `economy_seats` INT DEFAULT 0 COMMENT '经济舱座位数',
    `business_seats` INT DEFAULT 0 COMMENT '商务舱座位数',
    `first_seats` INT DEFAULT 0 COMMENT '头等舱座位数',
    `economy_remain` INT DEFAULT 0 COMMENT '经济舱剩余座位',
    `business_remain` INT DEFAULT 0 COMMENT '商务舱剩余座位',
    `first_remain` INT DEFAULT 0 COMMENT '头等舱剩余座位',
    `economy_locked` INT DEFAULT 0 COMMENT '经济舱锁定座位',
    `business_locked` INT DEFAULT 0 COMMENT '商务舱锁定座位',
    `first_locked` INT DEFAULT 0 COMMENT '头等舱锁定座位',
    `base_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '基础价格',
    `status` TINYINT DEFAULT 1 COMMENT '航班状态：0-取消，1-正常，2-延误',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_flight_no` (`flight_no`),
    KEY `idx_departure_city` (`departure_city`),
    KEY `idx_arrival_city` (`arrival_city`),
    KEY `idx_flight_date` (`flight_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='航班信息表';

-- 插入示例航班数据
INSERT INTO `flight` (`flight_no`, `airline`, `departure_city`, `arrival_city`, `departure_airport`, `arrival_airport`, 
    `flight_date`, `departure_time`, `arrival_time`, `aircraft_type`, `economy_seats`, `business_seats`, `first_seats`,
    `economy_remain`, `business_remain`, `first_remain`, `base_price`, `status`) VALUES
('CA1234', '中国国际航空', '北京', '上海', '首都国际机场T3', '浦东国际机场T2', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00:00', '10:30:00', '波音737-800', 150, 20, 8, 120, 15, 5, 800.00, 1),
('MU5678', '中国东方航空', '上海', '北京', '浦东国际机场T1', '首都国际机场T2', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00:00', '16:30:00', '空客A320', 160, 24, 8, 140, 20, 6, 850.00, 1),
('CZ9012', '中国南方航空', '广州', '北京', '白云国际机场T2', '大兴国际机场', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '09:30:00', '12:45:00', '波音777-300ER', 300, 40, 12, 250, 35, 10, 1200.00, 1),
('HU3456', '海南航空', '北京', '深圳', '首都国际机场T2', '宝安国际机场T3', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '11:00:00', '14:30:00', '波音787-9', 220, 30, 8, 180, 25, 6, 1100.00, 1),
('MF7890', '厦门航空', '厦门', '成都', '高崎国际机场T4', '双流国际机场T2', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '07:30:00', '10:45:00', '波音737-800', 140, 16, 4, 100, 12, 3, 650.00, 1),
('3U2468', '四川航空', '成都', '杭州', '天府国际机场T2', '萧山国际机场T4', 
    DATE_ADD(CURDATE(), INTERVAL 3 DAY), '13:00:00', '15:30:00', '空客A321', 180, 24, 8, 150, 20, 6, 720.00, 1),
('ZH1357', '深圳航空', '深圳', '西安', '宝安国际机场T3', '咸阳国际机场T3', 
    DATE_ADD(CURDATE(), INTERVAL 3 DAY), '10:00:00', '13:15:00', '空客A330', 240, 32, 8, 200, 28, 6, 900.00, 1),
('SC9753', '山东航空', '青岛', '武汉', '胶东国际机场', '天河国际机场T3', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '15:30:00', '17:45:00', '波音737-800', 160, 20, 6, 130, 16, 4, 580.00, 1),
('9C8642', '春秋航空', '上海', '重庆', '虹桥国际机场T1', '江北国际机场T3', 
    DATE_ADD(CURDATE(), INTERVAL 2 DAY), '06:30:00', '09:30:00', '空客A320', 180, 0, 0, 150, 0, 0, 450.00, 1),
('CA5678', '中国国际航空', '北京', '广州', '大兴国际机场', '白云国际机场T2', 
    DATE_ADD(CURDATE(), INTERVAL 1 DAY), '16:00:00', '19:30:00', '空客A350', 280, 40, 12, 220, 35, 10, 1250.00, 1);

-- ========================================================
-- 3. 机票价格表 (flight_price)
-- ========================================================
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

-- ========================================================
-- 4. 乘客信息表 (passenger)
-- ========================================================
DROP TABLE IF EXISTS `passenger`;
CREATE TABLE `passenger` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '乘客ID',
    `name` VARCHAR(50) NOT NULL COMMENT '乘客姓名',
    `id_card` VARCHAR(18) NOT NULL COMMENT '身份证号',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `type` VARCHAR(20) DEFAULT 'ADULT' COMMENT '乘客类型：ADULT-成人，CHILD-儿童，INFANT-婴儿',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_id_card` (`id_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='乘客信息表';

-- ========================================================
-- 5. 机票预订订单表 (flight_order)
-- ========================================================
DROP TABLE IF EXISTS `flight_order`;
CREATE TABLE `flight_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号（唯一）',
    `flight_id` BIGINT NOT NULL COMMENT '航班ID',
    `flight_no` VARCHAR(20) NOT NULL COMMENT '航班号',
    `airline` VARCHAR(50) NOT NULL COMMENT '航空公司',
    `departure_city` VARCHAR(50) NOT NULL COMMENT '出发城市',
    `arrival_city` VARCHAR(50) NOT NULL COMMENT '到达城市',
    `flight_date` DATE NOT NULL COMMENT '出发日期',
    `departure_time` TIME NOT NULL COMMENT '起飞时间',
    `arrival_time` TIME NOT NULL COMMENT '到达时间',
    `seat_class` VARCHAR(20) NOT NULL COMMENT '舱位等级：ECONOMY-经济舱，BUSINESS-商务舱，FIRST-头等舱',
    `passenger_id` BIGINT NOT NULL COMMENT '乘客ID',
    `passenger_name` VARCHAR(50) NOT NULL COMMENT '乘客姓名',
    `passenger_id_card` VARCHAR(18) NOT NULL COMMENT '乘客身份证号',
    `passenger_phone` VARCHAR(20) DEFAULT NULL COMMENT '乘客手机号',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    `status` TINYINT DEFAULT 0 COMMENT '订单状态：0-待支付，1-已支付，2-已出票，3-已取消，4-已退款',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_flight_id` (`flight_id`),
    KEY `idx_passenger_id` (`passenger_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='机票预订订单表';

-- ========================================================
-- 完成
-- ========================================================
SELECT '数据库初始化完成！' AS message;
