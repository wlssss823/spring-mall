package com.ruangong234.mall.controller;

import com.ruangong234.mall.common.ResponseResult;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/api/fail")
public class FailController {


    @RequestMapping("/403")
    @ResponseBody
    public ResponseResult fail403() {
        return ResponseResult.fail(403, "无权限访问");
    }

    @RequestMapping("/noLogin")
    @ResponseBody
    public ResponseResult noLogin() {
        return ResponseResult.fail(401, "未登录");
    }
}
