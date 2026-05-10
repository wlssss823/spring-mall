package com.ruangong234.mall.controller;


import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.entity.Good;
import com.ruangong234.mall.service.GoodServiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/product")
public class GoodController {
    @Autowired
    private GoodServiceMapper goodServiceMapper;
    @GetMapping("/list")
    @ResponseBody
    public ResponseResult getGoods(Integer page , Integer  size,String name,Long categoryId){
        List<Good> data = goodServiceMapper.getAllGoods( page, size, name,categoryId);
        return ResponseResult.success(data, "获取商品列表成功");
    }
    @GetMapping("/admin/list_1")
    @ResponseBody
    public ResponseResult getGoods_1(Integer page , Integer  size,String name,Long categoryId){
        List<Good> data = goodServiceMapper.getAllGoods_1( page, size, name,categoryId);
        return ResponseResult.success(data, "获取商品列表成功");
    }


    @GetMapping("{id}")
    @ResponseBody
    public ResponseResult getUserById(@PathVariable Long id){
        Good data = goodServiceMapper.getGoodById(id);
        return ResponseResult.success(data, "获取商品成功");
    }


    @PostMapping("/admin/update")
    @ResponseBody
    public ResponseResult updateUser(@RequestBody Good good){
        if (goodServiceMapper.updateGood(good)) {
            return ResponseResult.success();
        } else
            return ResponseResult.fail("修改失败");
    }
    /**
     * 批量上架
     */
    @PostMapping("/admin/updateByIds_1")
    @ResponseBody
    public ResponseResult updateByIds(@RequestBody List<Long> ids){
        if (goodServiceMapper.updateByIds_1(ids)){
            return ResponseResult.success();
        }
        return ResponseResult.fail();
    }
    /**
     * 批量下架
     */
    @PostMapping("/admin/updateByIds_2")
    @ResponseBody
    public ResponseResult updateByIds_2(@RequestBody List<Long> ids){
        if (goodServiceMapper.updateByIds_2(ids)){
            return ResponseResult.success();
        }
        return ResponseResult.fail();
    }


    @PostMapping("/admin/delete")
    @ResponseBody
    public ResponseResult deleteUser(@RequestBody List<Long> ids){
        goodServiceMapper.deleteByIds(ids);

        return ResponseResult.success();
    }
    @PostMapping("/admin/insert")
    @ResponseBody
    public ResponseResult addUser(@RequestBody Good good){
        if (goodServiceMapper.addGood(good)) {
            return ResponseResult.success();
        } else
            return ResponseResult.fail("添加失败");
    }
    @GetMapping("/admin/count")
    @ResponseBody
    public ResponseResult count(Long categoryId){
        Long count = goodServiceMapper.count(categoryId);
        return ResponseResult.success(count);
    }
    @GetMapping("/count")
    @ResponseBody
    public ResponseResult count_1(Long categoryId){
        Long count = goodServiceMapper.count_1(categoryId);
        return ResponseResult.success(count);
    }

}
