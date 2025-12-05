# Logout 实现说明

## 1. 登录上下文判定（`ui/src/util/cookies.ts`）
- **JWT 解码工具**  
  - 新增 `AuthTokenPayload` 类型与 `decodeAuthTokenPayload()`，对 `AuthToken` (`cookie: AuthToken`) 的第二段进行 Base64URL 解码，容忍 `-/_`、缺失 padding 等情况。  
  - 将解析结果缓存于帮助函数中，调用方只需关注字段读取，避免重复手写解码逻辑。
- **租户判定**  
  - `getAuthLoginTenant()` 读取 payload 中的 `token_type`（兼容驼峰），通过 `TOKEN_TYPE_TENANT_MAP` 映射到 `local / collabo / unknown`。  
  - 当前映射：`collabo-user-token-generator → collabo`，`epl-user-token-generator → local`，其余默认为 `unknown`。
- **角色与公共访问**  
  - `getAuthRole()` 现在直接取自 payload 的 `role` 字段，无值时返回 `0`。  
  - `getAuthTokenPayload()` 作为公共 API 暴露，便于其他模块检查更多声明（如 `projectId`、`projectIds` 等），保证“一次解码，多处复用”。

## 2. 登出策略分步说明

### 步骤 1：识别登录来源
- `SPHeader` 初始读取 `loginTenant = getAuthLoginTenant()`，区分 `local` 与 `collabo`。
- 根据租户决定菜单中挂载 `logoutLocal` 还是 `logoutCollabo`，保证用户只看到与自身认证方式匹配的按钮。

### 步骤 2：请求系统设置
- 组件挂载时调用 `GetSystemSettingsImpl`（真实后端 `/system_setting`）。
- 后端 `SystemSettingsController` 会从配置拼接 `logout_url = URL_LOGOUT + "?returnTo=" + collaboportal_baseurl + "&client_id=" + collaboportal_client_id_web`，同时返回 `pass_change_url`。
- Collabo 租户必须拿到 `logout_url` 才允许继续；本地租户缺失该字段仍可登录。

### 步骤 3：执行本地清理
- 不论哪种租户，点击登出后都会调用 `performLogout()`，其内部顺序：
  1. 删除业务 cookie（`deleteCookiesWhenLogout()`）
  2. 清空 `sessionStorage` / `localStorage`
  3. 清理 `caches`（PWA 缓存）
- 这样可防止残留令牌或缓存数据被后续会话复用。

### 步骤 4：后端注销请求（本地/Collabo 共同步骤）
- `performLogout()` 会向 `/auth/logout` 发送 `GET`（`credentials: include`）以让服务器侧 session 失效。
- 若传入了 `target`（Collabo 场景），在收到响应后继续下一步；若没有，则直接停留在 `/auth/logout` 页面。

### 步骤 5（本地）：停留在系统首页
- 本地账号没有外部 IdP，`/auth/logout` 完成后端 session 置空后会通过 `AuthorizationController#getLogoutMethod` 重定向到 `ConfigManager.getConfig().getIndexPage()`，用户回到系统首页或登录页，流程结束。

### 步骤 5（Collabo）：跳转 IdP
- 仅当 `loginTenant === 'collabo'` 且 `logout_url` 有值时执行：
  - 目标 URL 由后端统一拼接，参数包含 `returnTo`（回到本系统的 URL）与 `client_id`。
  - 浏览器 `window.location.assign(target)`，通知 Collabo IdP 终止其会话。
- 如果 Collabo 租户缺少 `logout_url`（配置异常），我们会跳转到错误页，提示用户联系管理员。

### 步骤 6：菜单复用与权限
- `authRole = getAuthRole()` 控制业务菜单（例如只有拥有 bit4 的角色才出现“依赖输入”）。
- 即使用户通过不同 `MoveURL` 深链进入，`App.vue` 也会基于相同 role + tenant 重新计算导航与登出策略，维持一致体验。


## 3. 系统设置防护（`SPHeader#getSystemSettings`）
- **状态初始化**  
  - 组件加载时读取 `authRole = getAuthRole()` 与 `loginTenant = getAuthLoginTenant()`，在 `ref` 中保存，供菜单渲染、权限判断共享。  
  - 通过 `computed logoutMenuKey` 对“当前租户需要哪种登出按钮”做单点决策；watcher 监听 `loginTenant` 变化并重建菜单，确保任何入口变动都能实时反映。
