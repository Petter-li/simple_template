package com.example.simple_template.service.Impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.example.simple_template.db.dao.TpPermissionDao;
import com.example.simple_template.db.dto.TpPermissionForm;
import com.example.simple_template.db.entity.TpPermission;
import com.example.simple_template.exception.OwnException;
import com.example.simple_template.service.TpPermissionService;

import lombok.extern.slf4j.Slf4j;

// @Service：语义化的 @Component，表示这是业务层实现类，由 Spring 扫描并注册为 Bean，
// 控制器里 @Autowired TpUserService 时注入的就是它
@Service
// @Slf4j：Lombok 注解，生成 log 日志对象，可直接 log.info(...)
@Slf4j
public class TpPermissionServiceImpl implements TpPermissionService {

  @Autowired
  private TpPermissionDao tpPermissionDao;

  @Override
  public int createPermission(TpPermissionForm permission, String currentUser) {
    List<TpPermission> exists = tpPermissionDao.selectByName(permission.getPermissionName());
    if (!exists.isEmpty()) {
      throw new OwnException("权限名称已存在");
    }
    List<TpPermission> moduleExists = tpPermissionDao.selectByModuleId(permission.getModuleId());
    int maxActionId = 0;
    for (int i = 0; i < moduleExists.size(); i++) {
      maxActionId = Math.max(maxActionId, moduleExists.get(i).getActionId());
    }
    Map<String, Object> param = new HashMap<>();
    BeanUtils.copyProperties(permission, param);
    param.put("actionId", maxActionId + 1);
    param.put("creator", currentUser);
    try {
      int rows = tpPermissionDao.insert(param);
      if (rows == 0) {
        throw new OwnException("权限创建失败");
      } else {
        log.info(currentUser + "创建权限" + permission.getPermissionName() + "成功");
        return rows;
      }
    } catch (DuplicateKeyException e) {
      throw new OwnException("权限名称已存在");
    }

  }

  @Override
  public TpPermission searchById(int permissionId) {
    return tpPermissionDao.select(permissionId);
  }

  @Override
  public void updatePermission(TpPermissionForm permission, String currentUser) {
    List<TpPermission> exists = tpPermissionDao.selectByName(permission.getPermissionName());
    TpPermission currentPermission = null;
    for (TpPermission tpPermission : exists) {
      /*
       * Java 的规则是：== / != 只有在至少一侧是基本类型时，才会触发拆箱、按数值比较；两侧都是包装类型时，比的是对象引用，不拆箱。
       * 所以 tpRole.getId() != currentRole.getId() 实际上是在比较两个 Integer
       * 对象是不是同一个对象。它之所以看起来“能用”，
       * 是因为 Integer.valueOf 缓存了 -128~127 的值，小 id 恰好取到同一个缓存实例；一旦 id 超过
       * 127（或来自不同来源的装箱），
       * 即使数值相同也会判为不等，逻辑就错了。
       * 也可以用：!Objects.equals(tpRole.getId(), currentRole.getId())
       */
      if (tpPermission.getPermissionName().equals(permission.getPermissionName())
          && !tpPermission.getId().equals(permission.getId())) {
        throw new OwnException("该权限已存在");
      }
      if (Objects.equals(tpPermission.getId(), permission.getId())) {
        currentPermission = tpPermission;
      }
    }
    if (currentPermission == null) {
      throw new OwnException("权限不存在");
    }
    Map<String, Object> param = new HashMap<>();
    BeanUtils.copyProperties(permission, param);
    if (currentPermission.getModuleId() != permission.getModuleId()) {
      List<TpPermission> moduleExists = tpPermissionDao.selectByModuleId(permission.getModuleId());
      int maxActionId = 0;
      for (int i = 0; i < moduleExists.size(); i++) {
        maxActionId = Math.max(maxActionId, moduleExists.get(i).getActionId());
      }
      param.put("actionId", maxActionId + 1);
    }
    try {
      int rows = tpPermissionDao.update(param);
      if (rows == 0) {
        throw new OwnException("权限不存在");
      } else {
        log.info(currentUser + "更新权限" + permission.getPermissionName() + "成功");
      }
    } catch (DuplicateKeyException e) {
      throw new OwnException("权限名称已存在");
    }
  }

  @Override
  public void deletePermission(int permissionId, String currentUser) {
    int rows = tpPermissionDao.delete(permissionId);
    if (rows == 0) {
      throw new OwnException("删除失败");
    } else {
      log.info(currentUser + "删除权限" + permissionId + "成功");
    }
  }
}
