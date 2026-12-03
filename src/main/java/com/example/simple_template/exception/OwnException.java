package com.example.simple_template.exception;

import lombok.Data;

// @Data：Lombok 注解，编译期为字段生成 getter/setter、equals、hashCode、toString，
// 并生成无参构造（本例已手写有参构造，因此不会再生成无参构造）
@Data
public class OwnException extends RuntimeException{
    private String msg;
    private int code=500;


    public OwnException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public OwnException(String msg, Throwable e) {
        super(msg,e);
        this.msg = msg;
    }

    public OwnException(String msg, int code) {
        super(msg);
        this.msg = msg;
        this.code = code;
    }

    public OwnException(String msg, int code, Throwable e) {
        super(msg, e);
        this.msg = msg;
        this.code = code;
    }
}
