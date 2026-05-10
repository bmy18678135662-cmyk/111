package com.shanzhu.book.config;

import com.shanzhu.book.interceptor.PermissionInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Bean
    public PermissionInterceptor permissionInterceptor() {
        return new PermissionInterceptor();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor())
                .addPathPatterns("/risk/**", "/credit/**")
                .excludePathPatterns("/risk/review/list", "/risk/review/*", "/risk/ledger/list", "/risk/alert/list", "/risk/alert/*", "/risk/writeoff/list", "/risk/order/*", "/risk/reassess",
                        "/credit/order/list", "/credit/order/*", "/credit/material/list");
    }
}