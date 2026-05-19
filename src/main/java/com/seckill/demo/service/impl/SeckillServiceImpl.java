package com.seckill.demo.service.impl;

import com.seckill.demo.entity.SeckillGoods;
import com.seckill.demo.entity.SeckillOrder;
import com.seckill.demo.mapper.SeckillGoodsMapper;
import com.seckill.demo.mapper.SeckillOrderMapper;
import com.seckill.demo.service.SeckillService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class SeckillServiceImpl implements SeckillService {

    private final SeckillGoodsMapper seckillGoodsMapper;
    private final SeckillOrderMapper seckillOrderMapper;
    private final StringRedisTemplate stringRedisTemplate;

    private static final String STOCK_KEY_PREFIX = "seckill:goods:";
    private static final String STOCK_KEY_SUFFIX = ":stock";

    public SeckillServiceImpl(SeckillGoodsMapper seckillGoodsMapper,
                              SeckillOrderMapper seckillOrderMapper,
                              StringRedisTemplate stringRedisTemplate) {
        this.seckillGoodsMapper = seckillGoodsMapper;
        this.seckillOrderMapper = seckillOrderMapper;
        this.stringRedisTemplate = stringRedisTemplate;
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
    public void warmUp(Long goodsId) {
        SeckillGoods goods = seckillGoodsMapper.selectById(goodsId);
        if (goods != null) {
            String key = STOCK_KEY_PREFIX + goodsId + STOCK_KEY_SUFFIX;
            stringRedisTemplate.opsForValue().set(key, String.valueOf(goods.getStock()), 1, TimeUnit.HOURS);
        }
    }

    @Override
    public Map<String, Object> doSeckill(Long userId, Long goodsId) {
        Map<String, Object> result = new HashMap<>();

        String stockKey = STOCK_KEY_PREFIX + goodsId + STOCK_KEY_SUFFIX;

        // 1. 从 Redis 获取库存（非原子操作：先查后减，并发下仍会超卖）
        String stockStr = stringRedisTemplate.opsForValue().get(stockKey);
        if (stockStr == null) {
            // Redis 没有库存数据，尝试预热
            warmUp(goodsId);
            stockStr = stringRedisTemplate.opsForValue().get(stockKey);
        }
        if (stockStr == null) {
            result.put("code", 404);
            result.put("message", "商品不存在");
            return result;
        }

        int stock = Integer.parseInt(stockStr);
        if (stock <= 0) {
            result.put("code", 400);
            result.put("message", "库存不足");
            return result;
        }

        // 2. Redis 扣库存（非原子：get 和 decrement 之间有其他请求可能进入）
        stringRedisTemplate.opsForValue().set(stockKey, String.valueOf(stock - 1));

        // 3. 数据库扣库存（作为持久化保障）
        int rows = seckillGoodsMapper.decreaseStock(goodsId);
        if (rows == 0) {
            // DB 库存不足，回滚 Redis 库存
            stringRedisTemplate.opsForValue().set(stockKey, stockStr);
            result.put("code", 400);
            result.put("message", "库存不足");
            return result;
        }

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
