package com.example.simple_template.db.dto;

import com.example.simple_template.enumeration.UserRoleTypeEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(title = "角色查询表单")
public class TpRoleSearchForm extends PageNation {

  private String roleName;

  private String remark;

  @Schema(description = "角色类型", example = "STAFF", allowableValues = { "ROOT", "MANAGEMENT", "STAFF" })
  private UserRoleTypeEnum roleType;

}
