package com.ruangong234.mall.service;

import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.entity.Banner;

public interface BannerServiceMapper  {
    ResponseResult getList(Integer page, Integer size);

    ResponseResult getById(Long id);

    ResponseResult insert(Banner banner);

    ResponseResult update(Banner banner);

    Boolean deleteByIds(Long[] ids);
}
