package com.example.simple_template.db.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(title = "分页查询表单")
public class PageNation {

  @NotBlank(message = "page不能为空")
  @Pattern(regexp = "^[1-9]\\d*$", message = "page必须为正整数")
  @Schema(title = "页码")
  private Integer page;

  @NotBlank(message = "pageSize不能为空")
  @Pattern(regexp = "^[1-9]\\d*$", message = "pageSize必须为正整数")
  @Max(value = 100, message = "pageSize不能大于100")
  @Schema(title = "每页条数")
  private Integer pageSize;
}
