package com.ruangong234.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruangong234.mall.dao.GoodMapper;
import com.ruangong234.mall.entity.Good;
import com.ruangong234.mall.service.GoodServiceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Service
public class GoodServiceMapperImp implements GoodServiceMapper {
    @Autowired
    private GoodMapper goodMapper;

    @Override
    public boolean updateByIds_1(List<Long> ids) {
        LambdaUpdateWrapper<Good> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Good::getGoodsId, ids);
        updateWrapper.set(Good::getGoodsSellStatus, 1);
        return goodMapper.update(updateWrapper)>0;
    }
    @Override
    public boolean updateByIds_2(List<Long> ids) {
        LambdaUpdateWrapper<Good> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Good::getGoodsId, ids);
        updateWrapper.set(Good::getGoodsSellStatus, 0);
        return goodMapper.update(updateWrapper)>0;
    }


    @Override
    public boolean updateGood(Good  good) {
        good.setUpdateTime(LocalDateTime.now());
        return goodMapper.updateById(good)>0;
    }


//    @Override
//    public List<Good> getAllGoods(Integer page, Integer size) {
//        if (page == null || page < 1) {
//            page = 1;
//        }
//        if (size == null || size < 1 || size > 100) {
//            size = 10;
//        }
//        IPage<Good> pageInfo = new Page<>(page, size);
//        return goodMapper.selectPage(pageInfo, null).getRecords();
//    }

    @Override
    public List<Good> getAllGoods(Integer page, Integer size,String name,Long categoryId) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;
        }
        LambdaUpdateWrapper<Good> updateWrapper = new LambdaUpdateWrapper<>();
        if (name != null && !name.isEmpty()) {
            updateWrapper.like(Good::getGoodsName, name);
        }
        if (categoryId != null) {
            updateWrapper.eq(Good::getGoodsCategoryId, categoryId);
        }
        updateWrapper.eq(Good::getGoodsSellStatus, 1);

        IPage<Good> pageInfo = new Page<>(page, size);
        List<Good> goods = goodMapper.selectPage(pageInfo,updateWrapper ).getRecords();

        return processGoodsImages(goods);
    }
    @Override
    public List<Good> getAllGoods_1(Integer page, Integer size,String name,Long categoryId) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;
        }
        LambdaUpdateWrapper<Good> updateWrapper = new LambdaUpdateWrapper<>();
        if (name != null && !name.isEmpty()) {
            updateWrapper.like(Good::getGoodsName, name);
        }
        if (categoryId != null) {
            updateWrapper.eq(Good::getGoodsCategoryId, categoryId);
        }
        IPage<Good> pageInfo = new Page<>(page, size);
        List<Good> goods = goodMapper.selectPage(pageInfo,updateWrapper ).getRecords();

        return processGoodsImages(goods);
    }

    private List<Good> processGoodsImages(List<Good> goods) {
        goods.forEach(good -> {
        });
        return goods;
    }

    @Override
    public Good getGoodById(Long id) {
        return goodMapper.selectById(id);
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        LambdaUpdateWrapper<Good> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Good::getGoodsId, ids);
        goodMapper.delete(updateWrapper);

    }

    @Override
    public boolean addGood(Good good) {
        return goodMapper.insert(good)>0;
    }

    @Override
    public Long count(Long categoryId) {
        LambdaUpdateWrapper<Good> updateWrapper = new LambdaUpdateWrapper<>();
        if (categoryId != null){
        updateWrapper.eq(Good::getGoodsCategoryId, categoryId);
        }
       return goodMapper.selectCount(updateWrapper);
    }
    @Override
    public Long count_1(Long categoryId) {
        LambdaUpdateWrapper<Good> updateWrapper = new LambdaUpdateWrapper<>();
        if (categoryId != null){
            updateWrapper.eq(Good::getGoodsCategoryId, categoryId);
        }
        updateWrapper.eq(Good::getGoodsSellStatus, 1);
        Long l = goodMapper.selectCount(updateWrapper);
        log.info("count：{}", l);
        return l;
    }
}
