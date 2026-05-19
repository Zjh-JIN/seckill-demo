package com.seckill.demo.service;

import com.seckill.demo.entity.SeckillGoods;
import com.seckill.demo.entity.SeckillOrder;

import java.util.Map;

public interface SeckillService {

    /**
     * 查询秒杀商品列表
     */
    Map<String, Object> listGoods();

    /**
     * 预热：将数据库库存同步到 Redis
     */
    void warmUp(Long goodsId);

    /**
     * 执行秒杀（Redis 版本，非原子操作，并发下仍可能超卖）
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 结果
     */
    Map<String, Object> doSeckill(Long userId, Long goodsId);
}