- **菜单统一渲染**  
  - `buildMenuKeys()` 不再硬编码 `logoutCollabo`，而是将 `logoutMenuKey` 注入 `baseMenu` 映射，路由模式仅决定业务项（依赖输入/状况列表），登出项完全取决于租户。  
  - `hasDeliveryInputRole()` 也改用真实 role 计算（以前写死 `role = 4`），避免权限漂移。
- **logoutLocalAction**  
  - 直接调用 `performLogout()`，内部顺序：`deleteCookiesWhenLogout()` → `clearWebStorage()` → `clearCacheStorage()` → `window.location.assign(window.origin + '/auth/logout')`。  
  - 若当前页面已指向 `/auth/logout`，不再重复请求，从而保持本地数据库登录的最短退出路径。
- **logoutCollaboAction**  
  - 取系统设置的 `logout_url` 作为 `target`，在调用 `performLogout(target)` 前进行 trim 判空。  
  - `performLogout(target)` 逻辑：先做上述清理，再请求 `/auth/logout`（GET, include credentials），最后将 `window.location` 指向外部 IdP（带 `returnTo` 参数）。  
  - 若 `logout_url` 缺失且租户为 Collabo，则引导到错误页 (`/error`) 以提示配置异常，避免静默失败；本地租户则不会被该条件阻断。

## 4. 复用与导航（`ui/src/App.vue`）
- 依赖注入的 `GetSystemSettingsImpl` 返回 `pass_change_url` 与 `logout_url`。  
- 校验逻辑：`nb_err_cod === '200'` 且 `pass_change_url` 恒必需；`logout_url` 仅在 `requiresCollaboLogout === true` 时强制存在。  
- 这样既保障 Collabo 端可以正确跳转 IdP，也避免本地登录因配置空值被误判为系统错误。

- **MoveURL 解析**  
  - `extractMoveUrlFromLocation()` 支持 `?moveurl=`、`?moveUrl=` 及 hash (`#/…?moveurl=`) 三种入口，将值写回 `MoveUrl` cookie，适配 Collabo/OAuth 回跳、SPS 旧链接等场景。  
  - `normalizeMoveURL()` 统一大小写、`/#`、`/ms/#` 差异，并借助 `MOVE_URL_ALIASES` 将后端的 `/orderlist`、`/orderinput`、`/situationlist`、`/patientinfo` 映射成前端常量（`moveURL_OrderList` 等）。
- **首屏决策**  
  - `resolveAccess()` 结合 `getAuthRole()`（位掩码 16/8/4/1/2）与标准化 `moveUrl` 计算目标路由及允许访问的 path 集合；没有角色但带 `moveurl` 时，调用 `fallbackAllowedPaths()` 保障最低可访问集。  
  - 结果缓存在 `cachedAccess`，`watch(route.path)` 时若当前路径不在允许集合，则自动重定向回首屏，并沿用同一套登出策略。
- **租户一致性**  
- 因为 `SPHeader` 和 `App.vue` 都依赖 `getAuthRole()/getAuthLoginTenant()` 这套公共 API，任意页面刷新/深链都会得到相同的登录上下文：菜单权限、MoveURL 定向、登出形式保持一致，用户体验不再因为入口不同而分裂。

## 5. 当前风险与改进建议
- **前端始终调用 Stub**：`GetSystemSettingsImpl` 通过 `ApiModelBase.create()` 永远返回 `createStub()`（`ui/src/api/impl/apiModel.ts:147-154`），导致生产环境也只会拿到固定的假数据，无法读取后端 `SystemSettingsController`（`api/common/.../SystemSettingsController.java:10-36`）返回的真实 `logout_url`。应恢复 `Mode` 判断或直接返回 `new HttpHelper()`。
- **后端 `/auth/logout` 仅重定向**：`AuthorizationController#getLogoutMethod`（`api/common/common-plugins/common-oauth2/.../AuthorizationController.java:53-57`）只是 `redirect(indexPage)`，没有显式失效服务器端 session / cookie。依赖前端删除 cookie 风险较高，建议在该方法中清空 `AuthToken`、调用认证服务注销 API，确保即便前端未执行清理也不会残留会话。
