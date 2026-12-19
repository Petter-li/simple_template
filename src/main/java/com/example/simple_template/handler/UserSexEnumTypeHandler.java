package com.example.simple_template.handler;

import com.example.simple_template.enumeration.UserSexEnum;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*
 * UserSexEnum <-> 数据库 sex 列（enum('1','2')）的转换器
 *
 * MyBatis 默认对枚举使用 EnumTypeHandler，会写 name()（"MALE"/"FEMALE"），
 * 与库里的 enum('1','2') 对不上；此类改为按枚举的 code 字段（1/2）读写。
 *
 * @MappedTypes：声明该 TypeHandler 负责处理 UserSexEnum；
 * 不标 @MappedJdbcTypes 表示对任意 JDBC 类型都生效（MySQL 的 enum 列会以 CHAR/VARCHAR 返回）。
 */
@MappedTypes(UserSexEnum.class)
public class UserSexEnumTypeHandler extends BaseTypeHandler<UserSexEnum> {

  // 写库：枚举 -> code 字符串，结果 '1' / '2'，与库表 enum('1','2') 匹配
  @Override
  public void setNonNullParameter(PreparedStatement ps, int i, UserSexEnum parameter, JdbcType jdbcType)
      throws SQLException {
    ps.setString(i, String.valueOf(parameter.getCode()));
  }

  @Override
  public UserSexEnum getNullableResult(ResultSet rs, String columnName) throws SQLException {
    return parse(rs.getString(columnName));
  }

  @Override
  public UserSexEnum getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
    return parse(rs.getString(columnIndex));
  }

  @Override
  public UserSexEnum getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
    return parse(cs.getString(columnIndex));
  }

  // 读库：'1'/'2' -> 枚举；NULL、空串或非法值返回 null，避免 Enum.valueOf 抛 IllegalArgumentException
  private UserSexEnum parse(String value) {
    if (value == null || value.isEmpty()) {
      return null;
    }
    try {
      return UserSexEnum.of(Integer.valueOf(value));
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
