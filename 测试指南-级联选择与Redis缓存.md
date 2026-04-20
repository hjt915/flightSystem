# 级联选择与Redis缓存功能测试指南

## 快速测试步骤

### 1. 环境准备

#### 1.1 启动Redis
```bash
# Windows (假设Redis安装在 C:\Redis)
cd C:\Redis
redis-server.exe

# 验证Redis运行
redis-cli ping
# 应返回: PONG
```

#### 1.2 执行数据库脚本
```bash
mysql -u root -p flight_booking < add_airport_codes.sql
```

#### 1.3 启动微服务
按以下顺序启动：
1. Eureka Server (8761)
2. Gateway Server (8080)
3. Flight Service (8081)
4. Order Service (8082)
5. Price Service (8083)

---

### 2. 功能测试

#### 测试1: 省份-城市级联选择

**测试步骤：**
1. 打开浏览器访问：`http://localhost:8080/frontend/index.html`
2. 找到"航班查询"表单
3. 点击"出发省份"下拉框
4. 应该看到：北京、上海、广东、四川等省份
5. 选择"广东"
6. "出发城市"下拉框应自动加载：广州、深圳
7. 选择"广州"
8. 点击"到达省份"，选择"上海"
9. "到达城市"应自动加载：上海

**预期结果：**
- ✅ 省份列表正常显示
- ✅ 选择省份后城市自动加载
- ✅ 城市列表与省份匹配
- ✅ 无JavaScript错误

**API验证：**
```bash
# 测试获取所有位置数据
curl http://localhost:8080/api/flight/flight/locations

# 测试获取广东省的城市
curl http://localhost:8080/api/flight/flight/cities/广东

# 测试获取广州的机场
curl http://localhost:8080/api/flight/flight/airports/广州
```

---

#### 测试2: Redis缓存 - 航班查询

**测试步骤：**
1. 清空Redis缓存
   ```bash
   redis-cli
   FLUSHDB
   exit
   ```

2. 在页面执行第一次航班查询
   - 出发省份：北京
   - 出发城市：北京
   - 到达省份：上海
   - 到达城市：上海
   - 日期：明天
   - 点击"查询航班"

3. 查看Flight Service日志
   ```
   应该看到：航班查询结果已缓存：flight:query:北京_北京_上海_上海_...
   ```

4. 查看Redis缓存
   ```bash
   redis-cli
   KEYS flight:*
   # 应该看到缓存键
   ```

5. 在页面执行第二次相同条件的查询

6. 查看Flight Service日志
   ```
   应该看到：从缓存获取航班查询结果：flight:query:北京_北京_上海_上海_...
   ```

**预期结果：**
- ✅ 第一次查询写入缓存
- ✅ 第二次查询从缓存读取
- ✅ 查询结果一致
- ✅ 第二次查询速度明显更快

**性能对比：**
- 第一次查询（数据库）：100-500ms
- 第二次查询（缓存）：5-20ms

---

#### 测试3: Redis缓存 - 位置数据

**测试步骤：**
1. 清空Redis
   ```bash
   redis-cli FLUSHDB
   ```

2. 刷新页面 `http://localhost:8080/frontend/index.html`

3. 查看Flight Service日志
   ```
   应该看到：所有位置数据已缓存
   ```

4. 查看Redis
   ```bash
   redis-cli
   GET flight:locations:all
   # 应该看到JSON格式的位置数据
   ```

5. 选择"广东"省份

6. 查看日志
   ```
   应该看到：广东的城市列表已缓存
   ```

7. 再次刷新页面

8. 查看日志
   ```
   应该看到：从缓存获取所有位置数据
   ```

**预期结果：**
- ✅ 位置数据被缓存
- ✅ 刷新页面从缓存读取
- ✅ 省份城市数据分别缓存

---

### 3. 边界测试

#### 测试4: 空结果查询

**测试步骤：**
1. 出发省份：北京
2. 到达省份：云南
3. 日期：明天
4. 点击查询

**预期结果：**
- ✅ 返回空结果或无北京-云南的航班
- ✅ 不报错
- ✅ 空结果也被缓存

---

#### 测试5: 部分条件查询

**测试步骤：**
1. 只选择出发省份：北京
2. 不选择到达省份和城市
3. 日期：明天
4. 点击查询

**预期结果：**
- ✅ 返回所有从北京出发的航班
- ✅ 查询正常

---

#### 测试6: 缓存过期测试

**测试步骤：**
1. 执行一次查询
2. 手动删除缓存
   ```bash
   redis-cli
   DEL flight:query:北京_北京_上海_上海_2024-12-21__1_100
   exit
   ```
3. 再次执行相同查询

