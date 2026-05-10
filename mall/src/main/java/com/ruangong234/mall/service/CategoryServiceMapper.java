package com.ruangong234.mall.service;

import com.ruangong234.mall.entity.Category;

import java.util.List;

public interface CategoryServiceMapper {
    List<Category> getAllCategories(Integer page, Integer size,String  name);

    int insert(Category category);

    int updateById(Category category);

    int deleteByIds(List<Long> ids);

    List<Category> getAllCategories_1(Integer page, Integer size);

    List<Category> getAllCategories_2(Integer page, Integer size, Long parentId);
}
