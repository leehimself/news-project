package com.news.recommend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.news.recommend.pojo.Result;
import com.news.recommend.pojo.Admin;
import com.news.recommend.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Autowired
    private AdminService adminService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(401);
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, "未登录")));
            return false;
        }

        String username = (String) request.getAttribute("username");
        Admin admin = adminService.findByUsername(username);
        if (admin == null) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(403);
            response.getWriter().write(objectMapper.writeValueAsString(Result.error(403, "无管理员权限")));
            return false;
        }

        request.setAttribute("isAdmin", true);
        return true;
    }
}