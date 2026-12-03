package com.example.simple_template.db.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// @Data：Lombok 注解，生成 getter/setter/toString，供 JSON 反序列化与校验使用
@Data
public class LoginWithWXForm {

    // @NotBlank：字符串不能为 null、不能是空串或纯空格
    @NotBlank(message = "openId不可为空")
    private String openId;

    @NotBlank(message = "telCode不可为空")
    private String telCode;
}
