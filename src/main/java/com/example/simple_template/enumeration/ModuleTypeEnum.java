package com.example.simple_template.enumeration;

import java.util.Arrays;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ModuleTypeEnum {

  MENU("MENU", "菜单"),
  BUTTON("BUTTON", "按钮"),
  OPERATION("OPERATION", "操作");

  private final String code;
  private final String desc;

  // 序列化时，告诉 Jackson 用这个方法的返回值作为 JSON 中的值，而不是枚举的名字
  @JsonValue
  public String getCode() {
    return code;
  }

  // 反序列化时，告诉 Jackson 用这个静态方法来把 JSON 里的字符串转成枚举对象
  @JsonCreator
  public static ModuleTypeEnum of(String code) {
    if (code == null || code.isBlank()) {
      return null;
    }
    return Arrays.stream(values())
        .filter(e -> e.code.equals(code))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("未知的模块类型: " + code));
  }
}
