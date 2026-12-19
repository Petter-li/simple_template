package com.example.simple_template.db.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

// @Data：Lombok 注解，生成 getter/setter/toString 等，JSON 反序列化与参数校验都依赖它
@Data
public class LoginWithTelForm {

    // @NotBlank：校验字符串不能为 null、不能为空串、不能只含空格
    // message：校验失败时的提示语，会被全局异常处理 ExceptionAdvice 取出返回
    @NotBlank(message = "电话不可为空")
    // @Pattern：正则校验，regexp 为匹配规则（这里是大陆手机号），不匹配则报 message
    @Pattern(regexp = "^1(3|4|5|6|7|8|9)\\d{9}$", message = "电话格式不正确")
    private String tel;

    @NotBlank(message = "密码不可为空")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-zA-Z])[a-zA-Z0-9]{8,20}$", message = "密码由8-20位数字和字母组成")
    private String password;
}
