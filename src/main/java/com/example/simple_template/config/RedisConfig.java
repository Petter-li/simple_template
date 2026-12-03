package com.example.simple_template.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

// @Configuration：配置类，里面的 @Bean 方法会在启动时被调用并注册到 IOC 容器
@Configuration
public class RedisConfig {

    // @Bean：自定义 RedisTemplate Bean（覆盖 Spring Boot 的默认实现），
    // 方法参数 RedisConnectionFactory 由 Spring 自动注入（构造器注入思想的体现）；
    // 这里把 key/value 序列化器都改成 StringRedisSerializer，避免默认 JDK 序列化在 redis-cli 里看到乱码
    @Bean
    public RedisTemplate<String, String> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, String> template = new RedisTemplate<>();
        template.setConnectionFactory(factory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new StringRedisSerializer());
        template.afterPropertiesSet();
        return template;
    }
}
