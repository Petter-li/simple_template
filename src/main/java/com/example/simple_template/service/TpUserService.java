package com.example.simple_template.service;

import com.example.simple_template.db.dto.LoginWithTelForm;
import com.example.simple_template.db.dto.RegisterForm;
import com.example.simple_template.db.dto.TpUserSearchForm;
import com.example.simple_template.db.dto.UpdateUserForm;
import com.example.simple_template.db.entity.TpUser;
import com.example.simple_template.db.vo.PageNationVO;
import com.example.simple_template.db.vo.PermissionTreeVo;
import com.example.simple_template.db.vo.TpUserVO;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Set;

public interface TpUserService {

    public TpUser loginByTel(LoginWithTelForm form);

    public Set<String> searchUserPermissions(Long userId);

    // public TpUser login(LoginForm form);

    public List<PermissionTreeVo> searchUserPermissionTree(Long userId);

    public TpUserVO searchById(Long userId);

    public TpUserVO searchByTel(String tel);

    public String makeCaptcha(String tel);

    public Long registerUser(RegisterForm form);

    public void updateUser(UpdateUserForm form, HttpServletRequest request);

    public PageNationVO<TpUserVO> searchUserList(TpUserSearchForm form);
}
