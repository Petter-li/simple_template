package com.example.simple_template.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// @Configuration：声明这是一个配置类（本质是 @Component），Spring 启动时会解析它里面的 @Bean 方法
@Configuration
public class Knife4jConfig implements WebMvcConfigurer {

    // @Bean：把方法返回值（OpenAPI 对象）注册为 Spring Bean，
    // springdoc 会读取该 Bean 来生成 /v3/api-docs 的文档元信息；
    // 方法名即为默认 Bean 名称，可写 @Bean("xxx") 自定义
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Simple Template API")
                        .version("1.0")
                        .description("API documentation for the Simple Template project"))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components().addSecuritySchemes("Bearer Authentication", createAPIKeyScheme()));
    }

    private SecurityScheme createAPIKeyScheme() {
        return new SecurityScheme().type(SecurityScheme.Type.HTTP)
                .bearerFormat("JWT")
                .scheme("bearer");
    }
}
