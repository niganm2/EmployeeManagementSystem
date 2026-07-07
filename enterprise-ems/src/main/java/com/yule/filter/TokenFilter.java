package com.yule.filter;

import com.yule.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import javax.servlet.Filter;

@Slf4j
//@WebFilter("/*")
public class TokenFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        //获取请求路径
        String requestURI = request.getRequestURI(); // /api/emp/list
        // 判断是否含有/login,有就是登录请求
        if (requestURI.contains("/login")) {
            log.info("登录请求：{}", requestURI);
            filterChain.doFilter(request, response); // 放行
            return;
        }
        //获取token
        String token = request.getHeader("token");
        //判断 token是否存在,如果不存在,说明用户没有登录,返回错误信息
        if (token == null || token.isEmpty()) {
            log.info("用户未登录：{}", requestURI);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
            return;
        }
        //校验令牌
        try {
            JwtUtils.parseToken(token);
        } catch (Exception e) {
            log.info("令牌非法,响应401");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401
            return;
        }

        //放行
        log.info("执行过滤 doFilter");
        filterChain.doFilter(request, response);
    }
}
