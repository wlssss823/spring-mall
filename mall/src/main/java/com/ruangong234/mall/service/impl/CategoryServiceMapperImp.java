package com.ruangong234.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruangong234.mall.dao.CategoryMapper;
import com.ruangong234.mall.entity.Category;
import com.ruangong234.mall.service.CategoryServiceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
@Slf4j
@Service
public class CategoryServiceMapperImp implements CategoryServiceMapper {
    @Autowired
    CategoryMapper categoryMapper;

    @Override
    public int insert(Category category) {
        return categoryMapper.insert(category);
    }

    @Override
    public int updateById(Category category) {
        return categoryMapper.updateById(category);
    }

    @Override
    public int deleteByIds(List<Long> ids) {
        LambdaUpdateWrapper<Category> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Category::getCategoryId, ids);
        return categoryMapper.delete(updateWrapper);
    }

    @Override
    public List<Category> getAllCategories(Integer page, Integer size, String name) {
        if (page == null || page < 1) {
            page = 1;
        }
        size = 10;
        IPage<Category> pageInfo = new Page<>(page, size);
        LambdaUpdateWrapper<Category> updateWrapper = new LambdaUpdateWrapper<>();
        if (name != null && !name.isEmpty()){
        updateWrapper.like(Category::getCategoryName, name);
        }
        updateWrapper.orderByDesc(Category::getProductCount);
        return categoryMapper.selectPage(pageInfo, updateWrapper).getRecords();
    }

    @Override
    public List<Category> getAllCategories_1(Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;
        }
        IPage<Category> pageInfo = new Page<>(page, size);
        LambdaUpdateWrapper<Category> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Category::getParentId, 0);
        return categoryMapper.selectPage(pageInfo, updateWrapper).getRecords();
    }

    @Override
    public List<Category> getAllCategories_2(Integer page, Integer size, Long parentId) {
            page = 1;
            size = 10;

        IPage<Category> pageInfo = new Page<>(page, size);
        LambdaUpdateWrapper<Category> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Category::getParentId, parentId);
        log.info("获取下级分类列表，参数：{}", parentId);
        List<Category> allCategories = categoryMapper.selectPage(pageInfo, updateWrapper).getRecords();
        log.info("获取下级分类列表，结果：{}", allCategories);
         return allCategories;
    }


}
