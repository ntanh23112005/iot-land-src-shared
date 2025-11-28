package com.iot.iotland.auth.handler;

import java.util.regex.Pattern;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class DeviceInterceptor implements HandlerInterceptor {

    // Compile sẵn regex để tránh compile lại mỗi request
    private static final Pattern MOBILE_PATTERN = Pattern.compile(
            "Mobile|Android|iPhone|iPad|Tablet|Windows Phone",
            Pattern.CASE_INSENSITIVE
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        String path = request.getRequestURI();
        String userAgent = request.getHeader("User-Agent");

        // 🔹 Bỏ qua API, static, health check
        if (path.startsWith("/api") || path.startsWith("/static") ||
            path.startsWith("/assets") || path.startsWith("/actuator") ||
            path.equals("/only-desktop")) {
            return true;
        }

        if (userAgent != null && MOBILE_PATTERN.matcher(userAgent).find()) {
            // Log nhẹ để theo dõi tần suất
            System.out.println("[DeviceInterceptor] Blocked mobile UA: " + userAgent);

            response.sendRedirect("/only-desktop");
            return false; // Dừng toàn bộ xử lý (không chạy controller / template)
        }

        return true; // Cho phép tiếp tục
    }
}
