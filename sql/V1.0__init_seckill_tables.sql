-- ============================================================
-- seckill-demo 数据库初始化脚本 v1.0
-- 第 3-4 天：项目骨架 + 最简单秒杀（单机版，故意暴露超卖 bug）
-- ============================================================

CREATE DATABASE IF NOT EXISTS seckill_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE seckill_demo;

-- ---------- 1. 秒杀商品表 ----------
DROP TABLE IF EXISTS `seckill_goods`;
CREATE TABLE `seckill_goods` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `name`        VARCHAR(100) NOT NULL                COMMENT '商品名称',
    `stock`       INT          NOT NULL DEFAULT 0      COMMENT '剩余库存',
    `price`       DECIMAL(10,2) NOT NULL DEFAULT 0.00  COMMENT '秒杀价',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀商品表';

-- ---------- 2. 秒杀订单表 ----------
DROP TABLE IF EXISTS `seckill_order`;
CREATE TABLE `seckill_order` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    `user_id`      BIGINT       NOT NULL                COMMENT '用户ID（简单用数字模拟）',
    `goods_id`     BIGINT       NOT NULL                COMMENT '商品ID',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_goods` (`user_id`, `goods_id`) COMMENT '同一用户同一商品只能下一单'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀订单表';

-- ---------- 3. 插入测试数据 ----------
INSERT INTO `seckill_goods` (`name`, `stock`, `price`) VALUES ('iPhone 16 Pro', 10, 1.00);
