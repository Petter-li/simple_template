package com.example.simple_template.service;

import com.example.simple_template.db.dto.TpRoleForm;
import com.example.simple_template.db.dto.TpRoleSearchForm;
import com.example.simple_template.db.entity.TpRole;
import com.example.simple_template.db.vo.PageNationVO;

public interface TpRoleService {

  public int createRole(TpRoleForm role, String currentUser);

  public TpRole searchById(int roleId);

  public PageNationVO<TpRole> searchRoleList(TpRoleSearchForm form);

  public void updateRole(TpRoleForm role, String currentUser);

  public void deleteRole(int roleId, String currentUser);
}
