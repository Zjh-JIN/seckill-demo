# Apifox & JMeter 使用指南

> 适用于第 3-4 天：项目骨架 + 最简单的秒杀系统

---

## 一、Apifox 接口调试

### 1. 安装与新建项目

1. 下载并安装 Apifox：https://apifox.com
2. 打开 Apifox → **新建项目** → 选择「个人项目」→ 填写项目名称（如 `seckill-demo`）

### 2. 导入接口（手动新建）

#### 接口 1：查询秒杀商品列表

| 字段     | 值                         |
| -------- | -------------------------- |
| 请求方式 | `GET`                      |
| 请求路径 | `http://localhost:8080/api/seckill/goods` |

**响应示例：**
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "name": "iPhone 16 Pro",
      "stock": 10,
      "price": 1.00,
      "createTime": "2026-04-28T10:00:00",
      "updateTime": "2026-04-28T10:00:00"
    }
  ]
}
```

#### 接口 2：执行秒杀（下单）

| 字段     | 值                         |
| -------- | -------------------------- |
| 请求方式 | `POST`                     |
| 请求路径 | `http://localhost:8080/api/seckill/do` |
| Query 参数 | `userId=1&goodsId=1` |

**响应示例：**
```json
{
  "code": 200,
  "message": "秒杀成功",
  "orderId": 1
}
```

### 3. Apifox 操作步骤

1. 点击左侧 **「新建」** → 选择对应请求方法 → 填写 URL
2. 对于 POST 接口，在 **Query** 标签页添加 `userId` 和 `goodsId` 参数
3. 点击 **「发送」** 查看返回结果
4. 可在 **「文档」** 中查看自动生成接口文档

### 4. 快速验证

先调用 GET `/api/seckill/goods` 确认数据已初始化，再用 POST `/api/seckill/do` 下单。多次调用 POST 接口，观察库存逐渐减少。

---

## 二、JMeter 压力测试

### 1. 安装

1. 下载 JMeter：https://jmeter.apache.org/download_jmeter.cgi（下载 Binary 版本）
2. 解压后进入 `bin/` 目录，双击 `jmeter.bat`（Windows）启动

### 2. 创建测试计划

#### 步骤 1：添加线程组

1. 右键 **Test Plan** → **添加** → **Threads (Users)** → **线程组**
2. 配置参数：

| 参数          | 建议值   | 说明                |
| ------------- | -------- | ------------------- |
| 线程数        | 100      | 模拟并发用户数       |
| Ramp-Up 时间  | 1        | 1 秒内全部启动       |
| 循环次数      | 10       | 每个用户请求 10 次   |

> 上述配置 = 100 用户 × 10 次 = 1000 次请求，用于验证超卖 bug。

#### 步骤 2：添加 HTTP 请求

1. 右键 **线程组** → **添加** → **Sampler** → **HTTP 请求**
2. 配置：

| 字段       | 值                      |
| ---------- | ----------------------- |
| 协议       | `http`                  |
| 服务器名称 | `localhost`             |
| 端口号     | `8080`                  |
| 请求方法   | `POST`                  |
| 路径       | `/api/seckill/do`       |

3. 在 **Parameters** 标签页添加：

| 名称   | 值                  | 说明                |
| ------ | ------------------- | ------------------- |
| userId | `${__Random(1,100)}`| 随机用户 ID（1-100） |
| goodsId| `1`                 | 固定商品 ID          |

#### 步骤 3：添加监听器

右键 **线程组** → **添加** → **监听器** → 选择：

- **察看结果树**：查看每次请求详情
- **聚合报告**：查看 QPS、平均响应时间、成功率等汇总数据
- **用表格察看结果**：表格形式的请求结果

### 3. 执行测试

1. 确保 Spring Boot 服务已启动（`mvn spring-boot:run`）
2. 确保 MySQL 已有测试数据（执行 `sql/V1.0__init_seckill_tables.sql`）
3. 点击 JMeter 工具栏 **绿色启动按钮**
4. 观察 **聚合报告** 中的结果

### 4. 预期结果（有 bug 版本，Day 3-4）

库存只有 10 个，但 100 线程并发下：

- 实际卖出订单数量 > 10（超卖）
- 数据库库存可能变为负数

这就是第 5 天需要修复的问题。

### 5. 预期结果（乐观锁版本，Day 5+）

第 5 天后使用乐观锁方案，同样 100 线程并发下：

- 实际卖出订单数量 = 10（不超卖）
- 数据库库存 = 0

**验证步骤**:
```sql
-- 重置数据
UPDATE seckill_goods SET stock = 10 WHERE id = 1;
DELETE FROM seckill_order;

-- JMeter 压测后检查
SELECT COUNT(*) FROM seckill_order;  -- 应为 10
SELECT stock FROM seckill_goods WHERE id = 1;  -- 应为 0
```

### 6. 常用 JMeter 调优参数

| 场景          | 线程数 | Ramp-Up | 循环次数 | 说明           |
| ------------- | ------ | ------- | -------- | -------------- |
| 功能验证      | 10     | 1       | 1        | 基本连通性测试 |
| 超卖复现      | 100    | 1       | 10       | 验证超卖 bug   |
| 性能基线      | 500    | 5       | 20       | 初步性能数据   |

---

## 三、快速启动 checklist

```bash
# 1. 确保 MySQL 运行中，执行 SQL 初始化脚本
mysql -u root -p < sql/V1.0__init_seckill_tables.sql

# 2. 确保 Redis 运行中
redis-cli -a myRedisPass123 ping

# 3. 启动 Spring Boot 服务
mvn spring-boot:run

# 4. 验证接口
curl http://localhost:8080/api/seckill/goods
curl -X POST "http://localhost:8080/api/seckill/do?userId=1&goodsId=1"

# 5. 用 JMeter 压测验证超卖
```
