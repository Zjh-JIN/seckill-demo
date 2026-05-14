package com.seckill.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.seckill.demo.entity.SeckillGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SeckillGoodsMapper extends BaseMapper<SeckillGoods> {

    /**
     * 乐观锁扣库存：原子操作，stock > 0 时才 -1
     * @return 受影响行数，0 表示库存不足
     */
    @Update("UPDATE seckill_goods SET stock = stock - 1 WHERE id = #{goodsId} AND stock > 0")
    int decreaseStock(@Param("goodsId") Long goodsId);
}
