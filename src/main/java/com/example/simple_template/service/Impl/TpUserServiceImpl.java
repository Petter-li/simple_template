package com.example.simple_template.service.Impl;

import com.example.simple_template.common.util.Methods;
import com.example.simple_template.common.util.PermissionTreeUtil;
import com.example.simple_template.db.dao.TpUserDao;
import com.example.simple_template.db.dto.LoginWithTelForm;
import com.example.simple_template.db.dto.RegisterForm;
import com.example.simple_template.db.entity.TpPermission;
import com.example.simple_template.db.entity.TpUser;
import com.example.simple_template.db.vo.PermissionTreeVo;
import com.example.simple_template.db.vo.TpUserVO;
import com.example.simple_template.exception.OwnException;
import com.example.simple_template.service.TpUserService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

// @Service：语义化的 @Component，表示这是业务层实现类，由 Spring 扫描并注册为 Bean，
// 控制器里 @Autowired TpUserService 时注入的就是它
@Service
// @Slf4j：Lombok 注解，生成 log 日志对象，可直接 log.info(...)
@Slf4j
public class TpUserServiceImpl implements TpUserService {

    // @Autowired：按类型注入 MyBatis 生成的 Mapper 代理对象
    @Autowired
    private TpUserDao tpUserDao;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 过期时间
    // @Value：读取配置项 project.login.expire（此注解为值注入，读取失败会导致启动报错）
    @Value("${project.login.expire}")
    private int msgExpire;

    @Value("${project.login.rootCaptcha}")
    private String rootCaptcha;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Long registerUser(RegisterForm form) {
        TpUser tpUser = tpUserDao.selectByTel(form.getTel());
        if (tpUser != null) {
            throw new OwnException("手机号已注册");
        }
        HashMap<String, Object> user = new HashMap<String, Object>();
        log.info("captcha=[{}] len={}, rootCaptcha=[{}] len={}",
                form.getCaptcha(), form.getCaptcha() == null ? -1 : form.getCaptcha().length(),
                rootCaptcha, rootCaptcha.length());
        boolean isRoot = rootCaptcha.equals(form.getCaptcha());
        String encodedPassword = passwordEncoder.encode(form.getPassword());
        user.put("name", form.getName());
        user.put("tel", form.getTel());
        user.put("password", encodedPassword);
        user.put("role", isRoot ? "[1]" : "[]");
        user.put("root", isRoot);
        user.put("status", 1);
        tpUserDao.insert(user);
        BigInteger bigId = (BigInteger) user.get("id");
        return bigId.longValue();
    }

    @Override
    public TpUser loginByTel(LoginWithTelForm form) {
        String tel = form.getTel();
        TpUser user = tpUserDao.selectByTel(tel);
        String password = form.getPassword();
        if (null == user || !passwordEncoder.matches(password, user.getPassword())) {
            throw new OwnException("密码或手机错误");
        }
        return user;
    }

    @Override
    public Set<String> searchUserPermissions(Long userId) {
        return tpUserDao.searchUserPermissions(userId);
    }

    @Override
    public TpUserVO searchById(Long userId) {
        TpUser tpUser = tpUserDao.select(userId);
        TpUserVO tpUserVO = new TpUserVO();
        BeanUtils.copyProperties(tpUser, tpUserVO);
        return tpUserVO;
    }

    @Override
    public TpUserVO searchByTel(String tel) {
        TpUser tpUser = tpUserDao.selectByTel(tel);
        TpUserVO tpUserVO = new TpUserVO();
        BeanUtils.copyProperties(tpUser, tpUserVO);
        return tpUserVO;
    }

    @Override
    public String makeCaptcha(String tel) {
        // redis中没有该tel，说明可以发送
        if (!redisTemplate.hasKey(tel)) {
            // String captcha = methods.getRandomIntString(6);
            String captcha = "123456";
            redisTemplate.opsForValue().set(tel, captcha, msgExpire, TimeUnit.MINUTES);
            try {
                // TODO 接入短信服务
            } catch (Exception exception) {
                // 发送失败后如果已写入email,则删除不然下次发送会等5分钟
                if (redisTemplate.hasKey(tel)) {
                    redisTemplate.delete(tel);
                }
                throw new OwnException("邮件发送失败");
            }
            return captcha;

        } else {
            throw new OwnException("您的邮件已发送，请查看邮箱");
        }
    }

    @Override
    public List<PermissionTreeVo> searchUserPermissionTree(Long userId) {
        List<TpPermission> tpPermissions = tpUserDao.searchUserCompletedPermissions(userId);
        return PermissionTreeUtil.buildTree(tpPermissions);
    }

}
