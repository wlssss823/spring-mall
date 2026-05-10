package com.ruangong234.mall.controller;

import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.entity.AdminUser;
import com.ruangong234.mall.service.AdminUserServiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/user/admin")
public class AdminController {
    @Autowired
    private AdminUserServiceMapper usersServiceMapper;
    @GetMapping("/list")
    @ResponseBody
    public ResponseResult getUser(Integer page , Integer  size){
        List<AdminUser> data = usersServiceMapper.getAllUsers( page, size);
        for (AdminUser user : data){
            user.setLoginPassword(null);
        }

        return ResponseResult.success(data, "获取用户列表成功");
    }

    @GetMapping("{id}")
    @ResponseBody
    public ResponseResult getUserById(@PathVariable Long id){
        AdminUser data = usersServiceMapper.getUserById(id);
        return ResponseResult.success(data, "获取用户成功");
    }

    @PostMapping("/update")
    @ResponseBody
    public ResponseResult updateUser(@RequestBody AdminUser user){
        Long loginUserId = user.getAdminUserId();
        if (usersServiceMapper.update(user)) {
            return ResponseResult.success();
        } else
            return ResponseResult.fail("修改失败");
    }

    @PostMapping("/delete")
    @ResponseBody
    public ResponseResult deleteUser(@RequestBody List<Long> ids){
        usersServiceMapper.deleteByIds(ids);

        return ResponseResult.success();
    }

}
