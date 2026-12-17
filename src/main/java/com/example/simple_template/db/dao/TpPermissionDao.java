package com.example.simple_template.db.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.example.simple_template.db.entity.TpPermission;

// @Mapper：MyBatis 注解，标记这是 Mapper 接口，启动时由 MyBatis 生成动态代理实现；
// 由于启动类已经写了 @MapperScan("com.example.simple_template.db.dao")，此处可省略，
// 两者选其一即可（@MapperScan 批量扫描更常用）
@Mapper
public interface TpPermissionDao {

  public Integer insert(Map<String, Object> param);

  public TpPermission select(int id);

  public List<TpPermission> selectByParentId(int parentId);

  public List<TpPermission> selectByPermissionName(String permissionName);

  public int update(Map<String, Object> param);

  public int delete(int id);

  public List<TpPermission> selectAll();

}
