package com.example.SmartCommunity.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.stp.StpUtil;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    private static final List<String> PUBLIC_API_PATHS = List.of(
            "/api/ai-assistant/receive-fire-response");

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // CORS preflight does not carry a login token. It must be
                    // allowed through so the browser can send the real request.
                    if (!"OPTIONS".equalsIgnoreCase(SaHolder.getRequest().getMethod())) {
                        StpUtil.checkLogin();
                    }
                }))
                .addPathPatterns("/api/**", "/User/**", "/anomaly/**")
                .excludePathPatterns(PUBLIC_API_PATHS)
                .excludePathPatterns("/User/login", "/User/register");
    }
}
