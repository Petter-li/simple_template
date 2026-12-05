package com.example.simple_template.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// 一个对象怎么变成 IOC 容器里的 Bean？本项目只有两条路：
//
// 【第一条：组件扫描】在「我们自己写的类」上标 @Component，或它的语义化派生注解
//   @Service / @Repository / @Controller / @RestController。Spring 启动时扫描到，
//   直接用反射 new 一个该类的实例注册进容器。
//   TpUserServiceImpl 标的 @Service 就是这么来的，所以你注入的确实是「这个类」。
//
// 【第二条：配置类 + @Bean 方法】在自己的配置类里写个方法，方法体里自己 new，
//   用「返回值」把它手工交给容器。
//
// 为什么 PasswordEncoder 只能用第二条？
//   1. BCryptPasswordEncoder 是 spring-security-crypto 这个 jar 包里的类，源码不是我们的，
//      没法爬到它头上加 @Component；
//   2. 同一个接口有多种实现（BCrypt / Argon2 / SCrypt / DelegatingPasswordEncoder…），
//      到底 new 哪个、cost 配多少，需要由我们在配置里「挑一个」再交出去，
//      这正是 @Bean 方法存在的意义：new 什么、怎么配参数，全部由调用方控制。
//
// 所以「其他 service 直接在类上写 @Component 就够了」的前提，是那个类属于我们自己、
// 能被扫描到；一旦是第三方类，或者需要按需挑选/配置实例，就落到 @Bean 这里。

// @Configuration：它本身就是 @Component 的派生注解，所以这个配置类同样会被组件扫描。
// 区别在于 Spring 解析 @Configuration 类时，会把里面所有 @Bean 方法当「Bean 工厂方法」处理：
// 启动时依次执行，把返回值注册进 IOC 容器。
@Configuration
public class PasswordEncoderConfig {

    // @Bean：把这个方法的返回值注册成 Bean，注册规则是——
    //   Bean 的「名字」= 方法名，也就是 "passwordEncoder"；
    //   Bean 的「类型」= 方法声明的返回类型，这里是接口 PasswordEncoder。
    // 因此业务代码里写 @Autowired private PasswordEncoder passwordEncoder; 就能按类型匹配到它。
    //
    // 为什么声明成 PasswordEncoder 而不是 BCryptPasswordEncoder？
    //   注入方只依赖接口，而不绑定具体实现；以后想换 Argon2，只改下面这一行 new，
    //   所有注入点零改动。
    //
    // 为什么天然就是「全局共用一个实例」，不用额外配置？
    //   容器里的 Bean 默认作用域就是单例（singleton）：Spring 启动时调用一次这个 @Bean 方法，
    //   把返回的对象存进容器，之后每次注入拿到的都是容器里缓存的同一个对象，
    //   而不是「每注入一次就 new 一次」。
    //
    // 【full 模式 与 lite 模式】—— 差别只在「类上标哪个注解」，@Bean 在两种写法里完全一样。
    //   两种写法的结构都是：类上加一个注解（让类被扫描到）＋ 方法上加 @Bean（让返回值进容器）；
    //   区别是 Spring 会不会给这个配置类额外生成一个 CGLIB 子类代理：
    //
    //     full 模式 = @Configuration        + @Bean  → 生成代理（@Configuration 的默认行为）
    //     lite 模式 = @Component / @Service + @Bean  → 不生成代理
    //
    //   代理的作用是拦截「对 @Bean 方法的调用」。所以在 full 模式里，配置类内部的另一个
    //   @Bean 方法去调 passwordEncoder() 时，并不会真的执行方法体，而是被代理截住、
    //   直接去容器里取已有的那个单例；而 lite 模式没有代理，这种内部调用就是普通的 Java
    //   方法调用，代码写几次就 new 出几个新对象——容器里登记了一个，调用处又冒出几个游离实例。
    //
    //   要分清影响范围：被影响的是「配置类内部互相调用 @Bean 方法」这一种场景；
    //   从容器外部注入（@Autowired）在两种模式下拿到的都是单例。
    //   我们这个类目前只有这一个 @Bean 方法、没有内部互调，所以两种写法结果一样；
    //   但规范写法是 @Configuration，避免以后往里加方法时踩坑。
    //   full 模式的约束代价：配置类不能是 final，@Bean 方法不能是 private/final，
    //   否则 CGLIB 子类覆盖不了它们。
    //   反过来，如果配置类只是一堆彼此不互调的工厂方法，可以写
    //   @Configuration(proxyBeanMethods = false) 显式关掉代理（效果等同 lite 模式），
    //   省掉 CGLIB 的启动开销。
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
