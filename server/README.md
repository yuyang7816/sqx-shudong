# 树洞服务端

基于 Spring Boot 2.6.11 + MyBatis-Plus 的后端。完整说明见仓库根目录 [README.md](../README.md) 与 [docs/服务端-运行教程.md](../docs/服务端-运行教程.md)。

## 快速启动

1. 创建数据库 `shudong`，导入根目录 `db/shudong.sql`
2. 修改 `src/main/resources/application-dev.yml` 中的 MySQL 账号密码
3. 确认 `application.yml` 中 `spring.profiles.active` 为 `dev`
4. 运行 `com.sqx.SqxApplication`，或：

```bash
mvn clean package -DskipTests
mvn spring-boot:run
```

成功标志：控制台打印「树洞项目启动成功」。

- 端口：`8416`，上下文：`/sqx_fast`
- Swagger：http://127.0.0.1:8416/sqx_fast/swagger-ui.html

若依赖本地 jar `ilb/jave-1.0.2.jar`，可按需执行：

```bash
mvn install:install-file -Dfile=ilb/jave-1.0.2.jar -DgroupId=it.sauronsoftware -DartifactId=jave -Dversion=1.0.2 -Dpackaging=jar
```
