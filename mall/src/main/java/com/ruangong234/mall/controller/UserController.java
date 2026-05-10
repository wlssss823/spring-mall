package com.ruangong234.mall.controller;

import com.ruangong234.mall.common.ResponseResult;
import com.ruangong234.mall.entity.AdminUser;
import com.ruangong234.mall.service.AdminUserServiceMapper;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@Slf4j
@Controller
@RequestMapping("/user")
public class UserController {
    @Autowired
    private AdminUserServiceMapper usersServiceMapper;

    @PostMapping("/login")
    @ResponseBody
    public ResponseResult login(String userName,String phone, String password, String verifyCode, HttpSession session) {


        log.info("用户名：{}，密码：{}，手机号:{},验证码：{}", userName, password,phone, verifyCode);
        // 验证码非空校验
        if (!StringUtils.hasText(verifyCode)) {
            return ResponseResult.fail("验证码不能为空");
        }
        if (!StringUtils.hasText(userName)&&!StringUtils.hasText(phone)) {
            return ResponseResult.fail("用户名不能为空");
        }
        // 用户名/密码非空校验
        if ( !StringUtils.hasText(password)) {
            return ResponseResult.fail("密码不能为空");
        }
        // 验证码正确性校验（忽略大小写）
        String captcha = (String) session.getAttribute("captcha");
        if (!verifyCode.toLowerCase().equals(captcha)) {
            return ResponseResult.fail("验证码错误");
        }

        AdminUser User = usersServiceMapper.login(userName, phone, password);
        if (User == null) {
            return ResponseResult.fail("用户名或密码错误");
        } else {
            session.setAttribute("loginUserId", User.getAdminUserId());
            session.setAttribute("loginUserName", User.getLoginUserName());
            session.setAttribute("role", User.getRole());
            session.setAttribute("nickName", User.getNickName());
            session.setAttribute("login", "true");
            log.info("用户登录成功：{}", session.getId());
            Map<String, Object> data = new HashMap<>();
            data.put("role", User.getRole());
            data.put("loginUserName", User.getNickName());
            return ResponseResult.success(data,"登录成功"); // 补充成功提示，提升交互友好性
        }
    }
    /**
     * 注册
     */
    @PostMapping("/reg")
    @ResponseBody
    public ResponseResult register(@RequestBody AdminUser users) {
        log.info("用户注册：{}", users);
        String username = users.getLoginUserName();
        String password = users.getLoginPassword();
        String name = users.getNickName();
        String phone = users.getPhone();
        log.info("用户名：{}，密码：{}，昵称：{}，手机号:{}", username, password, name, phone);
        Boolean result = usersServiceMapper.register(username, password, name,  phone);
        if (!result) {
            return ResponseResult.fail("注册失败");
        }
        return ResponseResult.success("{}", "注册成功");
    }
    @PostMapping("/change_password")
    @ResponseBody
    public ResponseResult updatePassword(String originalPassword, String newPassword, HttpSession session) {
        if (!StringUtils.hasText(originalPassword) || !StringUtils.hasText(newPassword)) {
            return ResponseResult.fail("参数不能为空");
        }
        Long loginUserId = ( Long) session.getAttribute("loginUserId");
        if (usersServiceMapper.updatePassword(loginUserId, originalPassword, newPassword)) {
            session.removeAttribute("loginUserId");
            session.invalidate();
            return ResponseResult.success();
        } else {
            return ResponseResult.fail("修改失败");
        }
    }

    @PostMapping("/change_username")
    @ResponseBody
    public ResponseResult updateName( String nickName, HttpSession session) {
        log.info("用户名：{}，昵称：{}",  nickName);
        if ( !StringUtils.hasText(nickName)) {
            return ResponseResult.fail("参数不能为空");
        }
        Long loginUserId = ( Long) session.getAttribute("loginUserId");
        if (usersServiceMapper.updateName(loginUserId,nickName)) {
            return ResponseResult.success();
        } else
            return ResponseResult.fail("修改失败");
    }

    @GetMapping("/logout")
    @ResponseBody
    public ResponseResult logout(HttpSession session) {
        session.invalidate();
        return ResponseResult.success("", "注销成功");
    }
    @GetMapping("/isLogin")
    @ResponseBody
    public ResponseResult isLogin(HttpSession session) {
        if (session.getAttribute("login") == null) {
            return ResponseResult.fail("未登录");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("role", session.getAttribute("role"));
        data.put("loginUserName", session.getAttribute("loginUserName"));
        data.put("loginUserId", session.getAttribute("loginUserId"));
        return ResponseResult.success(data);
    }
}

