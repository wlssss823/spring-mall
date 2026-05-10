package com.ruangong234.mall.Interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import static com.ruangong234.mall.entity.AdminUser.Role.ADMIN;

@Component
public class AdminInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        System.out.println("进入拦截器AdminInterceptor");
        System.out.println(request.getSession().getAttribute("login"));
        System.out.println(request.getSession().getAttribute("role"));
        if (!(request.getSession().getAttribute("role") == ADMIN)) {
            response.sendRedirect(request.getContextPath() + "/api/fail/403");
            System.out.println("权限不足");
            System.out.println("拦截路径" + request.getRequestURI());
            return false;
        } else {
            System.out.println("欢迎管理员：" + request.getSession().getAttribute("loginUserName"));
            System.out.println("放行路径" + request.getRequestURI());
            return true;
        }
    }
}
