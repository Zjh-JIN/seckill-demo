package com.seckill.demo.controller;

import com.seckill.demo.service.SeckillService;
import org.springframework.web.bind.annotation.*;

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
     * 执行秒杀（有 bug 版本）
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
