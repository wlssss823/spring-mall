package com.ruangong234.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.dao.CartMapper;
import com.ruangong234.mall.entity.Cart;
import com.ruangong234.mall.entity.CartGoodsDTO;
import com.ruangong234.mall.service.CartServiceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class CartServiceMapperImp implements CartServiceMapper {
    @Autowired
    private CartMapper cartMapper;
    @Override
    public List<CartGoodsDTO> getCartList(Integer page, Integer size, Long adminUserId) {
        // 构造分页对象
        IPage<CartGoodsDTO> pageInfo = new Page<>(page, size);
        // 调用关联查询方法
        return cartMapper.selectCartWithGoods(pageInfo, adminUserId );
    }

    @Override
    public ResponseResult updateCart(Cart cart) {
        return cartMapper.updateById(cart) > 0 ? ResponseResult.success() : ResponseResult.fail();
    }

    @Override
    public ResponseResult deleteCart(List<Long> ids, Long adminUserId) {
        LambdaUpdateWrapper<Cart> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Cart::getId, ids);
        updateWrapper.set(Cart::getIsDeleted, 1);
        return cartMapper.update(updateWrapper) > 0 ? ResponseResult.success() : ResponseResult.fail();
    }

    @Override
    public ResponseResult insertCart(Cart cart) {
        // 判断购物车中是否存在但被删除（is_deleted为1），存在则更新数量为1
        LambdaUpdateWrapper<Cart> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Cart::getAdminUserId, cart.getAdminUserId());
        updateWrapper.eq(Cart::getGoodsId, cart.getGoodsId());
        updateWrapper.eq(Cart::getIsDeleted, 1);
        if (cartMapper.selectCount(updateWrapper)> 0) {
            updateWrapper.set(Cart::getGoodsNum, 1);
            updateWrapper.set(Cart::getCreatedAt,LocalDateTime.now() );
            updateWrapper.set(Cart::getUpdatedAt,LocalDateTime.now() );
            updateWrapper.set(Cart::getIsDeleted, 0);
            return cartMapper.update(updateWrapper) > 0 ? ResponseResult.success() : ResponseResult.fail();
        }
        // 判断购物车中存在,存在则数量加1
        LambdaUpdateWrapper<Cart> updateWrapper1 = new LambdaUpdateWrapper<>();
        updateWrapper1.eq(Cart::getAdminUserId, cart.getAdminUserId());
        updateWrapper1.eq(Cart::getGoodsId, cart.getGoodsId());
        updateWrapper1.eq(Cart::getIsDeleted, 0);
        if (cartMapper.selectCount(updateWrapper1)> 0) {
            updateWrapper1.set(Cart::getUpdatedAt,LocalDateTime.now() );
            updateWrapper1.setSql("goods_num = goods_num + 1");
            return cartMapper.update(updateWrapper1) > 0 ? ResponseResult.success() : ResponseResult.fail();
        }
        // 不存在则插入
        cart.setIsDeleted(0);
        cart.setCreatedAt(LocalDateTime.now());
        cart.setUpdatedAt(LocalDateTime.now());
        return cartMapper.insert(cart) > 0 ? ResponseResult.success() : ResponseResult.fail();
    }

    @Override
    public ResponseResult getCartCount(Long userId) {
        LambdaUpdateWrapper<Cart> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Cart::getAdminUserId, userId);
        updateWrapper.eq(Cart::getIsDeleted, 0);
        return ResponseResult.success(cartMapper.selectCount(updateWrapper));
    }
}
