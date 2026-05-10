package com.ruangong234.mall.controller;


import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.entity.Category;
import com.ruangong234.mall.service.CategoryServiceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/category")
public class CategoryController {
    @Autowired
    CategoryServiceMapper categoryServiceMapper;

    @GetMapping("/list")
    @ResponseBody
    public ResponseResult getCategoryList( Integer page, Integer size,String  name){
        List<Category> allCategories = categoryServiceMapper.getAllCategories(page, size, name);
        return ResponseResult.success(allCategories, "获取分类列表成功");
    }
    /**
     * 获取一级分类列表
     */
    @GetMapping("/list_1")
    @ResponseBody
    public ResponseResult getCategoryList_1( Integer page, Integer size){
        List<Category> allCategories = categoryServiceMapper.getAllCategories_1(page, size);
        return ResponseResult.success(allCategories, "获取分类列表成功");
    }
    /**
     * 获取下级分类列表
     */
    @GetMapping("/list_2")
    @ResponseBody
    public ResponseResult getCategoryList_2( Integer page, Integer size, Long categoryId){
        log.info("获取下级分类列表，参数：{}", categoryId);
        List<Category> allCategories = categoryServiceMapper.getAllCategories_2(page, size,categoryId);
        return ResponseResult.success(allCategories, "获取分类列表成功");
    }

    @PostMapping("/admin/insert")
    @ResponseBody
    public ResponseResult insertCategory(Category category){
        boolean result = categoryServiceMapper.insert(category) > 0;
        if (result){
            return ResponseResult.success(null, "添加成功");
        }
        return ResponseResult.fail("添加失败");
    }
    @PostMapping("/admin/update")
    @ResponseBody
    public ResponseResult updateCategory(Category category){
        boolean result = categoryServiceMapper.updateById(category) > 0;
        if (result){
            return ResponseResult.success(null, "修改成功");
        }
        return ResponseResult.fail("修改失败");
    }
    @PostMapping("/admin/delete")
    @ResponseBody
    public ResponseResult deleteCategory(List< Long>ids){
        boolean result = categoryServiceMapper.deleteByIds(ids) > 0;
        if (result){
            return ResponseResult.success(null, "删除成功");
        }
        return ResponseResult.fail("删除失败");
    }
}
