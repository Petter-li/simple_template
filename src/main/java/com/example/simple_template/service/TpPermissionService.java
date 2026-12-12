package com.example.simple_template.service;

import com.example.simple_template.db.dto.TpPermissionForm;
import com.example.simple_template.db.entity.TpPermission;

public interface TpPermissionService {
  public int createPermission(TpPermissionForm permission, String currentUser);

  public TpPermission searchById(int permissionId);

  public void updatePermission(TpPermissionForm permission, String currentUser);

  public void deletePermission(int permissionId, String currentUser);
}
