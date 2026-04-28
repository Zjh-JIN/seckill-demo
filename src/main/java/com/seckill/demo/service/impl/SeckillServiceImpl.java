package com.seckill.demo.service.impl;

import com.seckill.demo.entity.SeckillGoods;
import com.seckill.demo.entity.SeckillOrder;
import com.seckill.demo.mapper.SeckillGoodsMapper;
import com.seckill.demo.mapper.SeckillOrderMapper;
import com.seckill.demo.service.SeckillService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SeckillServiceImpl implements SeckillService {

    private final SeckillGoodsMapper seckillGoodsMapper;
    private final SeckillOrderMapper seckillOrderMapper;

    public SeckillServiceImpl(SeckillGoodsMapper seckillGoodsMapper, SeckillOrderMapper seckillOrderMapper) {
        this.seckillGoodsMapper = seckillGoodsMapper;
        this.seckillOrderMapper = seckillOrderMapper;
    }

    @Override
    public Map<String, Object> listGoods() {
        Map<String, Object> result = new HashMap<>();
        List<SeckillGoods> goods = seckillGoodsMapper.selectList(null);
        result.put("code", 200);
        result.put("data", goods);
        return result;
    }

    @Override
    public Map<String, Object> doSeckill(Long userId, Long goodsId) {
        Map<String, Object> result = new HashMap<>();

        // 1. 查询商品
        SeckillGoods goods = seckillGoodsMapper.selectById(goodsId);
        if (goods == null) {
            result.put("code", 404);
            result.put("message", "商品不存在");
            return result;
        }

        // 2. 判断库存（有 bug：先查后减，非原子操作，高并发下会超卖）
        if (goods.getStock() <= 0) {
            result.put("code", 400);
            result.put("message", "库存不足");
            return result;
        }

        // 3. 扣库存（直接减，无锁保护）
        goods.setStock(goods.getStock() - 1);
        seckillGoodsMapper.updateById(goods);

        // 4. 创建订单
        SeckillOrder order = new SeckillOrder();
        order.setUserId(userId);
        order.setGoodsId(goodsId);
        seckillOrderMapper.insert(order);

        result.put("code", 200);
        result.put("message", "秒杀成功");
        result.put("orderId", order.getId());
        return result;
    }
}
