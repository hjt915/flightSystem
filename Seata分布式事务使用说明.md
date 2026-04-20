# Seata分布式事务使用说明

## 功能概述

本次更新实现了基于Seata的分布式事务，确保"锁定座位"和"创建订单"两个跨服务操作的原子性：
- **原子性保证**：如果创建订单失败，已锁定的座位会自动回滚
- **简化代码**：不再需要手动捕获异常并调用解锁座位接口
- **数据一致性**：通过全局事务保证跨服务的数据一致性

## 已完成的修改

### 1. 前端功能增强
- ✅ 订单列表添加"查看详情"按钮
- ✅ 订单列表添加"取消订单"按钮
- ✅ 创建订单详情模态框，展示完整的订单、航班、乘客信息

### 2. 后端分布式事务实现
- ✅ 添加Seata依赖（order-service和flight-service）
- ✅ 配置Seata事务组和注册中心
- ✅ 在OrderService.createOrder方法上添加@GlobalTransactional注解
- ✅ 移除手动的try-catch解锁逻辑，由Seata自动处理回滚

### 3. 数据库支持
- ✅ 创建undo_log表（用于存储Seata回滚日志）

## 部署步骤

### 第一步：下载并启动Seata Server

1. **下载Seata Server**
   ```
   访问 https://github.com/seata/seata/releases
   下载 seata-server-1.7.0.zip（或最新版本）
   ```

2. **解压并配置**
   ```bash
   # 解压
   unzip seata-server-1.7.0.zip
   cd seata
   
   # 编辑配置文件 conf/application.yml
   ```

3. **修改conf/application.yml**
   ```yaml
   server:
     port: 7091
   
   spring:
     application:
       name: seata-server
   
   logging:
     config: classpath:logback-spring.xml
     file:
       path: ${log.home:${root}/logs}
   
   console:
     user:
       username: seata
       password: seata
   
   seata:
     config:
       type: file
     registry:
       type: file
     store:
       mode: file
   ```

4. **启动Seata Server**
   ```bash
   # Windows
   bin\seata-server.bat
   
   # Linux/Mac
   bin/seata-server.sh
   ```
   
   默认监听端口：8091

### 第二步：执行数据库脚本

1. **创建undo_log表**
   ```bash
   mysql -u root -p flight_booking < undo_log.sql
   ```
   
   或者手动执行：
   ```sql
   CREATE TABLE IF NOT EXISTS `undo_log` (
     `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
     `branch_id` bigint(20) NOT NULL COMMENT '分支事务ID',
     `xid` varchar(100) NOT NULL COMMENT '全局事务ID',
     `context` varchar(128) NOT NULL COMMENT '上下文',
     `rollback_info` longblob NOT NULL COMMENT '回滚信息',
     `log_status` int(11) NOT NULL COMMENT '状态，0正常，1全局已完成',
     `log_created` datetime NOT NULL COMMENT '创建时间',
     `log_modified` datetime NOT NULL COMMENT '修改时间',
     PRIMARY KEY (`id`),
     UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`)
   ) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='Seata分布式事务回滚日志表';
   ```

### 第三步：启动微服务

按以下顺序启动服务：
1. Eureka Server (端口8761)
2. Gateway Server (端口8080)
3. Flight Service (端口8081)
4. Price Service (端口8082)
5. Order Service (端口8083)

### 第四步：测试分布式事务

#### 测试场景1：正常创建订单
1. 打开前端页面 frontend/index.html
2. 查询航班并预订机票
3. 填写乘客信息并提交
4. **预期结果**：订单创建成功，座位锁定成功

#### 测试场景2：订单创建失败，座位自动回滚
1. 修改OrderService.createOrder方法，在创建订单前故意抛出异常：
   ```java
   // 在第7步创建订单前添加
   if (true) {
       throw new BusinessException("模拟订单创建失败");
   }
   ```