**预期结果：**
- ✅ 缓存删除后重新从数据库查询
- ✅ 查询结果重新写入缓存

---

### 4. API接口测试

使用Postman或curl测试所有新增接口：

#### 4.1 获取所有位置数据
```http
GET http://localhost:8080/api/flight/flight/locations
```

**预期响应：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "provinceName": "北京",
      "cities": [
        {
          "cityName": "北京",
          "airports": [
            {
              "airportName": "首都国际机场",
              "airportCode": "PEK"
            },
            {
              "airportName": "大兴国际机场",
              "airportCode": "PKX"
            }
          ]
        }
      ]
    }
  ]
}
```

#### 4.2 根据省份获取城市
```http
GET http://localhost:8080/api/flight/flight/cities/广东
```

**预期响应：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "cityName": "广州",
      "airports": [
        {
          "airportName": "白云国际机场",
          "airportCode": "CAN"
        }
      ]
    },
    {
      "cityName": "深圳",
      "airports": [
        {
          "airportName": "宝安国际机场",
          "airportCode": "SZX"
        }
      ]
    }
  ]
}
```

#### 4.3 根据城市获取机场
```http
GET http://localhost:8080/api/flight/flight/airports/北京
```

**预期响应：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "airportName": "首都国际机场",
      "airportCode": "PEK"
    },
    {
      "airportName": "大兴国际机场",
      "airportCode": "PKX"
    }
  ]
}
```

#### 4.4 航班查询（带省份）
```http
POST http://localhost:8080/api/flight/flight/query
Content-Type: application/json

{
  "departureProvince": "北京",
  "departureCity": "北京",
  "arrivalProvince": "上海",
  "arrivalCity": "上海",
  "flightDate": "2024-12-21",
  "current": 1,
  "size": 10
}
```

---

### 5. 性能测试

#### 测试7: 缓存命中率

**测试脚本：**
```bash
# 连续执行10次相同查询
for i in {1..10}; do
  curl -s -o /dev/null -w "%{http_code} %{time_total}\n" \
    -X POST http://localhost:8080/api/flight/flight/query \
    -H "Content-Type: application/json" \
    -d '{"departureProvince":"北京","departureCity":"北京","arrivalProvince":"上海","arrivalCity":"上海","flightDate":"2024-12-21","current":1,"size":10}'
done
```

**预期结果：**
- 第一次：时间较长（数据库查询）
- 后续9次：时间很短（缓存命中）
- 缓存命中率：90%

---

### 6. 错误处理测试

#### 测试8: 不存在的省份

```bash
curl http://localhost:8080/api/flight/flight/cities/不存在的省份
```

**预期结果：**
```json
{
  "code": 200,
  "message": "成功",
  "data": []
}
```

---

### 7. 监控检查

#### Redis监控
```bash
# 查看Redis内存使用
redis-cli INFO memory

# 查看缓存键数量
redis-cli DBSIZE

# 查看所有flight相关的键
redis-cli KEYS flight:*
```

#### 应用日志检查
查看 `flight-service` 日志，应该看到：
```
✅ 从缓存获取航班查询结果：flight:query:...
✅ 航班查询结果已缓存：flight:query:...
✅ 从缓存获取所有位置数据
✅ 所有位置数据已缓存
```

---

### 8. 测试检查清单

- [ ] Redis服务正常运行
- [ ] 数据库脚本执行成功
- [ ] 所有微服务启动成功
- [ ] 省份列表正常加载
- [ ] 省份-城市级联选择正常
- [ ] 航班查询功能正常
- [ ] 第一次查询写入缓存
- [ ] 第二次查询从缓存读取
- [ ] 位置数据缓存正常
- [ ] API接口响应正确
- [ ] 查询性能明显提升
- [ ] 无JavaScript错误
- [ ] 无后端异常

---

### 9. 常见问题排查

**问题1：级联选择不生效**
- 检查浏览器Console是否有错误
- 检查Network请求是否成功
- 确认后端服务正常运行

**问题2：Redis缓存未生效**
- 检查Redis服务是否启动
- 检查application.yml配置
- 查看应用日志是否有缓存相关输出

**问题3：查询速度慢**
- 首次查询正常（需要查数据库）
- 第二次应该很快（缓存命中）
- 如果一直慢，检查缓存是否正常工作

**问题4：数据不一致**
- 清除Redis缓存：`redis-cli FLUSHDB`
- 刷新页面重新加载

---

## 测试完成标准

✅ 所有功能测试通过  
✅ 所有边界测试通过  
✅ 性能测试达标（缓存命中率>80%）  
✅ 无严重错误  
✅ 用户体验流畅  

**预计测试时间：** 30-45分钟
