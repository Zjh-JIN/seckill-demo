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
     * 执行秒杀（有 bug 的版本：直接查库+减库存，无锁，并发下会超卖）
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     * @return 结果
     */
    Map<String, Object> doSeckill(Long userId, Long goodsId);
}
