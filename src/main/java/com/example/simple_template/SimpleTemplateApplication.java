package com.example.simple_template;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.mybatis.spring.annotation.MapperScan;

// @SpringBootApplication：Spring Boot 的核心组合注解，等价于
//   @SpringBootConfiguration（声明为配置类） + @EnableAutoConfiguration（开启自动装配，按依赖自动配置数据源、Web、Redis 等）
//   + @ComponentScan（扫描当前包及其子包下 @Component/@Service/@Controller 等注解，注册为 Bean）
@SpringBootApplication
// @MapperScan：MyBatis 提供的注解，扫描指定包下的 Mapper 接口，
// 为每个接口生成动态代理实现并注册成 Bean，接口上就不必再写 @Mapper
@MapperScan("com.example.simple_template.db.dao")
// @ServletComponentScan：让 Spring Boot 扫描 Servlet 3.0 的 @WebFilter/@WebServlet/@WebListener，
// 把它们注册到内嵌 Servlet 容器（Tomcat）中；不写这个注解，@WebFilter 声明的过滤器不会生效
@ServletComponentScan("com.example.simple_template.config.xss")
public class SimpleTemplateApplication {

    public static void main(String[] args) {
        SpringApplication.run(SimpleTemplateApplication.class, args);
    }

}
