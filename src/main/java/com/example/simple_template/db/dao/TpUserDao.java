package com.example.simple_template.db.dao;

import com.example.simple_template.db.dto.UpdateUserForm;
import com.example.simple_template.db.entity.TpPermission;
import com.example.simple_template.db.entity.TpUser;
import com.example.simple_template.db.vo.TpUserVO;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;
import java.util.Set;

// @Mapper：MyBatis 注解，标记这是 Mapper 接口，启动时由 MyBatis 生成动态代理实现；
// 由于启动类已经写了 @MapperScan("com.example.simple_template.db.dao")，此处可省略，
// 两者选其一即可（@MapperScan 批量扫描更常用）
@Mapper
public interface TpUserDao {

    public Long insert(Map<String, Object> param);

    public TpUser select(Long id);

    public TpUser selectByTel(String tel);

    public Set<String> searchUserPermissions(Long userId);

    public List<TpPermission> searchUserCompletedPermissions(Long userId);

    public int update(UpdateUserForm userForm);

    public List<TpUserVO> selectByArgs(Map<String, Object> param);

    public int countByArgs(Map<String, Object> param);

}