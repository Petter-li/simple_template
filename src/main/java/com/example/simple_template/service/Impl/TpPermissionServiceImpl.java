package com.example.simple_template.service.Impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.example.simple_template.common.util.PermissionTreeUtil;
import com.example.simple_template.db.dao.TpPermissionDao;
import com.example.simple_template.db.dto.TpPermissionForm;
import com.example.simple_template.db.entity.TpPermission;
import com.example.simple_template.db.vo.PermissionTreeVo;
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
    List<TpPermission> exists = tpPermissionDao.selectByPermissionName(permission.getPermissionName());
    if (!exists.isEmpty()) {
      throw new OwnException("权限标识已存在");
    }
    Map<String, Object> param = new HashMap<>();
    // BeanUtils.copyProperties(permission, param);
    param.put("permissionName", permission.getPermissionName());
    param.put("moduleName", permission.getModuleName());
    param.put("moduleType", permission.getModuleType());
    param.put("parentId", permission.getParentId());
    param.put("path", permission.getPath());
    param.put("icon", permission.getIcon());
    param.put("remark", permission.getRemark());
    param.put("status", permission.getStatus());
    if (permission.getSort() == null) {
      List<TpPermission> siblingPermissions = tpPermissionDao
          .selectByParentId(permission.getParentId() != null ? permission.getParentId() : 0);
      if (siblingPermissions.isEmpty()) {
        param.put("sort", 0);
      } else {
        int maxSort = siblingPermissions.stream().map(TpPermission::getSort).filter(Objects::nonNull)
            .max(Integer::compareTo).orElse(0) + 1;
        param.put("sort", maxSort);
      }
    } else {
      param.put("sort", permission.getSort());
    }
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
      throw new OwnException("权限唯一标识已存在");
    }

  }

  @Override
  public TpPermission searchById(int permissionId) {
    return tpPermissionDao.select(permissionId);
  }

  @Override
  public void updatePermission(TpPermissionForm permission, String currentUser) {
    List<TpPermission> exists = tpPermissionDao.selectByPermissionName(permission.getPermissionName());
    TpPermission currentPermission = tpPermissionDao.select(permission.getId());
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
        throw new OwnException("该权限标识已存在");
      }
    }
    if (currentPermission == null) {
      throw new OwnException("权限不存在");
    }
    Map<String, Object> param = new HashMap<>();
    // BeanUtils.copyProperties(permission, param);
    param.put("id", permission.getId());
    param.put("permissionName", permission.getPermissionName());
    param.put("moduleName", permission.getModuleName());
    param.put("moduleType", permission.getModuleType());
    param.put("parentId", permission.getParentId());
    param.put("path", permission.getPath());
    param.put("icon", permission.getIcon());
    param.put("remark", permission.getRemark());
    param.put("status", permission.getStatus());
    if (permission.getSort() == null) {
      List<TpPermission> siblingPermissions = tpPermissionDao
          .selectByParentId(permission.getParentId() != null ? permission.getParentId() : 0);
      if (siblingPermissions.isEmpty()) {
        param.put("sort", 0);
      } else {
        int maxSort = siblingPermissions.stream().map(TpPermission::getSort).filter(Objects::nonNull)
            .max(Integer::compareTo).orElse(0) + 1;
        param.put("sort", maxSort);
      }
    } else {
      param.put("sort", permission.getSort());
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

  @Override
  public List<TpPermission> searchAll() {
    return tpPermissionDao.selectAll();
  }

  @Override
  public List<TpPermission> searchByParentId(int parentId) {
    return tpPermissionDao.selectByParentId(parentId);
  }

  @Override
  public List<PermissionTreeVo> searchPermissionTree() {
    List<TpPermission> lists = tpPermissionDao.selectAll();
    /*
     * List<PermissionTreeVo> tempLists = lists.stream().map(x -> {
     * PermissionTreeVo permissionTreeVo = new PermissionTreeVo();
     * BeanUtils.copyProperties(x, permissionTreeVo);
     * permissionTreeVo.setChildren(null);
     * return permissionTreeVo;
     * }).collect(Collectors.toList());
     * List<PermissionTreeVo> tree = new ArrayList<>();
     * recursionListToTree(tree, tempLists);
     * return tree;
     */
    /*
     * Map<Integer, List<PermissionTreeVo>> maps = new HashMap<>();
     * for (TpPermission TpPermission : lists) {
     * PermissionTreeVo permissionTreeVo = new PermissionTreeVo();
     * BeanUtils.copyProperties(TpPermission, permissionTreeVo);
     * permissionTreeVo.setChildren(null);
     * if (!maps.containsKey(permissionTreeVo.getParentId())) {
     * maps.put(permissionTreeVo.getParentId(), new ArrayList<>());
     * }
     * maps.get(permissionTreeVo.getParentId()).add(permissionTreeVo);
     * }
     * List<PermissionTreeVo> tree = new ArrayList<>();
     * recursionMapToTree(tree, maps);
     * return tree;
     */

    /*
     * List<PermissionTreeVo> tempLists = lists.stream().map(x -> {
     * PermissionTreeVo permissionTreeVo = new PermissionTreeVo();
     * BeanUtils.copyProperties(x, permissionTreeVo);
     * permissionTreeVo.setChildren(null);
     * return permissionTreeVo;
     * }).collect(Collectors.toList());
     * return recursionListToTree3(tempLists, 0);
     */
    return PermissionTreeUtil.buildTree(lists);
    // return recursionListToTree4(lists);
  }

  // 数组转树方案一
  private void recursionListToTree(List<PermissionTreeVo> currentLevel, List<PermissionTreeVo> list) {
    if (list.isEmpty() || currentLevel == null) {
      return;
    }
    if (currentLevel.isEmpty()) {
      for (PermissionTreeVo permissionTreeVo : list) {
        if (Objects.equals(permissionTreeVo.getParentId(), 0)) {
          currentLevel.add(permissionTreeVo);
        }
      }
      if (currentLevel.isEmpty()) {
        return;
      }
      recursionListToTree(currentLevel, list);
    } else {
      for (PermissionTreeVo currentVo : currentLevel) {
        Integer currentId = currentVo.getId();
        for (PermissionTreeVo itemVo : list) {
          if (Objects.equals(currentId, itemVo.getParentId())) {
            if (currentVo.getChildren() == null) {
              currentVo.setChildren(new ArrayList<PermissionTreeVo>());
            }
            currentVo.getChildren().add(itemVo);
          }
        }
        recursionListToTree(currentVo.getChildren(), list);
      }
    }
  }

  // 数组转树方案二-次优方案
  private void recursionMapToTree(List<PermissionTreeVo> tree, Map<Integer, List<PermissionTreeVo>> maps) {
    if (tree.isEmpty()) {
      List<PermissionTreeVo> roots = maps.get(0);
      if (roots == null || roots.isEmpty()) {
        return;
      }
      tree.addAll(roots);
      recursionMapToTree(tree, maps);
    } else {
      for (PermissionTreeVo item : tree) {
        if (item.getChildren() == null) {
          item.setChildren(new ArrayList<PermissionTreeVo>());
        }
        if (maps.containsKey(item.getId())) {
          List<PermissionTreeVo> children = maps.get(item.getId());
          if (children != null) {
            item.getChildren().addAll(children);
            recursionMapToTree(item.getChildren(), maps);
          }
        }
      }
    }
  }

  // 数组转树方案三
  private List<PermissionTreeVo> recursionListToTree3(List<PermissionTreeVo> list, Integer parentId) {
    List<PermissionTreeVo> tree = new ArrayList<>();
    for (PermissionTreeVo permissionTreeVo : list) {
      if (Objects.equals(parentId, permissionTreeVo.getParentId())) {
        List<PermissionTreeVo> children = recursionListToTree3(list, permissionTreeVo.getId());
        if (children != null && !children.isEmpty()) {
          permissionTreeVo.setChildren(children);
        }
        tree.add(permissionTreeVo);
      }
    }
    return tree;
  }

  // 数组转树方案四-最优方案
  private List<PermissionTreeVo> recursionListToTree4(List<TpPermission> lists) {
    List<PermissionTreeVo> tree = new ArrayList<>();
    Map<Integer, PermissionTreeVo> maps = new HashMap<>();
    List<PermissionTreeVo> tempLists = new ArrayList<>();
    for (TpPermission item : lists) {
      PermissionTreeVo permissionTreeVo = new PermissionTreeVo();
      BeanUtils.copyProperties(item, permissionTreeVo);
      permissionTreeVo.setChildren(new ArrayList<PermissionTreeVo>());
      tempLists.add(permissionTreeVo);
      maps.put(item.getId(), permissionTreeVo);
    }
    for (PermissionTreeVo item : tempLists) {
      if (Objects.equals(item.getParentId(), 0)) {
        tree.add(item);
      } else {
        maps.get(item.getParentId()).getChildren().add(maps.get(item.getId()));
        // 这行代码可以不要
        // maps.put(item.getParentId(), maps.get(item.getParentId()));
      }
    }
    // 按照sort排序
    /*
     * Comparator<PermissionTreeVo>：比较器接口，用来定义两个节点之间的排序规则，可以直接传给
     * List.sort/Stream.sorted。
     * Comparator.comparing(键提取函数, 键的比较器)：
     * 1. PermissionTreeVo::getSort 是方法引用，等价于 node -> node.getSort()，表示按 sort 字段排序；
     * 2. Comparator.nullsFirst(Integer::compareTo) 定义 sort 字段本身的比较方式：
     * - Integer::compareTo 等价于 (a, b) -> a.compareTo(b)，即按数值升序；
     * - nullsFirst 表示 sort 为 null 时排在最前面，避免对 null 调用 compareTo/自动拆箱时抛 NPE。
     * 如果不加 nullsFirst 而直接写 Comparator.comparing(PermissionTreeVo::getSort)，
     * 遇到 sort 为 null 的节点会抛 NullPointerException。
     * 若希望 null 排在最后，可换成 Comparator.nullsLast(Integer::compareTo)。
     * 若想降序：
     * - 降序且 null 排最后：Comparator.comparing(PermissionTreeVo::getSort,
     * Comparator.nullsLast(Comparator.reverseOrder()))；
     * 或直接在当前比较器后加 .reversed()，但 reversed() 会把整个规则反转，null 会从最前变成最后；
     * - 降序且 null 仍排最前：Comparator.comparing(PermissionTreeVo::getSort,
     * Comparator.nullsFirst(Comparator.reverseOrder()))。
     * 下面几种写法效果一样：
     * // 写法一：reverseOrder() 直接提供降序
     * Comparator.nullsLast(Comparator.reverseOrder())
     * 
     * // 写法二：先取自然升序再反转
     * Comparator.nullsLast(Comparator.<Integer>naturalOrder().reversed())
     * 
     * // 写法三：自己写逆序比较
     * Comparator.nullsLast((a, b) -> b.compareTo(a))
     */
    Comparator<PermissionTreeVo> bySort = Comparator.comparing(PermissionTreeVo::getSort,
        Comparator.nullsFirst(Integer::compareTo));
    // List.sort 是原地排序，直接修改 tree 的顺序，不会返回新列表
    tree.sort(bySort);
    for (PermissionTreeVo node : tempLists) {
      // 每个节点的 children 也复用同一个比较器，按 sort 升序排列
      node.getChildren().sort(bySort);
    }
    return tree;
  }
}
