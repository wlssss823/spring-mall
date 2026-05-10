package com.ruangong234.mall.service;

import com.ruangong234.mall.entity.Good;

import java.util.List;

public interface GoodServiceMapper {
    boolean updateGood(Good good);
    List<Good> getAllGoods(Integer page, Integer size,String name,Long categoryId);
    Good getGoodById(Long id);
    void deleteByIds(List<Long> ids);

    boolean addGood(Good good);

    boolean updateByIds_1(List<Long> ids);
    boolean updateByIds_2(List<Long> ids);

    Long count(Long categoryId);

    List<Good> getAllGoods_1(Integer page, Integer size, String name, Long categoryId);

    Long count_1(Long categoryId);
}
