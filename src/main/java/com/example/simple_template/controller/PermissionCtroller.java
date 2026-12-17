package com.example.simple_template.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.simple_template.common.util.Methods;
import com.example.simple_template.common.util.R;
import com.example.simple_template.db.dto.TpPermissionForm;
import com.example.simple_template.db.entity.TpPermission;
import com.example.simple_template.db.vo.PermissionTreeVo;
import com.example.simple_template.db.vo.TpUserVO;
import com.example.simple_template.service.TpPermissionService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/permission")
@Tag(name = "权限模块接口", description = "权限模块接口")
public class PermissionCtroller {

  @Autowired
  TpPermissionService tpPermissionService;

  @Autowired
  Methods methods;

  @PostMapping("/createPermission")
  public R<Void> createPermission(@Valid @RequestBody TpPermissionForm form, HttpServletRequest request) {
    TpUserVO userVO = methods.getUserInfoByRequest(request);
    tpPermissionService.createPermission(form, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }

  @GetMapping("/searchByParentId")
  public R<List<TpPermission>> searchByParentId(@NotBlank(message = "请传入父模块ID") @RequestParam int parentId) {
    List<TpPermission> permissions = tpPermissionService.searchByParentId(parentId);
    return R.ok(permissions);
  }

  @GetMapping("/searchById")
  public R<TpPermission> searchById(@NotBlank(message = "请传入模块ID") @RequestParam int id) {
    TpPermission permissions = tpPermissionService.searchById(id);
    return R.ok(permissions);
  }

  @PostMapping("/updatePermission")
  public R<Void> updatePermission(@Validated(TpPermissionForm.Update.class) @RequestBody TpPermissionForm form,
      HttpServletRequest request) {
    TpUserVO userVO = methods.getUserInfoByRequest(request);
    tpPermissionService.updatePermission(form, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }

  @GetMapping("/searchAll")
  public R<List<TpPermission>> searchAll() {
    List<TpPermission> permissions = tpPermissionService.searchAll();
    return R.ok(permissions);
  }

  @GetMapping("/selectPermissionTree")
  public R<List<PermissionTreeVo>> selectPermissionTree() {
    List<PermissionTreeVo> permissionTreeVos = tpPermissionService.searchPermissionTree();
    return R.ok(permissionTreeVos);
  }

  @GetMapping("delete")
  public R<Void> delete(@NotBlank(message = "请传入权限ID") @RequestParam int id, HttpServletRequest request) {
    TpUserVO userVO = methods.getUserInfoByRequest(request);
    tpPermissionService.deletePermission(id, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }
}
