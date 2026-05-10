package com.ruangong234.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.dao.BannerMapper;
import com.ruangong234.mall.entity.Banner;
import com.ruangong234.mall.service.BannerServiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class BannerServiceMapperImp implements BannerServiceMapper {
    @Autowired
    private BannerMapper bannerMapper;
    @Override
    public ResponseResult getList(Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;
        }
        IPage<Banner> pageInfo = new Page<>(page, size);
        LambdaUpdateWrapper<Banner> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.orderByDesc(Banner::getSort);
        IPage<Banner> bannerIPage = bannerMapper.selectPage(pageInfo, updateWrapper);
        return ResponseResult.success(bannerIPage);
    }

    @Override
    public ResponseResult getById(Long id) {
        return ResponseResult.success(bannerMapper.selectById(id));
    }

    @Override
    public ResponseResult insert(Banner banner) {
        if (banner.getImgUrl()==null){
            return ResponseResult.fail("请上传图片");
        }
        if (banner.getBannerName()==null){
            return ResponseResult.fail("请填写名称");
        }
       banner.setStatus(1);
       banner.setIsDel(0);
       return ResponseResult.success(bannerMapper.insert(banner));
    }

    @Override
    public ResponseResult update(Banner banner) {
        banner.setUpdateTime( LocalDateTime.now());
        if (bannerMapper.updateById(banner)>0){
            return ResponseResult.success();
        }
    return ResponseResult.fail("修改失败");
}

    @Override
    public Boolean deleteByIds(Long[] ids) {
       LambdaUpdateWrapper<Banner> updateWrapper = new LambdaUpdateWrapper<>();
       updateWrapper.in(Banner::getId,ids);
       return bannerMapper.delete(updateWrapper)>0;
    }
}
