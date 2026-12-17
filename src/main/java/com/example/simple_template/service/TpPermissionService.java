package com.example.simple_template.service;

import java.util.List;

import com.example.simple_template.db.dto.TpPermissionForm;
import com.example.simple_template.db.entity.TpPermission;
import com.example.simple_template.db.vo.PermissionTreeVo;

public interface TpPermissionService {
  public int createPermission(TpPermissionForm permission, String currentUser);

  public TpPermission searchById(int permissionId);

  public void updatePermission(TpPermissionForm permission, String currentUser);

  public void deletePermission(int permissionId, String currentUser);

  public List<TpPermission> searchByParentId(int parentId);

  public List<TpPermission> searchAll();

  public List<PermissionTreeVo> searchPermissionTree();
}
