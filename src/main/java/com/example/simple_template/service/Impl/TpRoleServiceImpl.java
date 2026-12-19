package com.example.simple_template.service.Impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.example.simple_template.db.dao.TpRoleDao;
import com.example.simple_template.db.dto.TpRoleForm;
import com.example.simple_template.db.dto.TpRoleSearchForm;
import com.example.simple_template.db.entity.TpRole;
import com.example.simple_template.db.vo.PageNationVO;
import com.example.simple_template.exception.OwnException;
import com.example.simple_template.service.TpRoleService;

import lombok.extern.slf4j.Slf4j;

// @Service：语义化的 @Component，表示这是业务层实现类，由 Spring 扫描并注册为 Bean，
// 控制器里 @Autowired TpUserService 时注入的就是它
@Service
// @Slf4j：Lombok 注解，生成 log 日志对象，可直接 log.info(...)
@Slf4j
public class TpRoleServiceImpl implements TpRoleService {

  @Autowired
  private TpRoleDao tpRoleDao;

  @Override
  public int createRole(TpRoleForm role, String currentUser) {
    List<TpRole> exists = tpRoleDao.selectByName(role.getRoleName());
    if (!exists.isEmpty()) {
      throw new OwnException("角色名称已存在");
    }
    Map<String, Object> param = new HashMap<>();
    param.put("roleName", role.getRoleName());
    param.put("permissions", role.getPermissions());
    param.put("remark", role.getRemark());
    param.put("roleType", role.getRoleType().getCode());
    param.put("status", role.getStatus());
    param.put("creator", currentUser);
    try {
      int rows = tpRoleDao.insert(param);
      if (rows == 0) {
        throw new OwnException("角色创建失败");
      } else {
        log.info(currentUser + "创建角色" + role.getRoleName() + "成功");
        return rows;
      }
    } catch (DuplicateKeyException e) {
      throw new OwnException("角色名称已存在");
    }
  }

  @Override
  public TpRole searchById(int roleId) {
    return tpRoleDao.select(roleId);
  }

  @Override
  public void updateRole(TpRoleForm role, String currentUser) {
    List<TpRole> exists = tpRoleDao.selectByName(role.getRoleName());
    for (TpRole tpRole : exists) {
      /*
       * Java 的规则是：== / != 只有在至少一侧是基本类型时，才会触发拆箱、按数值比较；两侧都是包装类型时，比的是对象引用，不拆箱。
       * 所以 tpRole.getId() != currentRole.getId() 实际上是在比较两个 Integer
       * 对象是不是同一个对象。它之所以看起来“能用”，
       * 是因为 Integer.valueOf 缓存了 -128~127 的值，小 id 恰好取到同一个缓存实例；一旦 id 超过
       * 127（或来自不同来源的装箱），
       * 即使数值相同也会判为不等，逻辑就错了。
       * 也可以用：!Objects.equals(tpRole.getId(), currentRole.getId())
       */
      if (tpRole.getRoleName().equals(role.getRoleName()) && !tpRole.getId().equals(role.getId())) {
        throw new OwnException("角色名称已存在");
      }
    }
    TpRoleForm param = new TpRoleForm();
    BeanUtils.copyProperties(role, param);
    try {
      int rows = tpRoleDao.update(param);
      if (rows == 0) {
        throw new OwnException("角色不存在");
      } else {
        log.info(currentUser + "更新角色" + role.getRoleName() + "成功");
      }
    } catch (DuplicateKeyException e) {
      throw new OwnException("角色名称已存在");
    }
  }

  @Override
  public void deleteRole(int roleId, String currentUser) {
    int rows = tpRoleDao.delete(roleId);
    if (rows == 0) {
      throw new OwnException("删除失败");
    } else {
      log.info(currentUser + "删除角色" + roleId + "成功");
    }
  }

  @Override
  public PageNationVO<TpRole> searchRoleList(TpRoleSearchForm form) {
    Map<String, Object> param = new HashMap<>();
    param.put("roleName", form.getRoleName());
    param.put("remark", form.getRemark());
    param.put("roleType", form.getRoleType() == null ? null : form.getRoleType().getCode());
    param.put("offset", (form.getPage() - 1) * form.getPageSize());
    param.put("limit", form.getPageSize());

    int total = tpRoleDao.countByArgs(param);
    List<TpRole> tpRoles = tpRoleDao.selectByArgs(param);
    int totalPages = (total + form.getPageSize() - 1) / form.getPageSize();

    PageNationVO<TpRole> result = new PageNationVO<>();
    result.setPage(form.getPage());
    result.setPageSize(form.getPageSize());
    result.setTotal(total);
    result.setTotalPages(totalPages);
    result.setList(tpRoles);
    return result;
  }
}
