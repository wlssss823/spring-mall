package com.ruangong234.mall.Interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class  LoginInterceptor implements HandlerInterceptor {
    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        System.out.println("进入拦截器LoginInterceptor");
        System.out.println(request.getSession().getAttribute("login"));
        System.out.println(request.getSession().getAttribute("role"));
        if (!(request.getSession().getAttribute("login") =="true")) {
            System.out.println("未登录，拦截成功...");
            System.out.println("拦截路径"+request.getRequestURI());
            return false;
        } else {
            System.out.println("已登录，放行...");
            System.out.println("放行路径"+request.getRequestURI());
            System.out.println("当前用户："+request.getSession().getAttribute("loginUserName"));
            return true;
        }
    }
}