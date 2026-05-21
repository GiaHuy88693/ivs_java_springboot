package com.example.demo.config;

import com.example.demo.security.PermissionInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final PermissionInterceptor permissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor)
                // Áp dụng cho tất cả API
                .addPathPatterns("/api/**")
                // Bỏ qua login/register — không cần token
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register");
    }
}