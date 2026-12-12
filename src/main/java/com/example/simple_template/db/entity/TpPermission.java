package com.example.simple_template.db.entity;

import java.io.Serializable;

import lombok.Data;

@Data
public class TpPermission implements Serializable {
  private Integer id;

  private String permissionName;

  private Integer moduleId;

  private Integer actionId;

  private String remark;

  private String creator;

  private Byte isDelete;

  private static final long serialVersionUID = 1L;
}