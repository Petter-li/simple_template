package com.example.simple_template.controller;

import com.example.simple_template.common.util.JwtUtil;
import com.example.simple_template.common.util.Methods;
import com.example.simple_template.common.util.R;
import com.example.simple_template.db.dto.LoginWithTelForm;
import com.example.simple_template.db.dto.RegisterForm;
import com.example.simple_template.db.dto.TpRoleSearchForm;
import com.example.simple_template.db.dto.TpUserSearchForm;
import com.example.simple_template.db.dto.UpdateUserForm;
import com.example.simple_template.db.entity.TpRole;
import com.example.simple_template.db.vo.PageNationVO;
import com.example.simple_template.db.vo.PermissionTreeVo;
import com.example.simple_template.db.vo.TpUserVO;
import com.example.simple_template.service.TpUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

// @RestController：= @Controller + @ResponseBody，该类是处理 HTTP 请求的控制器，
// 且方法返回值直接序列化为 JSON 写入响应体（不再走视图解析）
@RestController
// @RequestMapping：类级别的路径前缀，下面所有接口都会拼在 /user 之后（完整路径还要加
// context-path：/property-api/user/...）
@RequestMapping("/user")
// @Tag：Swagger/OpenAPI 注解（Knife4j 使用），给接口文档中的一组接口命名和加描述
@Tag(name = "用户模块接口", description = "用户模块接口")
public class UserController {

    // @Autowired：由 Spring 按类型注入 Service 实现类（字段注入写法）
    @Autowired
    private TpUserService tpUserService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    Methods methods;

    // 过期时间
    // @Value：把配置项 project.login.expire 的值注入到字段（yml 中的单位为天，代码里按 TimeUnit.DAYS 使用）
    @Value("${project.login.expire}")
    private int msgExpire;

    private void saveCacheToken(String token, Long userId) {
        redisTemplate.opsForValue().set("token:" + token, userId + "", msgExpire, TimeUnit.DAYS);
    }

    // @PostMapping：只处理 POST 请求，等价于 @RequestMapping(value="/loginWithTel",
    // method=POST)
    @PostMapping("/loginWithTel")
    // @Valid：触发对 LoginWithTelForm 字段上的校验注解（@NotBlank/@Pattern），校验失败抛
    // MethodArgumentNotValidException
    // @RequestBody：读取请求体中的 JSON 并存到参数对象上（要求 Content-Type: application/json）
    @Operation(summary = "电话登录")
    public R<Map<String, Object>> loginWithTelApi(@Valid @RequestBody LoginWithTelForm form) {
        Long userId = tpUserService.loginByTel(form).getId();
        String token = jwtUtil.createToken(userId);
        Set<String> permissionSet = tpUserService.searchUserPermissions(userId);
        saveCacheToken(token, userId);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("permission", permissionSet);
        return R.ok(data);
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public R<Void> registerApi(@Valid @RequestBody RegisterForm form) {
        tpUserService.registerUser(form);
        return R.ok();
    }

    // @GetMapping：只处理 GET 请求
    @GetMapping("/sendCaptcha")
    // @Operation：Swagger/OpenAPI 注解，描述接口的说明（summary 是标题、description 是详情）
    @Operation(summary = "发送验证码")
    // @RequestParam：把 URL 查询参数 tel（?tel=xxx）绑定到方法参数
    // @NotBlank：参数校验注解，空串/空白/null 时报错并返回 message 内容
    // （注意：方法参数校验需要类上标注 @Validated 才会生效，否则该注解不会触发）
    public R<Boolean> sendCaptchaApi(@NotBlank(message = "请传入手机号") @RequestParam String tel) {
        tpUserService.makeCaptcha(tel);
        return R.ok(true);
    }

    @GetMapping("/searchUserPermissionTree")
    @Operation(summary = "查询用户权限树")
    public R<List<PermissionTreeVo>> searchUserPermissionTree(HttpServletRequest request) {
        Long userId = methods.getUserIdByRequest(request);
        List<PermissionTreeVo> permissionTreeVos = tpUserService.searchUserPermissionTree(userId);
        return R.ok(permissionTreeVos);
    }

    @PostMapping("/updateUser")
    @Operation(summary = "更新用户信息")
    public R<Void> updateUser(@Valid @RequestBody UpdateUserForm form, HttpServletRequest request) {
        tpUserService.updateUser(form, request);
        return R.ok();
    }

    @PostMapping("/searchUserList")
    @Operation(summary = "查询用户列表")
    public R<PageNationVO<TpUserVO>> searchRole(@Valid @RequestBody TpUserSearchForm form) {
        PageNationVO<TpUserVO> data = tpUserService.searchUserList(form);
        return R.ok(data);
    }
}
