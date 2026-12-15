package com.example.simple_template.common.util;

import org.apache.http.HttpStatus;

import lombok.Data;

/**
 * 统一响应封装：{code, msg, data}
 */
@Data
public class R<T> {

  private int code;

  private String msg;

  private T data;

  private R(int code, String msg, T data) {
    this.code = code;
    this.msg = msg;
    this.data = data;
  }

  public static <T> R<T> ok(T data) {
    return new R<>(HttpStatus.SC_OK, "success", data);
  }

  public static R<Void> ok() {
    return new R<>(HttpStatus.SC_OK, "Success", null);
  }

  public static <T> R<T> error(int code, String msg) {
    return new R<>(code, msg, null);
  }

  public static <T> R<T> error(String msg) {
    return error(HttpStatus.SC_INTERNAL_SERVER_ERROR, msg);
  }

  public static <T> R<T> error() {
    return error("未知异常，请联系管理员");
  }
}
