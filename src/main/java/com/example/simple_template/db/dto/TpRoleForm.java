package com.example.simple_template.db.dto;

import com.example.simple_template.enumeration.UserRoleTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.Default;
import lombok.Data;

// @Data：Lombok 注解，生成 getter/setter/toString 等，JSON 反序列化与参数校验都依赖它
@Data
public class TpRoleForm {

  @NotNull(message = "角色ID不可为空", groups = Update.class)
  @Schema(description = "角色ID, 更新时必传，新增时不传", example = "1")
  private Integer id;

  @NotBlank(message = "角色名称不可为空")
  private String roleName;

  @Schema(description = "权限id数组，字符串格式", example = "[1,2,3]")
  private String permissions;

  private String remark;

  @NotNull(message = "角色类型不可为空")
  @Schema(description = "角色类型", example = "STAFF")
  private UserRoleTypeEnum roleType;

  private int status;

  // static nested interface / 静态嵌套接口，口语上一般叫 内部接口 或 嵌套接口
  // 校验分组：更新场景。继承 Default，使未显式分组的校验（roleName、roleType）在更新时仍然生效
  // 用法：Controller 更新接口写 @Validated(TpRoleForm.Update.class)，新增接口仍用 @Valid
  public interface Update extends Default {
  }
}
