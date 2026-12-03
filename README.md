# simple_template

基于 **Spring Boot 3 + Spring Security + JWT + MyBatis + MySQL + Redis** 的后端单体项目模板，开箱即可用于新项目起盘。

内置内容：

- 无状态 JWT 认证（`Authorization: Bearer <token>`），Token 过期后基于 Redis 自动续期
- Spring Security 白名单配置（接口文档、登录、测试接口免认证）
- MyBatis（`@MapperScan` + `classpath:mapper/*.xml`）与统一返回体 `R`
- 全局异常处理 `ExceptionAdvice`、自定义异常 `OwnException`
- XSS 请求包装器（`XssFilter` + `XssHttpServletRequestWrapper`，经 `@ServletComponentScan` 注册生效，排除文档等静态资源路径）
- Redis 序列化配置（`StringRedisSerializer`）
- Knife4j（OpenAPI 3）接口文档
- 多环境配置文件（`dev` / `pro`）与 `spring-boot-devtools` 热重启

---

## 1. 版本要求

### 1.1 运行环境

| 组件 | 要求版本 | 说明 |
| --- | --- | --- |
| JDK | **17+**（推荐 17） | `pom.xml` 中 `java.version=17`，Spring Boot 3 必须 JDK 17 起 |
| Maven | **3.6.3+**（推荐 3.9.x） | 也可直接用项目自带的 `mvnw` / `mvnw.cmd`，无需本机安装 Maven |
| MySQL | **8.0+**（模板用 8.0.41 导出） | 建表脚本用了 `json`、`enum` 字段，5.7 可跑但 8.0 更稳妥 |
| Redis | **6.0+**（任意 5.x 之后的版本均可） | 用于存放 Token、图形/短信验证码 |
| 操作系统 | Windows / macOS / Linux | 无特殊依赖 |

### 1.2 主要依赖版本

| 依赖 | 版本 | 用途 |
| --- | --- | --- |
| `spring-boot-starter-parent` | 3.2.4 | Spring Boot 版本 |
| `spring-boot-starter-web` | 3.2.4 | Web MVC |
| `spring-boot-starter-security` | 3.2.4 | 安全框架 |
| `spring-boot-starter-data-redis` | 3.2.4 | Redis（Lettuce 客户端） |
| `spring-boot-starter-jdbc` / `spring-boot-starter-aop` | 3.2.4 | JDBC、AOP |
| `spring-boot-starter-validation` | 3.2.4 | 参数校验（`@Valid`） |
| `mybatis-spring-boot-starter` | 3.0.5 | MyBatis |
| `druid-spring-boot-3-starter` | 1.2.21 | 数据库连接池 |
| `mysql-connector-j` | 由 Boot 管理（8.3.0） | MySQL 驱动 |
| `knife4j-openapi3-jakarta-spring-boot-starter` | 4.5.0（内含 springdoc 2.3.0） | 接口文档 |
| `jjwt-api` / `jjwt-impl` / `jjwt-jackson` | 0.11.5 | JWT |
| `hutool-all` | 5.4.0 | 工具类 |
| `lombok` | 1.18.32 | 简化实体 |
| `spring-boot-devtools` | 3.2.4 | 热重启 / LiveReload（35729 端口） |

---

## 2. 目录结构

```text
simple_template
├── files/sql/template.sql                 # 建库建表脚本（含初始权限/角色数据）
├── pom.xml
├── mvnw / mvnw.cmd                        # Maven Wrapper
└── src/main
    ├── java/com/example/simple_template
    │   ├── SimpleTemplateApplication.java  # 启动类（@MapperScan）
    │   ├── common/util                     # JwtUtil、R、HashUtil、Methods
    │   ├── config                          # SecurityConfig、RedisConfig、Knife4jConfig、ExceptionAdvice
    │   │   ├── filter/TokenAuthenticationFilter.java
    │   │   └── xss/                        # XssFilter、XssHttpServletRequestWrapper
    │   ├── controller                      # UserController、testController
    │   ├── db/{dao,dto,entity,vo}          # DAO / 表单 / 实体 / 视图对象
    │   ├── enumeration / exception / service
    └── resources
        ├── application.yml                 # 主配置（只管 profile、日志）
        ├── application-dev.yml             # 开发环境：7777 端口，context-path=/property-api
        ├── application-pro.yml             # 生产环境：8888 端口，context-path=/emos-wx-api
        └── mapper/TpUserDao.xml            # MyBatis XML
```

