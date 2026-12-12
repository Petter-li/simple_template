package com.example.simple_template.db.vo;

import com.example.simple_template.enumeration.UserSexEnum;

import lombok.Data;

@Data
public class TpUserVO {
  private Long id;

  private String openId;

  private String nickname;

  private String photo;

  private String name;

  private UserSexEnum sex;

  private String tel;

  private String email;

  private String role;

  private Boolean root;

  private Integer deptId;

  private Byte status;

}
