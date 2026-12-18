package com.example.simple_template.common.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.BeanUtils;

import com.example.simple_template.db.entity.TpPermission;
import com.example.simple_template.db.vo.PermissionTreeVo;

/**
 * 权限列表转树工具类。
 * 纯静态工具，不需要注册为 Spring Bean。
 */
public class PermissionTreeUtil {

  private PermissionTreeUtil() {
  } // 禁止实例化

  /**
   * 把扁平权限列表转成树（方案四-最优方案）。
   *
   * @param lists 权限列表
   * @return 按 sort 升序排列的权限树
   */
  public static List<PermissionTreeVo> buildTree(List<TpPermission> lists) {
    List<PermissionTreeVo> tree = new ArrayList<>();
    if (lists == null || lists.isEmpty()) {
      return tree;
    }

    Map<Integer, PermissionTreeVo> maps = new HashMap<>();
    List<PermissionTreeVo> tempLists = new ArrayList<>();
    for (TpPermission item : lists) {
      PermissionTreeVo permissionTreeVo = new PermissionTreeVo();
      BeanUtils.copyProperties(item, permissionTreeVo);
      permissionTreeVo.setChildren(new ArrayList<>());
      tempLists.add(permissionTreeVo);
      maps.put(item.getId(), permissionTreeVo);
    }

    for (PermissionTreeVo item : tempLists) {
      if (Objects.equals(item.getParentId(), 0)) {
        tree.add(item);
      } else {
        PermissionTreeVo parent = maps.get(item.getParentId());
        // 防御：父节点可能不在本次结果集里（比如按用户过滤权限后漏掉了父级），
        // 原代码 maps.get(...).getChildren() 会直接 NPE
        if (parent != null) {
          parent.getChildren().add(item);
        }
      }
    }

    Comparator<PermissionTreeVo> bySort = Comparator.comparing(
        PermissionTreeVo::getSort, Comparator.nullsFirst(Integer::compareTo));
    tree.sort(bySort);
    for (PermissionTreeVo node : tempLists) {
      node.getChildren().sort(bySort);
    }
    return tree;
  }

}
