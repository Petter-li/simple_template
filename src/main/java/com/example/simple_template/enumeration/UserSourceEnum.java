package com.example.simple_template.enumeration;


import lombok.AllArgsConstructor;
import lombok.Getter;

// @Getter：Lombok 注解，为枚举字段生成 getter（本枚举没有字段，属于模板遗留写法）
@Getter
// @AllArgsConstructor：Lombok 注解，生成包含全部字段的构造方法；枚举中会生成 private 构造，
// 用于给枚举常量绑定字段值，例如 ROOT("根用户") 这种写法
@AllArgsConstructor
public enum UserSourceEnum {
    TEL, // 电话
    WX; // 微信
}
