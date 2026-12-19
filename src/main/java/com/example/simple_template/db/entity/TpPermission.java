package com.example.simple_template.db.entity;

import java.io.Serializable;
import java.util.Date;

import com.example.simple_template.enumeration.ModuleTypeEnum;

import lombok.Data;

@Data
public class TpPermission implements Serializable {

  private Integer id;

  // 模块中文名
  private String moduleName;

  // 权限唯一标识
  private String permissionName;

  // 模块类型
  private ModuleTypeEnum moduleType;

  // 菜单路径
  private String path;

  // 父级id
  private Integer parentId;

  // 排序
  private Integer sort;

  // 图标
  private String icon;

  // 状态
  private Byte status;

  // 备注
  private String remark;

  // 创建人
  private String creator;

  // 创建时间
  private Date createTime;

  // 更新时间
  private Date updateTime;

  // 是否删除
  private Byte isDeleted;

  private static final long serialVersionUID = 1L;
}