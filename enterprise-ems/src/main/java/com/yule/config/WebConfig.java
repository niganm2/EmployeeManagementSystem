package com.yule.config;

import com.yule.interceptor.DemoInterceptor;
import com.yule.interceptor.TokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    //注册拦截器
    @Autowired
//    private DemoInterceptor demoInterceptor;
    private TokenInterceptor tokenInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tokenInterceptor).addPathPatterns("/**")// /** 表示所有请求
                .excludePathPatterns("/login", "/ai/**"); // 排除登录接口和AI接口
    }
}