---

## 3. 启动步骤

### 步骤 1：准备数据库

启动 MySQL，创建库并导入脚本：

```sql
CREATE DATABASE IF NOT EXISTS `property` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

```bash
mysql -uroot -p property < files/sql/template.sql
```

> 注意：`files/sql/template.sql` 里的建表语句本身不带 `CREATE DATABASE` / `USE`，
> 而 `application-dev.yml` 默认连的是 **`property`** 库（不是 `template` 库）。
> 上面命令已把数据导入 `property` 库；若想用别的库名，记得同步改配置。

### 步骤 2：准备 Redis

```bash
redis-server            # 或通过 Docker：docker run -d -p 6379:6379 redis:7
```

开发环境默认要求 Redis 有密码 `123456`（见 `application-dev.yml`）。如果本机 Redis 没设密码，把该行删掉即可。

### 步骤 3：修改开发环境配置

编辑 `src/main/resources/application-dev.yml`，把数据库账号、密码、Redis 密码改成你本机的：

```yaml
spring:
  datasource:
    druid:
      url: jdbc:mysql://localhost:3306/property?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai
      username: root
      password: 你的密码
  data:
    redis:
      host: localhost
      port: 6379
      password: 你的Redis密码   # 无密码则删除此行
```

### 步骤 4：启动项目

方式一，命令行（使用自带 Wrapper，无需安装 Maven）：

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

方式二，IDE：用 IntelliJ IDEA 打开项目（等待 Maven 依赖下载完成），
运行 `com.example.simple_template.SimpleTemplateApplication#main`。

启动成功的日志：

```text
Tomcat started on port 7777 (http) with context path '/property-api'
Started SimpleTemplateApplication in xx seconds
```

### 步骤 5：验证

| 用途 | 地址 |
| --- | --- |
| 测试接口（免认证，POST） | <http://127.0.0.1:7777/property-api/test/sayHello> |
| **Knife4j 文档（推荐）** | <http://127.0.0.1:7777/property-api/doc.html> |
| 原生 Swagger UI | <http://127.0.0.1:7777/property-api/swagger-ui/index.html> |
| OpenAPI JSON | <http://127.0.0.1:7777/property-api/v3/api-docs> |

> 所有路径都必须带 context-path 前缀 `/property-api`，否则 404。

---

## 4. 认证与接口调用示例

0. 测试接口（免认证，POST JSON）：

```bash
curl -X POST "http://127.0.0.1:7777/property-api/test/sayHello" \
  -H "Content-Type: application/json" \
  -d '{"name":"world"}'
```

1. 获取验证码（验证码写入 Redis，模板里固定为 `123456`，短信通道待接入）：

```bash
curl "http://127.0.0.1:7777/property-api/user/sendCaptcha?tel=13800000000"
```

2. 手机号 + 验证码登录，返回 token 与权限集合（用户不存在时自动注册）：

```bash
curl -X POST "http://127.0.0.1:7777/property-api/user/loginWithTel" \
  -H "Content-Type: application/json" \
  -d '{"tel":"13800000000","captcha":"123456"}'
```

3. 携带 token 访问受保护接口：

```bash
curl "http://127.0.0.1:7777/property-api/你的接口" -H "Authorization: Bearer <token>"
```

