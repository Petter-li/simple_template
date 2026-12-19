package com.example.simple_template.db.entity;

import java.io.Serializable;
import java.util.Date;

import com.example.simple_template.enumeration.UserRoleTypeEnum;

import lombok.Data;

/* 
 * 角色表
 */
// @Data：Lombok 组合注解 = @Getter + @Setter + @ToString + @EqualsAndHashCode + @RequiredArgsConstructor，
// @EqualsAndHashCode 的职责就是自动生成 equals 和 hashCode 方法
// 为实体类生成 getter/setter 等样板代码；MyBatis 映射结果时依赖 setter（也可用构造器映射）
@Data
public class TpRole implements Serializable {
  private Integer id;

  private String roleName;

  // 权限字符串数组，值为TpPermission表的id
  private String permissions;

  private String remark;

  private UserRoleTypeEnum roleType;

  private Date createTime;

  private Date updateTime;

  private String creator;

  private Byte status;

  private Byte isDeleted;

  private static final long serialVersionUID = 1L;
}
