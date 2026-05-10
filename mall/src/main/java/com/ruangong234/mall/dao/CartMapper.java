package com.ruangong234.mall.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruangong234.mall.entity.Cart;
import com.ruangong234.mall.entity.CartGoodsDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {
    List<CartGoodsDTO> selectCartWithGoods(IPage<CartGoodsDTO> page,
                                           @Param("adminUserId") Long adminUserId);
}
