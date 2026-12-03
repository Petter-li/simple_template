package com.example.simple_template.config.security;

import cn.hutool.json.JSONUtil;
import com.example.simple_template.common.util.R;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 403 出口：已认证但没有接口权限时调用（配合 URL 级/方法级鉴权才会触发）
 */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {
        // 403 语义 = "我知道你是谁，但你不能做这件事"
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(JSONUtil.toJsonStr(
                R.error(HttpServletResponse.SC_FORBIDDEN, "没有访问该接口的权限")));
    }
}
