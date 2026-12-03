package com.example.simple_template.config.xss;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.util.List;

// @WebFilter：Servlet 3.0 标准注解，声明这是一个过滤器，由 Servlet 容器（Tomcat）注册执行；
// urlPatterns = "/*" 表示拦截所有请求。注意它需要启动类上的 @ServletComponentScan 才会被扫描到，
// 且此类不能通过 @Autowired 注入 Spring Bean（容器管理，非 Spring 管理）
@WebFilter(urlPatterns = "/*")
public class XssFilter implements Filter {

    // Define paths that should be excluded from XSS filtering
    private final List<String> excludeUrls = List.of(
            "/swagger-ui",
            "/v3/api-docs",
            "/webjars/",
            "/doc.html",
            "/favicon.ico"
    );

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;

        // getServletPath() 已去掉 context-path（如 /property-api），可直接与排除路径比较
        String path = request.getServletPath();
        if (path == null || path.isEmpty()) {
            String uri = request.getRequestURI();
            String contextPath = request.getContextPath();
            path = uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;
        }

        // If the request path starts with an excluded path, skip filtering
        for (String excludeUrl : excludeUrls) {
            if (path.startsWith(excludeUrl)) {
                filterChain.doFilter(request, servletResponse);
                return;
            }
        }

        // Wrap the request to filter potential XSS attacks
        XssHttpServletRequestWrapper wrapper = new XssHttpServletRequestWrapper(request);
        filterChain.doFilter(wrapper, servletResponse);
    }
}
