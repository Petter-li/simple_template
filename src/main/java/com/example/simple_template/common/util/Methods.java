package com.example.simple_template.common.util;

import cn.hutool.core.util.StrUtil;

import com.example.simple_template.db.vo.TpUserVO;
import com.example.simple_template.exception.OwnException;
import com.example.simple_template.service.TpUserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Random;

// @Component：把本类注册为 Spring Bean，交给 IOC 容器管理
@Component
public class Methods {

    // @Autowired：按类型从 IOC 容器中查找 JwtUtil 并注入到该字段（字段注入；
    // 更推荐构造器注入，例如配合 @RequiredArgsConstructor 使用 final 字段）
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TpUserService tpUserService;

    /**
     * 根据请求中的token获取用的userId
     * 
     * @param request
     * @return
     */
    public Long getUserIdByRequest(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (StrUtil.isBlank(token)) {
            token = request.getParameter("token");
        }
        return jwtUtil.getUserId(token);
    }

    /*
     * 更具请求中的token获取用户信息
     */
    public TpUserVO getUserInfoByRequest(HttpServletRequest request) {
        Long userId = this.getUserIdByRequest(request);
        return tpUserService.searchById(userId);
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
