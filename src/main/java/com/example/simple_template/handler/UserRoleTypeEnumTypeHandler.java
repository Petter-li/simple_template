package com.example.simple_template.handler;

import com.example.simple_template.enumeration.UserRoleTypeEnum;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*
 * UserRoleTypeEnum <-> 数据库 role_type 列（enum('ROOT','MANAGEMENT','STAFF')）的转换器
 *
 * 按枚举的 code 字段读写，不依赖 enum.name()；后续若 code 与枚举名不一致也能正确映射。
 */
@MappedTypes(UserRoleTypeEnum.class)
public class UserRoleTypeEnumTypeHandler extends BaseTypeHandler<UserRoleTypeEnum> {

  // 写库：枚举 -> code 字符串
  @Override
  public void setNonNullParameter(PreparedStatement ps, int i, UserRoleTypeEnum parameter, JdbcType jdbcType)
      throws SQLException {
    ps.setString(i, parameter.getCode());
  }

  @Override
  public UserRoleTypeEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
    return parse(rs.getString(columnName));
  }

  @Override
  public UserRoleTypeEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
    return parse(rs.getString(columnIndex));
  }

  @Override
  public UserRoleTypeEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
    return parse(cs.getString(columnIndex));
  }

  // 读库：code 字符串 -> 枚举；NULL、空串或非法值返回 null，避免 of() 抛 IllegalArgumentException
  private UserRoleTypeEnum parse(String value) {
    if (value == null || value.isBlank()) {
      return null;
    }
    try {
      return UserRoleTypeEnum.of(value);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
