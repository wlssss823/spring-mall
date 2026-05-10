package com.ruangong234.mall.controller;

import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.entity.Cart;
import com.ruangong234.mall.entity.CartGoodsDTO;
import com.ruangong234.mall.service.CartServiceMapper;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/cart")
public class CartController {
    @Autowired
    CartServiceMapper cartServiceMapper;
    @GetMapping("/list")
    @ResponseBody
    public ResponseResult getCartList(Integer page, Integer size, HttpSession  session){
        Long userId = (Long) session.getAttribute("loginUserId");
        List<CartGoodsDTO> carts = cartServiceMapper.getCartList(page, size, userId);
        return ResponseResult.success(carts);
    }
    @PostMapping("/update")
    @ResponseBody
    public ResponseResult updateCart(@RequestBody Cart cart, HttpSession session){
        log.info("修改购物车：{}", cart);
        Long userId = (Long) session.getAttribute("loginUserId");
        cart.setAdminUserId(userId);
        return cartServiceMapper.updateCart(cart);
    }
    @PostMapping("/delete")
    @ResponseBody
    public ResponseResult deleteCart(@RequestBody List<Long> ids, HttpSession session){
        Long userId = (Long) session.getAttribute("loginUserId");
        return cartServiceMapper.deleteCart(ids, userId);
    }
    @PostMapping("/insert")
    @ResponseBody
    public ResponseResult insertCart(@RequestBody Cart cart, HttpSession session){

        Long userId = (Long) session.getAttribute("loginUserId");
        log.info("修改购物车：{}", cart);
        cart.setAdminUserId(userId);
        return cartServiceMapper.insertCart(cart);
    }
    @GetMapping("/count")
    @ResponseBody
    public ResponseResult getCartCount(HttpSession session){
        Long userId = (Long) session.getAttribute("loginUserId");
        return cartServiceMapper.getCartCount(userId);
    }



}
