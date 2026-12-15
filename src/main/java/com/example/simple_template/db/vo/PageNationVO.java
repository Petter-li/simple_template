package com.example.simple_template.db.vo;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(title = "分页查询结果")
public class PageNationVO<T> {
  private List<T> list;

  private Integer page;

  private Integer pageSize;

  private int total;

  private int totalPages;
}
