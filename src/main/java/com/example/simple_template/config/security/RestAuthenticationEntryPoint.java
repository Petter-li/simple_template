package com.example.simple_template.config.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.example.simple_template.common.util.R;

import cn.hutool.json.JSONUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 401 出口：未认证 / token 失效时由 ExceptionTranslationFilter 调用
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

        @Override
        public void commence(HttpServletRequest request,
                        HttpServletResponse response,
                        AuthenticationException authException) throws IOException {
                // 401 语义 = "你还没（有效）登录"
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                // 按 RFC 6750，Bearer 方案的 401 建议带这个头（可选，但规范）
                response.setHeader(HttpHeaders.WWW_AUTHENTICATE,
                                "Bearer realm=\"property-api\", error=\"invalid_token\"");
                response.setCharacterEncoding("UTF-8");
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                // 这里复用了项目的 R，保持和业务接口一致的 {code,msg} 结构
                response.getWriter().write(JSONUtil.toJsonStr(
                                R.error(HttpServletResponse.SC_UNAUTHORIZED, "登录状态已失效，请重新登录")));
        }
}
