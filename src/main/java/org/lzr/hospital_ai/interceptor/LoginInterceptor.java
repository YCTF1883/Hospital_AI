package org.lzr.hospital_ai.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.lzr.hospital_ai.common.Result;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 允许跨域请求
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

        // 如果是OPTIONS请求，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return true;
        }

        // 检查是否为公共接口（无需登录）
        String path = request.getRequestURI();
        if (isPublicPath(path)) {
            return true;
        }

        // 在实际应用中，这里应该验证JWT token或session
        // 由于我们使用前端存储用户信息的方式，这里简化处理
        // 实际项目中应该有后端验证token的逻辑
        return true;
    }

    // 判断是否为公共路径（无需登录）
    private boolean isPublicPath(String path) {
        return path.startsWith("/api/user/login") || 
               path.startsWith("/api/user/register") ||
               path.startsWith("/api/ai/consult") ||
               path.startsWith("/api/doctor/search") ||
               path.startsWith("/api/doctor/depts") ||
               path.startsWith("/api/notice/list") ||
               path.startsWith("/api/notice/");
    }
}