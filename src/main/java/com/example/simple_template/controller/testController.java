package com.example.simple_template.controller;

import com.example.simple_template.common.util.R;
import com.example.simple_template.db.dto.TestSayHello;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 
 */
// @RestController：声明为 REST 控制器，= @Controller + @ResponseBody，返回值直接转 JSON
@RestController
// @RequestMapping：接口路径前缀 /test，实际访问路径为 /property-api/test/...
@RequestMapping("/test")
// @Tag：Swagger/OpenAPI 注解，用于接口文档分组（name 唯一标识，description 是展示的描述）
@Tag(name = "测试接口", description = "测试web接口")
public class testController {

    // @PostMapping：限定 POST 请求，路径为 /test/sayHello
    @PostMapping("/sayHello")
    // @Operation：接口文档中的说明，summary 显示在接口列表标题上
    @Operation(summary = "最简单的测试方法")
    // @Valid：按 TestSayHello 字段上的校验注解做校验（当前该类无校验注解，相当于只占位）
    // @RequestBody：把请求体 JSON 反序列化为 TestSayHello 对象
    public R<Map<String, Object>> sayHello(@Valid @RequestBody TestSayHello form) {
        return R.ok(Map.of("message", "Hello," + form.getName()));
    }

    @GetMapping("/checkAuthority")
    @Operation(summary = "测试权限")
    @PreAuthorize("hasAuthority('WORKFLOW:APPROVAL')")
    public R<Map<String, Object>> checkAuthority() {
        return R.ok(Map.of("message", "You have the authority"));
    }

}
