package com.example.simple_template.db.dto;

import com.example.simple_template.enumeration.ModuleTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.Default;
import lombok.Data;

@Data
public class TpPermissionForm {

  @NotNull(message = "权限ID不可为空", groups = Update.class)
  @Schema(description = "权限ID, 更新时必传，新增时不传", example = "1")
  private Integer id;

  @NotBlank(message = "权限标识不可为空")
  private String permissionName;

  @NotBlank(message = "模块名称不可为空")
  private String moduleName;

  @NotNull(message = "模块类型不可为空")
  private ModuleTypeEnum moduleType;

  private Integer parentId;

  private String path;

  private Integer sort;

  private String icon;

  private String remark;

  private Byte status;

  // static nested interface / 静态嵌套接口，口语上一般叫 内部接口 或 嵌套接口
  // 校验分组：更新场景。继承 Default，使未显式分组的校验（roleName、roleType）在更新时仍然生效
  // 用法：Controller 更新接口写 @Validated(TpRoleForm.Update.class)，新增接口仍用 @Valid
  public interface Update extends Default {
  }
}
