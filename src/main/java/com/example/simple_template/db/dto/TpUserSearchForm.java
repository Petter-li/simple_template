package com.example.simple_template.db.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(title = "角色查询表单")
public class TpUserSearchForm extends PageNation {

  private String name;

  private String tel;
}
