package com.example.simple_template.config.filter;

import cn.hutool.core.util.StrUtil;
import com.example.simple_template.common.util.JwtUtil;
import com.example.simple_template.service.TpUserService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/*
 * 依赖注入方式怎么选：
 *
 * 1) @RequiredArgsConstructor（Lombok）+ final 字段 —— 首选（构造器注入）
 *    为所有 final / @NonNull 字段生成构造方法，Spring 自动用构造器完成注入。
 *    适用：依赖是"必需"的、生命周期内不变；好处是有缺失 Bean 时启动即失败（fail-fast）、
 *    依赖在构造签名上一目了然、单测可直接 new 出来手动传参、不依赖反射。
 *
 * 2) @Autowired 字段注入 —— 少用，仅在下列场景才考虑
 *    a. 依赖是可选的（配合 required = false，缺失也不影响启动）；
 *    b. 存在无法回避的循环依赖且暂不重构（构造器注入会抛异常，字段注入可"绕过"，
 *       但这只是掩盖问题，属于技术债）；
 *    c. 父类 / 第三方类无法改造构造方法，只能事后回填；
 *    d. 极简脚手架代码图省事（不推荐：隐藏依赖、难以单测、字段不能 final）。
 *
 * 注意：@Value 读配置走的是字段/参数注入，跟"注入 Bean"不是一回事，
 * 保持 `@Value` + 普通字段是常规做法，不进构造器也没问题。
 * 结论：同一个类内不要混用；能用构造器注入就用构造器注入。
 */

// @Component：注册为 Spring Bean，才能被 SecurityConfig 通过构造器注入
@Component
// @RequiredArgsConstructor：Lombok 注解，为所有 final / @NonNull 字段生成构造方法，
// Spring 通过这个构造器完成依赖注入（无需再写 @Autowired）
@RequiredArgsConstructor
// @Scope("prototype")：Bean 作用域，prototype 表示每次获取都新建一个实例（默认是 singleton 单例）；
// OncePerRequestFilter本身在设计上是无状态的,只要类里有没有“每请求可变状态”， 过滤器每次请求都要用，写 prototype
// 意义不大，通常直接用默认单例即可
// @Scope("prototype")
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, String> redisTemplate;
    // 注入接口而非 Impl：保留 Spring AOP 代理（事务、@Async 等）的正常生效
    private final TpUserService tpUserService;

    // @Value：从配置文件读取 token 续期缓存天数
    // @Value 无法进入 @RequiredArgsConstructor 生成的构造器，保持字段注入即可
    @Value("${template.jwt.cacheExpire}")
    private int cacheExpire;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = request.getHeader("Authorization");

        if (StrUtil.isBlank(token) || !token.startsWith("Bearer ")) {
            // 这里是不带token，放行后由SecurityConfig的exceptionHandling的authenticationEntryPoint处理
            chain.doFilter(request, response);
            return;
        }

        token = token.substring(7);
        Claims claims = jwtUtil.getClaimByToken(token);
        if (claims == null) {
            // 这里token无效，放行后由SecurityConfig的exceptionHandling的authenticationEntryPoint处理
            chain.doFilter(request, response);
            return;
        }

        String userId = claims.getSubject();

        // Handle expired token with Redis refresh logic
        if (jwtUtil.isTokenExpired(claims.getExpiration())) {
            String refreshToken = redisTemplate.opsForValue().get("token:" + token);
            if (StrUtil.isNotBlank(refreshToken)) {
                // Generate new token
                String newToken = jwtUtil.createToken(Long.parseLong(userId));
                redisTemplate.delete("token:" + token);
                // Store new token in Redis
                redisTemplate.opsForValue().set("token:" + newToken, userId + "", cacheExpire, TimeUnit.DAYS);
                // Add new token to response header
                response.setHeader("Authorization", "Bearer " + newToken);
                // Authenticate user for this request
                // 只有执行这个才说明token是有效的，用户才被认证了
                authenticateUser(userId);
            } else {
                // 这里token
                // 过期，而且没有续期，还是放行后由SecurityConfig的exceptionHandling的authenticationEntryPoint处理
                chain.doFilter(request, response);
                return;
            }
        } else {
            // Token is valid, authenticate user
            // 只有执行这个才说明token是有效的，用户才被认证了
            authenticateUser(userId);
        }

        chain.doFilter(request, response);
    }

    private void authenticateUser(String userId) {
        /*
         * 
         */
        // ============ 鉴权（认证）步骤说明 ============
        // 前置：本方法由 doFilterInternal 调用，此时 token 已通过签名校验，userId 取自 JWT 的 subject，
        // 即“身份已经确认”，下面做的是把身份和权限放进 Spring Security 上下文，供后续鉴权使用。
        //
        // 1. 查询权限：按 userId 查该用户拥有的权限标识集合，一般由 用户-角色-权限 三张表关联查出，
        // 返回值是字符串（如 "user:add"、"order:list"），也可能是角色（如 "ROLE_ADMIN"）。
        // 2. 权限转换：把字符串包装成 SimpleGrantedAuthority，Spring Security 的授权判断
        // （hasAuthority / @PreAuthorize("hasAuthority('user:add')")）正是比对 authorities
        // 里的字符串。
        // 写法有两种：for 循环 add，或
        // stream().map(SimpleGrantedAuthority::new).toList()（下方采用后者，更简洁）。
        // 3. 构造 UserDetails：这里只需要 用户名 + 权限，密码传空串（filter 阶段不再校验密码）；
        // 若业务需要昵称、状态、是否锁定等，换成自定义的 UserDetails 实现类。
        // 4. 构造 Authentication：new UsernamePasswordAuthenticationToken(principal,
        // credentials, authorities)
        // 这个三参构造器表示“已认证”，会直接置 authenticated = true；
        // 两参构造器（不带 authorities）才是“待认证”状态，需要再走 AuthenticationManager 校验密码。
        // 5. 写入上下文：SecurityContextHolder.getContext().setAuthentication(...)，
        // 这样本次请求后续的 SecurityContextHolder.getContext().getAuthentication()、
        // @PreAuthorize、hasRole 等才能拿到当前登录用户。
        // 注意：默认存储策略是 ThreadLocal（MODE_THREADLOCAL），生命周期仅限当前线程/当前请求，
        // 请求结束由 Spring Security 的上下文过滤器清理；若在 @Async、线程池、CompletableFuture 中使用，
        // 需借助 DelegatingSecurityContextRunnable / DelegatingSecurityContextExecutor
        // 传递上下文。
        Set<String> permissions = tpUserService.searchUserPermissions(Long.parseLong(userId));
        /*
         * List<SimpleGrantedAuthority> authorities = new ArrayList<>();
         * for (String permission : permissions) {
         * authorities.add(new SimpleGrantedAuthority(permission));
         * }
         */
        // List<SimpleGrantedAuthority> authorities =
        // Arrays.stream(permissions.toArray(new
        // String[0])).map(SimpleGrantedAuthority::new).toList();
        List<SimpleGrantedAuthority> authorities = permissions.stream().map(SimpleGrantedAuthority::new).toList();
        // In a real application, you would load user details and authorities from the
        // database
        UserDetails userDetails = new User(userId, "", authorities);
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(userDetails, null,
                userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
