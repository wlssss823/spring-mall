package com.ruangong234.mall.service;

import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.entity.Cart;
import com.ruangong234.mall.entity.CartGoodsDTO;

import java.util.List;

public interface CartServiceMapper {
    List<CartGoodsDTO> getCartList(Integer page, Integer size, Long userId);

    ResponseResult updateCart(Cart cart);

    ResponseResult deleteCart(List<Long> ids, Long userId);

    ResponseResult insertCart(Cart cart);

    ResponseResult getCartCount(Long userId);
}
