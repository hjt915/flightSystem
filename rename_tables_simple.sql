-- ========================================================
-- 数据库表简化查询脚本（使用别名）
-- 说明：不改数据库表名，只用SQL别名让查询更简单
-- ========================================================

USE flight_booking;

-- ========================================================
-- 使用视图简化表名（推荐）
-- 创建视图，用简单的名字访问
-- ========================================================

-- 删除已存在的视图
DROP VIEW IF EXISTS v_orders;
DROP VIEW IF EXISTS v_prices;
DROP VIEW IF EXISTS v_passengers;
DROP VIEW IF EXISTS v_users;

-- 创建简化视图
CREATE VIEW v_orders AS SELECT * FROM flight_order;
CREATE VIEW v_prices AS SELECT * FROM flight_price;
CREATE VIEW v_passengers AS SELECT * FROM passenger;
CREATE VIEW v_users AS SELECT * FROM user;

-- ========================================================
-- 使用视图查询示例
-- ========================================================

-- 查询订单（使用简单视图名）
SELECT * FROM v_orders WHERE status = 1;

-- 查询价格
SELECT * FROM v_prices WHERE economy_discount < 1.0;

-- 查询用户
SELECT id, username, role FROM v_users WHERE status = 1;

-- 查询乘客
SELECT * FROM v_passengers WHERE name LIKE '%张%';

-- ========================================================
-- 或者直接使用表别名
-- ========================================================

-- 使用别名的查询示例
SELECT 
    o.order_no AS '订单号',
    o.passenger_name AS '乘客',
    o.amount AS '金额',
    o.status AS '状态'
FROM flight_order o
WHERE o.status = 1;

SELECT 
    f.flight_no AS '航班号',
    f.departure_city AS '出发',
    f.arrival_city AS '到达',
    f.base_price AS '价格'
FROM flight f
WHERE f.status = 1;

-- 显示所有表
SHOW TABLES;

SELECT '查询脚本加载完成！使用 v_orders, v_prices, v_passengers, v_users 视图即可' AS message;
