package com.example.simple_template.db.entity;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

import com.example.simple_template.enumeration.UserSexEnum;
/* 1. 什么是序列化
序列化 = 把 Java 对象转换成字节流；反序列化 = 把字节流还原成 Java 对象 */

/**
 * 用户表
 * tp_user
 */
// @Data：Lombok 组合注解 = @Getter + @Setter + @ToString + @EqualsAndHashCode +
// @RequiredArgsConstructor，
// 为实体类生成 getter/setter 等样板代码；MyBatis 映射结果时依赖 setter（也可用构造器映射）
// implements Serializable：标记接口（内部无任何方法），表示本类对象允许被序列化（对象 <-> 字节流）。
// 用于 Redis 缓存、存入 HttpSession、RPC 远程调用、消息队列等场景，
// 未实现该接口时上述操作会抛 java.io.NotSerializableException。
@Data
public class TpUser implements Serializable {
    private Long id;

    private String openId;

    private String password;

    private String nickname;

    private String photo;

    private String name;

    private UserSexEnum sex;

    private String tel;

    private String email;

    // 字符传数组，值为role表的id;
    private String role;

    private Boolean root;

    private Integer deptId;

    private Byte status;

    private Date createTime;

    private Byte isDeleted;

    // serialVersionUID：序列化版本号。反序列化时与字节流中的版本号比对，
    // 不一致会抛 InvalidClassException。显式声明可避免类结构变化（增删字段/方法）后
    // 已缓存的旧数据无法反序列化。static 字段本身不参与序列化。
    private static final long serialVersionUID = 1L;
}