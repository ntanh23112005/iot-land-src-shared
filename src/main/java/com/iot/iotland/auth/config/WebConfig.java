package com.iot.iotland.auth.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.iot.iotland.auth.handler.DeviceInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final DeviceInterceptor deviceInterceptor;

    @Autowired
    public WebConfig(DeviceInterceptor deviceInterceptor) {
        this.deviceInterceptor = deviceInterceptor;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:8080") // Điều chỉnh theo port của bạn
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(deviceInterceptor)
                .addPathPatterns("/**"); // áp dụng toàn site (trừ các path đã exclude trong interceptor)
    }
}
