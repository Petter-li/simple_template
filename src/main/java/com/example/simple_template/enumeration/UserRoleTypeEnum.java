package com.example.simple_template.enumeration;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum UserRoleTypeEnum {

  ROOT("ROOT", "管理员"),
  MANAGEMENT("MANAGEMENT", "管理员"),
  STAFF("STAFF", "员工");

  private final String code;
  private final String desc;

  public static UserRoleTypeEnum of(String code) {
    return Arrays.stream(values())
        .filter(e -> e.code.equals(code))
        .findFirst()
        .orElse(null);
  }

}