2. 尝试预订机票
3. **预期结果**：
   - 订单创建失败
   - 座位锁定自动回滚（检查数据库中的locked字段是否恢复）
   - undo_log表中会产生回滚日志记录

#### 测试场景3：并发预订测试
1. 使用JMeter或其他工具模拟并发请求
2. 同时预订同一航班的同一舱位
3. **预期结果**：
   - 分布式锁保证不会超卖
   - Seata保证事务一致性

## 工作原理

### 分布式事务流程

```
Order Service (TM - Transaction Manager)
    |
    |-- 开始全局事务 (@GlobalTransactional)
    |
    |-- 调用 Flight Service.lockSeat() (RM - Resource Manager)
    |       |-- 执行座位锁定
    |       |-- 记录undo_log
    |       |-- 注册分支事务
    |
    |-- 创建订单 (本地事务)
    |       |-- 保存乘客信息
    |       |-- 保存订单信息
    |       |-- 记录undo_log
    |
    |-- 所有操作成功 → 提交全局事务
    |       |-- Seata异步删除undo_log
    |
    |-- 任何操作失败 → 回滚全局事务
            |-- Seata读取undo_log
            |-- 反向补偿：解锁座位、删除订单
```

### 关键注解说明

- **@GlobalTransactional**：标记全局事务的起点
  - `name`：事务名称，用于监控和日志
  - `rollbackFor`：指定哪些异常触发回滚

- **@Transactional**：本地事务注解
  - 每个服务的本地操作仍然需要本地事务

### undo_log表的作用

undo_log表是Seata AT模式的核心：
1. **前置镜像**：记录数据修改前的状态
2. **后置镜像**：记录数据修改后的状态
3. **回滚时使用**：通过对比前后镜像，生成反向SQL进行补偿

## 配置说明

### order-service/application.yml
```yaml
seata:
  enabled: true
  application-id: order-service
  tx-service-group: flight_booking_tx_group  # 事务组名称
  service:
    vgroup-mapping:
      flight_booking_tx_group: default      # 映射到默认的Seata集群
    grouplist:
      default: 127.0.0.1:8091              # Seata Server地址
```

### flight-service/application.yml
配置与order-service相同，确保使用相同的事务组名称。

## 监控和日志

### 查看全局事务ID (XID)
在日志中搜索关键字：
```
订单创建成功：orderNo=xxx, xid=xxx
```

### 查看undo_log记录
```sql
SELECT * FROM undo_log ORDER BY log_created DESC LIMIT 10;
```

### Seata Server日志
```
seata/logs/seata-server.log
```

## 注意事项

1. **Seata Server必须启动**：否则分布式事务无法工作
2. **数据库必须支持事务**：使用InnoDB引擎
3. **网络稳定性**：Seata需要与各服务保持通信
4. **性能影响**：分布式事务会带来一定的性能开销（约10-20%）
5. **超时设置**：默认全局事务超时60秒，可在配置中调整

## 常见问题

### Q1: Seata Server启动失败
**A**: 检查端口8091是否被占用，修改conf/application.yml中的端口

### Q2: 事务回滚失败
**A**: 检查undo_log表是否存在，数据库连接是否正常

### Q3: 分布式锁与Seata冲突
**A**: 不冲突。分布式锁解决并发问题，Seata解决一致性问题，两者配合使用

### Q4: 如何关闭Seata
**A**: 在application.yml中设置 `seata.enabled: false`，代码无需修改

## 技术栈

- **Seata版本**：1.7.0 (通过Spring Cloud Alibaba 2021.0.5.0管理)
- **Spring Boot**：2.7.18
- **Spring Cloud**：2021.0.8
- **Spring Cloud Alibaba**：2021.0.5.0
- **事务模式**：AT模式（自动补偿）

## 参考资料

- Seata官方文档：https://seata.io/zh-cn/docs/overview/what-is-seata.html
- Spring Cloud Alibaba：https://github.com/alibaba/spring-cloud-alibaba
- Seata GitHub：https://github.com/seata/seata
