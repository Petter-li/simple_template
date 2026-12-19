package com.example.simple_template.db.dto;

import com.example.simple_template.enumeration.UserSexEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserForm {

  @NotNull(message = "用户ID不可为空")
  @Schema(description = "用户ID, 必传", example = "1")
  private Long id;

  @NotBlank(message = "用户名不可为空")
  @Size(max = 50, message = "用户名长度不能超过50个字符")
  private String name;

  // @NotBlank：字符串非 null、非空串、非纯空格
  @NotBlank(message = "电话不可为空")
  // @Pattern：正则校验手机号格式
  @Pattern(regexp = "^1(3|4|5|6|7|8|9)\\d{9}$", message = "电话格式不正确")
  private String tel;

  private UserSexEnum sex;

  // 字符传数组，值为role表的id;
  @Schema(description = "角色id数组", example = "[1,2,3]")
  private String role;

  @NotNull(message = "用户状态不可为空")
  @Min(value = 0, message = "用户状态只能为0或1")
  @Max(value = 1, message = "用户状态只能为0或1")
  private Byte status;
}
