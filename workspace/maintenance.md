## 维护模式整体流程

1. 监控系统或运维脚本定期访问 `/health_check`，由 `HealthCheckController` 触发数据库连通性检查（`api/common/common-plugins/common-jwt/src/main/java/com/collaboportal/common/jwt/controller/HealthCheckController.java:17-71`）。
2. `HealthCheckServiceImpl` 通过 `HealthCheckMapper` 执行 SQL，若返回 `null` 或非 200，则视为组件异常（`api/common/common-plugins/common-jwt/src/main/java/com/collaboportal/common/jwt/service/Impl/HealthCheckServiceImpl.java:10-35`、`api/common/common-plugins/common-jwt/src/main/java/com/collaboportal/common/jwt/repository/HealthCheckMapper.java:7-19`）。
3. `HealthCheckController` 根据结果设置全局的 `MaintenanceBody.mentFlg`：成功置为 `"0"`，失败置为 `"1"`，同时把 HTTP 状态码回写给调用方，方便上层告警（同 17-71 行）。
4. `MaintenanceModeFilter` 会在每次请求时读取 `mentFlg` 并决定是否要把门户跳转到维护端口（`api/common/common-component/src/main/java/com/collaboportal/common/filter/MaintenanceModeFilter.java:23-83`）。
5. 处于维护模式时，OAuth 回调和首页入口都会被重写到备用端口（例如 `:442` 或 `:448`），以便展示运维页面或熔断某些流量（同文件 53-66 行、`api/common/common-plugins/common-jwt/src/main/java/com/collaboportal/common/jwt/utils/JwtMaintenanceUtil.java:8-29`）。

## 关键组件说明

- **MaintenanceBody（内存态 Flag）**  
  一个简单的 `static` 容器，默认值 `"0"` 表示正常；被 `HealthCheckController` 写入，也被 `MaintenanceModeFilter`、`JwtMaintenanceUtil` 读取（`api/common/common-component/src/main/java/com/collaboportal/common/model/MaintenanceBody.java:6-25`）。应用重启会重置该 Flag，所以部署脚本需要在启动后立即调用一次 `/health_check`。

- **HealthCheckController**  
  仅暴露 GET `/health_check`。调用 `healthCheckService.getHealthCheck("02")`，并根据返回的整数决定 HTTP 状态以及 `mentFlg`。异常情况下直接返回 500，保证监控能捕获（`api/common/common-plugins/common-jwt/src/main/java/com/collaboportal/common/jwt/controller/HealthCheckController.java:32-71`）。

- **MaintenanceModeFilter**  
  通过 `MaintenanceFilterConfig` 注册在 `/`, `/mr`, `/auth/callback` 等入口上（`api/common/common-starter/common-spring-boot-autoconfig/src/main/java/com/collaboportal/common/spring/common/MaintenanceFilterConfig.java:3-22`）。当 `mentFlg === "1"` 且 `Authorization-Type` 头为 `oauth2` 时，把 `CommonConfig.indexPage` 的域名后缀改成 `:442`；若是 `database` 认证则改成 `:448`。离开维护态会把 `:442` 去掉，恢复默认首页（`api/common/common-component/src/main/java/com/collaboportal/common/filter/MaintenanceModeFilter.java:45-67`）。

- **JwtMaintenanceUtil**  
  OAuth 回调 URL 统一经由 `resolveCallbackUrl()` 生成。维护模式时在 `collaboportalBaseurl` 末尾追加 `:442`，确保第三方 IdP 回跳到维护站点，用户看到公告或禁止登录（`api/common/common-plugins/common-jwt/src/main/java/com/collaboportal/common/jwt/utils/JwtMaintenanceUtil.java:12-23`）。

## 触发与恢复

- **触发方式**：数据库或其它关键依赖异常时，`health_check` 查询会返回非 200（例如 500），因此 `MaintenanceBody` 被置为 `"1"`。也可以在运维脚本中手动调用内部 API 把 Flag 设置为 1（例如执行 `/health_check` 并返回自定义错误码）。
- **恢复方式**：恢复数据库 / 后端依赖后，再次确保 `/health_check` 返回 200；控制器会自动把 Flag 切回 `"0"`，过滤器与 JWT 工具随即恢复默认端口。

## 前端体验

- 前端接入层目前在 `HttpHelper.catchError()` 中只把 `status >= 500` 的响应映射为内部码 `'500'`，不会自动跳转到维护页（`ui/src/api/impl/httpHelper.ts:198-207`）。因此：
  1. 当后端通过维护端口提供静态公告页时，浏览器会直接加载该站点。
  2. 若仍返回 JSON 错误，前端会得到 `'500'`，可在统一的错误展示里提示“系统维护中”。
- Router 中仍保留 `Paths.MAINTENANCE`，但默认未挂载到可访问路由；如需在单页应用内展示自有维护页，可以重新启用 `router/index.ts` 中被注释掉的路由，并在 `catchError` 里 `router.push({ name: Names.MAINTENANCE })`。

## 运维建议

1. **配合监控**：把 `/health_check` 纳入外部探活（如 ALB/ELB、Pingdom 等），一旦失败即自动触发流量切换，保证 `mentFlg` 在几秒内就绪。
2. **明确端口用途**：`oauth2 → :442`、`database → :448` 是硬编码的。请在 DNS / 反向代理中为这两个端口配置对应站点或重定向，否则用户可能看到 404。
3. **发布流程**：部署前先访问 `/health_check` 并确认状态；部署期间若需要人工维护，可暂时把数据库查询结果调成非 200，运维完成后恢复数据库即可。
4. **日志监控**：`MaintenanceModeFilter` 会在切换时输出 INFO 日志，结合 `HealthCheckController` 的日志可追踪维护状态变化，便于审计和问题排查。
