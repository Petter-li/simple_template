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
import com.example.simple_template.service.TpUserService;

import io.swagger.v3.oas.annotations.Operation;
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

  @Autowired
  TpUserService tpUserService;

  @PostMapping("/createPermission")
  @Operation(summary = "创建权限")
  public R<Void> createPermission(@Valid @RequestBody TpPermissionForm form, HttpServletRequest request) {
    TpUserVO userVO = tpUserService.searchById(methods.getUserIdByRequest(request));
    tpPermissionService.createPermission(form, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }

  @GetMapping("/searchByParentId")
  @Operation(summary = "查询父模块下权限")
  public R<List<TpPermission>> searchByParentId(@RequestParam int parentId) {
    List<TpPermission> permissions = tpPermissionService.searchByParentId(parentId);
    return R.ok(permissions);
  }

  @GetMapping("/searchById")
  @Operation(summary = "模块详情")
  public R<TpPermission> searchById(@RequestParam int id) {
    TpPermission permissions = tpPermissionService.searchById(id);
    return R.ok(permissions);
  }

  @PostMapping("/updatePermission")
  @Operation(summary = "更新权限信息")
  public R<Void> updatePermission(@Validated(TpPermissionForm.Update.class) @RequestBody TpPermissionForm form,
      HttpServletRequest request) {
    TpUserVO userVO = tpUserService.searchById(methods.getUserIdByRequest(request));
    tpPermissionService.updatePermission(form, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }

  @GetMapping("/searchAll")
  @Operation(summary = "查询所有权限")
  public R<List<TpPermission>> searchAll() {
    List<TpPermission> permissions = tpPermissionService.searchAll();
    return R.ok(permissions);
  }

  @GetMapping("/selectPermissionTree")
  @Operation(summary = "查询所有权限树")
  public R<List<PermissionTreeVo>> selectPermissionTree() {
    List<PermissionTreeVo> permissionTreeVos = tpPermissionService.searchPermissionTree();
    return R.ok(permissionTreeVos);
  }

  @GetMapping("delete")
  @Operation(summary = "删除权限")
  public R<Void> delete(@RequestParam int id, HttpServletRequest request) {
    TpUserVO userVO = tpUserService.searchById(methods.getUserIdByRequest(request));
    tpPermissionService.deletePermission(id, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }
}
