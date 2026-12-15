package com.example.simple_template.db.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// @Data：Lombok 注解，生成 getter/setter/toString 等
@Data
public class RegisterForm {

    @NotBlank(message = "用户名不可为空")
    @Max(value = 50, message = "用户名长度不能超过50个字符")
    private String name;

    // @NotBlank：字符串非 null、非空串、非纯空格
    @NotBlank(message = "电话不可为空")
    // @Pattern：正则校验手机号格式
    @Pattern(regexp = "^1(3|4|5|6|7|8|9)\\d{9}$", message = "电话格式不正确")
    private String tel;

    @NotBlank(message = "密码不可为空")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-zA-Z])[a-zA-Z0-9]{8,20}$", message = "密码由8-20位数字和字母组成")
    private String password;

    private String captcha;
}
