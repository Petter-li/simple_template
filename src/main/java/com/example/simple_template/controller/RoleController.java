package com.example.simple_template.controller;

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
import com.example.simple_template.db.dto.TpRoleForm;
import com.example.simple_template.db.dto.TpRoleSearchForm;
import com.example.simple_template.db.entity.TpRole;
import com.example.simple_template.db.vo.PageNationVO;
import com.example.simple_template.db.vo.TpUserVO;
import com.example.simple_template.service.TpRoleService;
import com.example.simple_template.service.TpUserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// @RestController：= @Controller + @ResponseBody，该类是处理 HTTP 请求的控制器，
// 且方法返回值直接序列化为 JSON 写入响应体（不再走视图解析）
@RestController
// @RequestMapping：类级别的路径前缀，下面所有接口都会拼在 /role 之后（完整路径还要加
// context-path：/property-api/role/...）
@RequestMapping("/role")
// @Tag：Swagger/OpenAPI 注解（Knife4j 使用），给接口文档中的一组接口命名和加描述
@Tag(name = "角色模块接口", description = "角色模块接口")
public class RoleController {

  @Autowired
  TpRoleService tpRoleService;

  @Autowired
  Methods methods;

  @Autowired
  TpUserService tpUserService;

  @PostMapping("/createRole")
  @Operation(summary = "创建角色")
  public R<Void> createRole(@Valid @RequestBody TpRoleForm form, HttpServletRequest request) {
    TpUserVO userVO = tpUserService.searchById(methods.getUserIdByRequest(request));
    tpRoleService.createRole(form, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }

  @GetMapping("/deleteRole")
  @Operation(summary = "删除角色")
  public R<Void> deleteRole(@RequestParam @Min(value = 1, message = "请传入用户ID") int id, HttpServletRequest request) {
    TpUserVO userVO = tpUserService.searchById(methods.getUserIdByRequest(request));
    tpRoleService.deleteRole(id, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }

  @PostMapping("/updateRole")
  @Operation(summary = "修改角色")
  public R<Void> updateRole(@Validated(TpRoleForm.Update.class) @RequestBody TpRoleForm form,
      HttpServletRequest request) {
    TpUserVO userVO = tpUserService.searchById(methods.getUserIdByRequest(request));
    tpRoleService.updateRole(form, userVO.getName() + '(' + userVO.getTel() + ')');
    return R.ok();
  }

  @PostMapping("/searchRoleList")
  @Operation(summary = "查询角色")
  public R<PageNationVO<TpRole>> searchRole(@Valid @RequestBody TpRoleSearchForm form) {
    PageNationVO<TpRole> data = tpRoleService.searchRoleList(form);
    return R.ok(data);
  }

}
