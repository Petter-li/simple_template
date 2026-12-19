package com.example.simple_template.db.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.example.simple_template.db.dto.TpRoleForm;
import com.example.simple_template.db.entity.TpRole;

// @Mapper：MyBatis 注解，标记这是 Mapper 接口，启动时由 MyBatis 生成动态代理实现；
// 由于启动类已经写了 @MapperScan("com.example.simple_template.db.dao")，此处可省略，
// 两者选其一即可（@MapperScan 批量扫描更常用）
@Mapper
public interface TpRoleDao {

  public int insert(Map<String, Object> param);

  public TpRole select(int id);

  public List<TpRole> selectByName(String roleName);

  public int update(TpRoleForm param);

  public int delete(int id);

  public List<TpRole> selectByArgs(Map<String, Object> param);

  public int countByArgs(Map<String, Object> param);
}
