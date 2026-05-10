package com.ruangong234.mall.controller;

import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.entity.Banner;
import com.ruangong234.mall.service.BannerServiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/banner")
public class BannerController {
    @Autowired
    private BannerServiceMapper bannerServiceMapper;

    @GetMapping("/list")
    @ResponseBody
    public ResponseResult list(Integer page, Integer size) {
        return bannerServiceMapper.getList(page, size);
    }

    @GetMapping("/admin/{id}")
    @ResponseBody
    public ResponseResult getById(@PathVariable Long id) {
        return bannerServiceMapper.getById(id);
    }
    @PostMapping("/admin/insert")
    @ResponseBody
    public ResponseResult insert(@RequestBody Banner banner) {
        return bannerServiceMapper.insert(banner);
    }
    @PostMapping("/admin/update")
    @ResponseBody
    public ResponseResult update(@RequestBody Banner banner) {
        return bannerServiceMapper.update(banner);
    }
    @PostMapping("/admin/delete")
    @ResponseBody
    public ResponseResult delete(@RequestBody Long[] ids) {
       Boolean result = bannerServiceMapper.deleteByIds(ids);
       if (!result){
           return ResponseResult.fail("删除失败");
       }
       return ResponseResult.success();
    }
}
