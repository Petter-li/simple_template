package com.example.simple_template.service;

import com.example.simple_template.db.dto.TpRoleForm;
import com.example.simple_template.db.entity.TpRole;

public interface TpRoleService {

  public int createRole(TpRoleForm role, String currentUser);

  public TpRole searchById(int roleId);

  public void updateRole(TpRoleForm role, String currentUser);

  public void deleteRole(int roleId, String currentUser);
}
