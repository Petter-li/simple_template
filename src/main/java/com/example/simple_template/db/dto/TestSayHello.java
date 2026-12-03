package com.example.simple_template.db.dto;


import lombok.Data;

// @Data：Lombok 注解，生成 getter/setter/toString，@RequestBody 反序列化 JSON 时需要 setter
@Data
public class TestSayHello {

    private String name;
}
