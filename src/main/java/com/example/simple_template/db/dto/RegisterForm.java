package com.example.simple_template.db.dto;

import com.example.simple_template.enumeration.UserSourceEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// @Data：Lombok 注解，生成 getter/setter/toString 等
@Data
public class RegisterForm {

    // @NotNull：只校验不为 null（枚举、包装类型、对象用它；空串不会拦），与 @NotBlank 的区别是它不管内容是否为空串
    @NotNull(message = "用户来源不可为空")
    private UserSourceEnum userSource;

    // @NotBlank：字符串非 null、非空串、非纯空格（提示语文案有误，实际校验的是手机号）
    @NotBlank(message = "验证码不可为空")
    // @Pattern：正则校验手机号格式
    @Pattern(regexp = "^1(3|4|5|6|7|8|9)\\d{9}$", message = "电话格式不正确")
    private String tel;
}
