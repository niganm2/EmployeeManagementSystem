package com.yule.filter;

import lombok.extern.slf4j.Slf4j;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

//@WebFilter("/*") // 拦截所有请求
@Slf4j
public class DemoFilter implements Filter {

    //初始化:Web 容器启动时调用 只执行一次
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("初始化过滤器 init");
        Filter.super.init(filterConfig);
    }

    //过滤:Web 容器每次处理请求时调用
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        log.info("执行过滤 doFilter");
        //放行
        filterChain.doFilter(servletRequest, servletResponse);
    }

    //销毁:Web 容器销毁时调用 只执行一次
    @Override
    public void destroy() {
        log.info("销毁过滤器 destroy");
        Filter.super.destroy();
    }
}
