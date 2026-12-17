package com.example.simple_template.db.vo;

import java.util.List;

import com.example.simple_template.db.entity.TpPermission;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PermissionTreeVo extends TpPermission {

  private List<PermissionTreeVo> children;

}
