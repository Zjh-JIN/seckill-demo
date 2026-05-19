# CLAUDE.md — seckill-demo 项目指南

> 本文档由 Claude Code 自动生成，用于辅助后续会话理解项目全貌。

## 项目概述

这是一个**秒杀系统学习项目**，用于掌握高并发场景下的 Spring Boot 优化技术栈。

- **包名**: `com.seckill`
- **Artifact**: `seckill-demo`
- **Java**: 17（编译目标），实际运行环境 Java 25
- **框架**: Spring Boot 3.2.5

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 3.2.5 | 后端服务 |
| MyBatis-Plus | 3.5.15 | ORM |
| MySQL | - | 数据持久化 |
| Redis | - | 缓存 |
| HikariCP | 5.0.1 | 连接池（Spring Boot 默认） |
| JMeter | - | 压力测试 |

> **注意**: 未使用 Lombok，因为 Java 25 与 Lombok 1.18.32 不兼容，实体类使用手动 getter/setter。

## 项目结构

```
seckill-demo/
├── sql/                              # 数据库脚本（带版本号）
│   └── V1.0__init_seckill_tables.sql # 初始化表结构 + 测试数据
├── docs/                             # 文档目录
│   ├── 01-14天学习规划.md
│   ├── 02-项目需求文档.md
│   ├── 03-技术难点总结.md
│   ├── 04-接口文档.md
│   ├── 05-Apifox和JMeter使用指南.md
│   └── 操作日志.md
├── src/main/java/com/seckill/demo/
│   ├── SeckillDemoApplication.java       # 启动类
│   ├── controller/SeckillController.java # REST 接口
│   ├── entity/SeckillGoods.java          # 商品实体
│   ├── entity/SeckillOrder.java          # 订单实体
│   ├── mapper/SeckillGoodsMapper.java    # 商品 Mapper
│   ├── mapper/SeckillOrderMapper.java    # 订单 Mapper
│   ├── service/SeckillService.java       # 服务接口
│   └── service/impl/SeckillServiceImpl.java  # 秒杀实现（Redis 版本）
├── src/main/resources/application.yaml   # 应用配置
└── pom.xml                               # Maven 依赖
```

## 数据库

### 连接信息
- URL: `jdbc:mysql://localhost:3306/seckill_demo`
- 用户: `root` / `mysql`

### 表结构

**seckill_goods** (秒杀商品表)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 商品ID |
| name | VARCHAR(100) | 商品名称 |
| stock | INT | 剩余库存 |
| price | DECIMAL(10,2) | 秒杀价 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

**seckill_order** (秒杀订单表)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK AUTO_INCREMENT | 订单ID |
| user_id | BIGINT | 用户ID |
| goods_id | BIGINT | 商品ID |
| create_time | DATETIME | 创建时间 |
| uk_user_goods | UNIQUE(user_id, goods_id) | 防重复下单 |

### 测试数据
- iPhone 16 Pro, 库存 10, 价格 1.00

## 接口列表

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/seckill/goods` | 查询秒杀商品列表 |
| POST | `/api/seckill/warmUp?goodsId=1` | 库存预热到 Redis（Day 6+） |
| POST | `/api/seckill/do?userId=1&goodsId=1` | 执行秒杀 |

## 当前状态（Redis 缓存版本，预热拦截 + DB 兜底）

`SeckillServiceImpl.doSeckill()` 流程：

1. Redis `GET seckill:goods:{goodsId}:stock` → 2. 无数据则触发 `warmUp()` → 3. `stock <= 0` 则直接拒绝 → 4. Redis `SET stock = stock - 1`（**非原子操作**）→ 5. DB 乐观锁扣库存兜底 → 6. DB 失败则回滚 Redis → 7. 创建订单

Redis Key 格式：`seckill:goods:1:stock`，过期时间 1 小时。

**已实现**: 请求优先查 Redis 库存，减少数据库压力；DB 层乐观锁作为兜底保障。

**遗留问题**: Redis 的 `GET → SET` 两步非原子，高并发下仍可能让多个请求同时通过。Day 7 用 Lua 脚本实现 Redis 原子判断+扣减。

## Redis 配置

- Host: `localhost`
- Port: `6379`
- Password: `myRedisPass123`
- Database: `0`

当前 Redis 已接入秒杀逻辑，库存存储在 Key `seckill:goods:{goodsId}:stock` 中。后续第 7 天引入 Lua 脚本原子操作。

## 开发约定

- **不使用 Lombok**（Java 25 兼容性问题）
- 实体类使用手动 getter/setter
- 构造器注入（不使用 `@Autowired` / `@RequiredArgsConstructor`）
- SQL 脚本文件名带版本号（如 `V1.0__xxx.sql`）
- 返回格式统一：`{code, message, data}`

## 后续开发计划（按 14 天规划）

| 阶段 | 内容 | 状态 |
|------|------|------|
| Day 1-2 | 超卖原理学习 | 已完成 |
| Day 3-4 | 项目骨架 + 简单秒杀 | **已完成** |
| Day 5 | 乐观锁解决超卖 | **已完成** |
| Day 6 | 引入 Redis 缓存 | **已完成** |
| Day 7 | Lua 脚本原子扣库存 | 待开发 |
| Day 8 | 消息队列削峰 | 待开发 |
| Day 9 | 防重复下单 | 待开发 |
| Day 10 | 接口限流 | 待开发 |
| Day 11 | JMeter 压测 | 待开发 |
| Day 12 | 性能优化 | 待开发 |
| Day 13-14 | 整理文档 + 简历 | 待开发 |
