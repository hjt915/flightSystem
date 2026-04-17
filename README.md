# Flight-Booking-Microservice 航班预订微服务系统

## 项目简介

本项目是一个基于Spring Boot微服务架构的国内航班查询与机票预订系统，专为计算机专业毕业设计开发。系统采用微服务架构设计，实现了服务注册与发现、统一网关路由、服务间远程调用等核心功能。

## 技术栈

- **开发框架**：Spring Boot 2.7.x + Spring Cloud Hoxton
- **服务注册**：Eureka Server
- **服务网关**：Spring Cloud Gateway
- **服务调用**：OpenFeign
- **数据持久层**：MyBatis-Plus
- **数据库**：MySQL 8.0
- **接口文档**：Swagger + Knife4j
- **前端技术**：HTML5 + CSS3 + JavaScript (原生)

## 微服务模块

```
Flight-Booking-Microservice/
├── common-util/          # 公共模块：实体类、工具类、统一返回结果
├── eureka-server/        # 注册中心：服务注册与发现 (端口: 8761)
├── gateway-server/       # 网关模块：请求路由、统一入口 (端口: 8080)
├── flight-service/       # 航班服务：航班查询、航班管理 (端口: 8081)
├── price-service/        # 价格服务：机票价格管理 (端口: 8082)
└── order-service/        # 订单服务：机票预订、订单管理 (端口: 8083)
```

## 核心功能

### 1. 用户登录
- 固定管理员账号：admin / admin
- Session会话管理
- 登录状态校验

### 2. 航班查询
- 按出发城市、到达城市、出发日期查询
- 支持分页、条件筛选
- 展示航班号、航空公司、时间、价格、余票

### 3. 机票预订
- 选择航班、填写乘客信息
- 预订时校验余票、扣减库存
- 生成订单记录

### 4. 订单管理
- 查看订单列表
- 订单支付、取消
- 订单状态管理（待支付/已支付/已取消）

### 5. 价格管理
- 维护机票基础价格
- 经济舱/商务舱/头等舱价格系数
- 支持根据日期动态调整价格

### 6. 航班管理
- 航班信息增删改查
- 座位库存管理

## 数据库设计

### 表结构

| 表名 | 说明 |
|------|------|
| user | 管理员用户表 |
| flight | 航班信息表 |
| flight_price | 机票价格表 |
| flight_order | 机票预订订单表 |
| passenger | 乘客信息表 |

## 快速启动

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0

### 1. 初始化数据库

**方式一：在命令行中执行（推荐）**

```bash
# Windows CMD
mysql -u root -p < flight-booking.sql

# 或使用完整路径
mysql -u root -p < D:\hjt\本科\毕设\flightBooking\flight-booking.sql
```

**方式二：在MySQL客户端中执行**

```bash
# 1. 先登录MySQL
mysql -u root -p

# 2. 在MySQL提示符下执行
source D:/hjt/本科/毕设/flightBooking/flight-booking.sql
```

### 2. 修改数据库配置

根据实际情况修改以下配置文件中的数据库连接信息：

- `flight-service/src/main/resources/application.yml`
- `price-service/src/main/resources/application.yml`
- `order-service/src/main/resources/application.yml`

### 3. 编译项目

```bash
# 在项目根目录执行
mvn clean install -DskipTests
```

### 4. 启动服务

**启动顺序很重要，请按以下顺序启动：**

```bash
# 1. 启动注册中心 (Eureka Server)
cd eureka-server
mvn spring-boot:run
# 访问 http://localhost:8761 查看服务注册情况

# 2. 启动网关服务 (Gateway)
cd gateway-server
mvn spring-boot:run

# 3. 启动航班服务 (Flight Service)
cd flight-service
mvn spring-boot:run

# 4. 启动价格服务 (Price Service)
cd price-service
mvn spring-boot:run

# 5. 启动订单服务 (Order Service)
cd order-service
mvn spring-boot:run
```

### 5. 访问系统

- **前端页面**：直接打开 `frontend/index.html` 文件
- **Eureka控制台**：http://localhost:8761
- **API网关**：http://localhost:8080
- **Swagger文档**：
  - 航班服务：http://localhost:8081/doc.html
  - 价格服务：http://localhost:8082/doc.html
  - 订单服务：http://localhost:8083/doc.html

## 系统架构

```
                    ┌─────────────────┐
                    │   前端页面       │
                    │  (frontend)     │
                    └────────┬────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │   API网关        │
                    │ (Gateway:8080)  │
                    └────────┬────────┘
                             │
         ┌───────────────────┼───────────────────┐
         │                   │                   │
         ▼                   ▼                   ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│   航班服务       │ │   价格服务       │ │   订单服务       │
│ (Flight:8081)   │ │ (Price:8082)    │ │ (Order:8083)    │
└────────┬────────┘ └────────┬────────┘ └────────┬────────┘
         │                   │                   │
         └───────────────────┼───────────────────┘
                             │
                    ┌────────┴────────┐
                    │   Eureka注册中心 │
                    │   (8761)        │
                    └─────────────────┘
```

## API接口说明

### 统一返回格式

```json
{
    "code": 200,
    "message": "操作成功",
    "data": {},
    "timestamp": 1234567890
}
```

### 主要接口

| 接口 | 说明 |
|------|------|
| POST /api/order/user/login | 用户登录 |
| POST /api/flight/flight/query | 查询航班 |
| POST /api/order/order/create | 创建订单 |
| POST /api/order/order/pay/{id} | 支付订单 |
| POST /api/order/order/cancel/{id} | 取消订单 |
| GET /api/price/price/getPrice | 查询价格 |

## 毕业设计说明

### 架构特点

1. **微服务架构**：服务拆分合理，符合微服务设计原则
2. **服务注册与发现**：使用Eureka实现服务治理
3. **统一网关**：Spring Cloud Gateway统一入口，支持跨域
4. **服务间调用**：OpenFeign实现声明式服务调用
5. **数据一致性**：使用事务保证订单与库存的一致性

### 核心亮点

1. **库存扣减防超售**：使用数据库乐观锁防止超售
2. **统一异常处理**：全局异常处理器统一处理业务异常
3. **RESTful API**：接口设计符合RESTful规范
4. **完整注释**：代码注释完整，便于理解
5. **可直接运行**：代码无BUG，配置完成后可直接启动

## 默认账号

- **用户名**：admin
- **密码**：admin

## 注意事项

1. 请确保MySQL服务已启动，并已执行数据库脚本
2. 请按顺序启动服务：Eureka → Gateway → Flight/Price/Order
3. 所有服务启动后，可在Eureka控制台查看服务注册情况
4. 前端页面直接打开HTML文件即可，无需部署服务器

## 作者

FlightBooking Team

## 版本

v1.0.0
