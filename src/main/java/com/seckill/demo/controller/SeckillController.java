package com.seckill.demo.controller;

import com.seckill.demo.service.SeckillService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/seckill")
public class SeckillController {

    private final SeckillService seckillService;

    public SeckillController(SeckillService seckillService) {
        this.seckillService = seckillService;
    }

    /**
     * 查看秒杀商品列表
     */
    @GetMapping("/goods")
    public Map<String, Object> listGoods() {
        return seckillService.listGoods();
    }

    /**
     * 预热：将商品库存加载到 Redis
     *
     * @param goodsId 商品ID
     */
    @PostMapping("/warmUp")
    public Map<String, Object> warmUp(@RequestParam Long goodsId) {
        seckillService.warmUp(goodsId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "预热成功，商品ID: " + goodsId);
        return result;
    }

    /**
     * 执行秒杀（Redis 版本）
     *
     * @param userId  用户ID
     * @param goodsId 商品ID
     */
    @PostMapping("/do")
    public Map<String, Object> doSeckill(
            @RequestParam Long userId,
            @RequestParam Long goodsId) {
        return seckillService.doSeckill(userId, goodsId);
    }
}