免认证白名单见 `SecurityConfig`：`/test/**`、`/user/**`、`/doc.html`、`/swagger-ui.html`、`/swagger-ui/**`、`/v3/api-docs/**`、`/webjars/**`、`/swagger-resources/**`，其余请求一律需要认证。

---

## 5. 关键配置说明

| 配置项 | 位置 | 说明 |
| --- | --- | --- |
| `spring.profiles.active` | `application.yml` | 默认 `dev`，切换环境改这里或启动参数 `--spring.profiles.active=pro` |
| `server.port` / `server.servlet.context-path` | `application-{env}.yml` | dev=`7777` + `/property-api`；pro=`8888` + `/emos-wx-api` |
| `template.jwt.expire` | `application-dev.yml` | JWT 有效期（**秒**） |
| `template.jwt.cacheExpire` | `application-dev.yml` | Token 续期缓存在 Redis 中的有效期（**天**） |
| `project.login.expire` | `application-dev.yml` | 验证码在 Redis 中的有效期（**分钟/天**，按代码里的 `TimeUnit` 使用） |
| `mybatis.mapper-locations` | `application-{env}.yml` | `classpath:mapper/*.xml`，新增 XML 放 `src/main/resources/mapper` |

---

## 6. 打包与部署

```bash
# 打包（跳过测试）
mvnw.cmd clean package -DskipTests      # Windows
./mvnw clean package -DskipTests        # macOS / Linux

# 运行
java -jar target/simple_template-0.0.1-SNAPSHOT.jar --spring.profiles.active=pro
```

生产前请修改：数据库/Redis 账号密码、`application-pro.yml` 中的端口与 context-path（当前为遗留的 `/emos-wx-api`）。

---

## 7. 常见问题

| 现象 | 原因 / 处理 |
| --- | --- |
| 打开 `.../property-api/swagger-ui.html` 报 403 | 该地址是重定向入口，需在白名单内。本模板已在 `SecurityConfig` 中加入 `/swagger-ui.html`，请确认已重启；也可直接访问 `doc.html` |
| 文档地址 404 | 少了 context-path `/property-api`，或访问了不存在的 `/swagger-ui.html`（springdoc 2.x 真实页面是 `/swagger-ui/index.html`） |
| 启动报 `Communications link failure` / `Access denied` | MySQL 未启动、库名不是 `property`、或账号密码未改 |
| 启动报 Redis 连接失败 / `NOAUTH` | Redis 未启动，或 `spring.data.redis.password` 与本机不一致 |
| `Table 'xxx.tp_user' doesn't exist` | 没有导入 `files/sql/template.sql`，或导入的库与配置不一致 |
| 重启后旧 token 全部失效 | `JwtUtil` 使用 `Keys.secretKeyFor()` 在启动时随机生成密钥。需要跨重启有效时，把密钥改成配置项（如 `template.jwt.secret`）并保存 |
| 端口 7777 被占用 | 改 `server.port`，或结束占用进程 |
| 修改 Java 代码后自动重启刷屏 | `spring-boot-devtools` 的热重启行为，可用 `spring.devtools.restart.enabled=false` 关闭 |

---

## 8. 备注

- `XssFilter` 通过 `@WebFilter` 声明，启动类上的 `@ServletComponentScan("com.example.simple_template.config.xss")` 负责把它注册到 Servlet 容器；排除路径判断基于 `request.getServletPath()`（不含 context-path），新增 `@WebServlet` / `@WebListener` 若放在该包外需一并纳入扫描范围。
- `XssFilter` 只对顶层字符串做转义，且仅在 `Content-Type` 恰为 `application/json` 时包装请求体；请求体是 JSON 数组（`[...]`）时会解析失败，如有此类接口请扩展排除规则或改用 JSON 树遍历过滤。
- `application-pro.yml` 是从其它项目复制而来，其中 `emos.*`、`wx.*` 配置本模板未使用，按需清理。
- 验证码目前固定为 `123456`，短信/邮件通道留有 `TODO`，上线前务必替换为真实发送逻辑。
