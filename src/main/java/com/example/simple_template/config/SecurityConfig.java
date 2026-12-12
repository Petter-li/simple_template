package com.example.simple_template.config;

import com.example.simple_template.config.filter.TokenAuthenticationFilter;
import com.example.simple_template.config.security.RestAccessDeniedHandler;
import com.example.simple_template.config.security.RestAuthenticationEntryPoint;

import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// @Configuration：配置类，Spring 启动时加载其中的 @Bean
@Configuration
// @EnableWebSecurity：开启 Spring Security 的 Web 安全支持，
// 引入 WebSecurityConfiguration 等配置（Spring Boot 中其实可省略，写上更直观）
@EnableWebSecurity
// 方法级安全
@EnableMethodSecurity
// @AllArgsConstructor：Lombok 注解，为所有 final 字段生成全参构造方法，
// 因此下面 final 的 TokenAuthenticationFilter 会被 Spring 用构造器注入（比 @Autowired 字段注入更推荐）
@AllArgsConstructor
public class SecurityConfig {

        private final TokenAuthenticationFilter tokenAuthenticationFilter;
        private final RestAccessDeniedHandler restAccessDeniedHandler;
        private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;

        // @Bean：把 SecurityFilterChain 注册为 Bean，替换 Spring Security 的默认过滤链，
        // 这里是整个项目鉴权规则的核心：关闭 CSRF、无状态会话、URL 白名单
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(csrf -> csrf.disable()) // Disable CSRF for stateless API
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Use
                                                                                                         // stateless
                                                                                                         // sessions
                                .authorizeHttpRequests(auth -> auth
                                                // Whitelist public endpoints
                                                .requestMatchers("/test/**",
                                                                "/doc.html",
                                                                "/favicon.ico",
                                                                "/webjars/**",
                                                                "/v3/api-docs/**",
                                                                "/v3/api-docs.yaml",
                                                                "/swagger-ui.html",
                                                                "/swagger-ui/**",
                                                                "/user/**",
                                                                "/swagger-resources/**")
                                                .permitAll()
                                                .anyRequest().authenticated() // All other requests require
                                                                              // authentication
                                )
                                .exceptionHandling(ex -> ex
                                                // 拦截用户认证失败
                                                .authenticationEntryPoint(restAuthenticationEntryPoint)
                                                // 拦截权限不够
                                                .accessDeniedHandler(restAccessDeniedHandler))
                                .addFilterBefore(tokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class); // Add
                                                                                                                         // our
                                                                                                                         // custom
                                                                                                                         // token
                                                                                                                         // filter

                return http.build();
        }
}
