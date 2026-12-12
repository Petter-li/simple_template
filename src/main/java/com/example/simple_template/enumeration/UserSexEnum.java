package com.example.simple_template.enumeration;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/* 
 * 用户性别枚举
 */
@Getter
@AllArgsConstructor
public enum UserSexEnum {

  MALE(1, "男"),
  FEMALE(2, "女");

  /* 存库 / 传参用的编码 */
  private final Integer code;

  /* 展示用的描述 */
  private final String desc;

  /*
   * 根据 code 反查枚举，找不到返回Null
   */
  public static UserSexEnum of(Integer code) {
    return Arrays.stream(values())
        .filter(e -> e.code.equals(code))
        .findFirst()
        .orElse(null);
  }
}

/*
 * public enum UserSexEnum {
 * MALE(1, "男"),
 * FEMALE(2, "女");
 * 
 * private final Integer code;
 * private final String desc;
 * 
 * // @AllArgsConstructor 生成的构造器，参数顺序 = 字段声明顺序
 * private UserSexEnum(Integer code, String desc) {
 * this.code = code;
 * this.desc = desc;
 * }
 * 
 * // @Getter 生成
 * public Integer getCode() { return code; }
 * public String getDesc() { return desc; }
 * }
 */
