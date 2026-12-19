package com.example.simple_template.common.util;

import com.example.simple_template.exception.OwnException;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Random;

// @Component：把本类注册为 Spring Bean，交给 IOC 容器管理
@Component
public class Methods {

    /**
     * 获取当前登录用户的 userId
     * userId 已由 TokenAuthenticationFilter 校验 token 后放入 SecurityContext，
     * 这里直接取，避免重复解析 token
     * 
     * @param request
     * @return
     */
    public Long getUserIdByRequest(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return Long.parseLong(authentication.getName());
    }

    /**
     * 随机生成字符串
     * 
     * @param digits
     * @return
     */
    public String getRandomString(Integer digits) {
        if (digits > 0) {
            StringBuilder sb = new StringBuilder();
            String characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
            Random random = new Random();

            for (int i = 0; i < digits; i++) {
                int index = random.nextInt(characters.length());
                char randomChar = characters.charAt(index);
                sb.append(randomChar);
            }

            return sb.toString();
        } else {
            throw new OwnException("请指定字符串长度");
        }

    }

    /**
     * 随机生成数字字符串
     * 
     * @param digits
     * @return
     */
    public String getRandomIntString(Integer digits) {
        if (digits > 0) {
            StringBuilder sb = new StringBuilder();
            Random random = new Random();
            for (int i = 0; i < digits; i++) {
                int index = random.nextInt(10);
                sb.append(index);
            }
            return sb.toString();
        } else {
            throw new OwnException("请指定数字长度");
        }
    }
}
