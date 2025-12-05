# Base64 参数编解码方案记录

## 1. 背景与目标
- 依据 `Agent.md` 要求，前端在发出请求前需要将 **所有参数和值** 统一转换为 Base64URL，后端在进入业务逻辑前统一解码，保证业务层完全无感知。
- 方案必须覆盖 Query、JSON Body、表单（含 `FormData` 文本字段）、数组/对象嵌套以及布尔/数字类型；同时需要提供灰度开关与兼容策略，让旧客户端或第三方调用仍可发送明文。

## 2. 前端实现（Vue + Axios）
- **统一拦截入口**：所有请求共用的 `axiosClient` 在 `ui/src/api/impl/axiosClient.ts` 注册 request interceptor：
  - 通过 `shouldEncode(url)`（`ui/src/config/featureFlags.ts`，读取 `assets/config.json` 与 `.env`）判断当前 URL 是否需要编码，可按接口前缀灰度。
  - 当命中时，递归遍历 `config.params`（含 `URLSearchParams`）、JSON/对象/数组、`FormData` 文本字段，对每个叶子节点调用 `toBase64Url()`。非字符串的数字/布尔/Date 会先转字符串或 ISO，再编码；二进制 `FormData` 保持原样。
  - `HttpHelper#createNoEmptyParam`（`ui/src/api/impl/httpHelper.ts`）只负责剔除 `null/undefined/''`，不再自行编码，保证 GET/POST/PUT/DELETE 以及 `getFile` 行为一致。
- **诊断与兼容**：
  - 若发生编码则自动加 `X-Encoded-With: base64url`，开发模式附带 `X-Plain-Preview`（截断的原始参数快照），方便后端排查；未命中或没有可编码字段时这些头会被移除。
  - 通过配置关闭开关即可让所有数据以明文发送，旧接口无需修改即可共存。

## 3. 后端实现（Spring Boot 3）
- **Filter 注册**：`Base64FilterConfig`（`api/common/common-starter/common-spring-boot-autoconfig/src/main/java/com/collaboportal/common/interceptor/impl/Base64FilterConfig.java`）把 `Base64DecodingFilter` 以 `Ordered.HIGHEST_PRECEDENCE` 作用于 `/*`，确保所有请求先解码再进入 Spring MVC。
- **请求包装与解码**：`Base64DecodingFilter` 使用 `Base64DecodedRequestWrapper` 包裹原始 `HttpServletRequest`：
  - 在构造函数中遍历 `request.getParameterMap()`，对每个值调用 `Base64Utils.decode()`，生成不可变的 `decodedParams`，并覆写 `getParameter*` 家族方法。
  - 当 `Content-Type` 含 `application/json` 时，读取 body → 构造 `JsonNode` → 深度遍历对象/数组，将所有文本节点替换为解码值，再序列化为 `decodedBody`，覆写 `getInputStream()/getReader()` 返回解码后的 JSON。
- **容错策略**：`Base64Utils.decode()` 采用 `Base64.getUrlDecoder()`，若解码抛 `IllegalArgumentException` 或结果包含替换字符 `\uFFFD`，则直接返回原始字符串，保证第三方/灰度接口仍能传明文；非 JSON 的 body 及 `FormData` 文件流保持不动。

## 4. 前后端协同与验证要点
- **接口覆盖一致**：前端递归编码+后端递归解码都以“叶子节点”为粒度，因此新增字段/嵌套结构无需改动业务代码即可传输；数组顺序与对象键被保留。
- **灰度/降级**：通过 `RequestEncoding.base64`/`targets` 与环境变量，可只对部分路径启用；后端解码具备自动回退能力，所以前端开关关闭时不会解码失败。
- **诊断互通**：`X-Encoded-With` 标识可供后端日志或过滤器判断是否收到编码数据，`X-Plain-Preview` 仅在 Dev 时可选解析，以便验证 Base64 ↔ 明文对照。
- **待验证项**：
  1. 针对大对象/深层数组的性能（需在 QA 环境评估编码/解码开销）。
  2. Multipart 上传场景：确认只编码文本字段，文件流保持可读。
  3. 未启用编码时的回退路径（确保 `Base64Utils` 输出原值，Controller 仍能接收明文）。

借助上述机制，实现了 Agent.md 中“前端统一编码、后端统一解码、业务无感知”的 Base64 参数传输链路，并提供可运维的开关与监控切入点。

## 患者ID情報画面セッションタイムアウト後の一覧遷移でシステムエラーが出る理由

- **事象整理**：  
  1. 患者ID情報新規登録（`currentMode === registerMode`）画面に入ったままセッションタイムアウト。放置後に「一覧」ボタンを押すとシステムエラー画面へ遷移。  
  2. 患者ID情報閲覧画面（`viewMode`）でも同様。  
  3. 患者ID情報修正画面（`updateMode`）も同様。  
  いずれも “一覧ボタン押下 → 即座にERROR.vue が表示される” という結果になる。
- **フロー**：  
  - 一覧画面へ戻る処理はモードによって `backToList` → `router.push({ name: PatientIdList })` または破棄確認ダイアログ→ `toPatientList()` 経由で行われる（`ui/src/page/PatientIdInput.vue:1268-1320`）。この時点ではまだ API を叩かない。  
  - しかし遷移先の `PatientIdList.vue` は `onMounted` で `getProjectNameList()` → `apiGetProjectNames.get()` を即座に実行し、レスポンスが `200` でない場合に `snackbar.showIfNetworkError` を呼ぶ前に `ApiModelBase.judgeErrorCode` が介入する（`ui/src/page/PatientIdList.vue:804-833` + `ui/src/api/impl/apiModel.ts:70-119`）。  
- **セッション切れ時の挙動**：  
  - タイムアウト後でもブラウザの `getAuth()` には古い JWT が残っているため、`HttpHelper.checkToken`（`ui/src/api/impl/httpHelper.ts:90-122`）は true を返す。  
  - そのままバックエンドへ `GET /api/project_name` を送ると、サーバー側セッションが失効しているため Http ステータス 500（または 401/500 系）で返される。`HttpHelper.catchError`（同ファイル:130-205）がこれを `nb_err_cod='500'` に変換して `ApiModelBase` に渡す。  
  - `ApiModelBase.isGoErrorPage` は `'500'` を検知すると即 `redirectError(nb_err_cod)` を呼び出し（`ui/src/util/redirects.ts:5-17`）、`Error.vue` に遷移させる。これが “一覧ボタンを押した瞬間にシステムエラー” と見える原因。  
- **3つのモードがすべて該当する理由**：モード別の違いは「一覧ボタン押下時に破棄確認ダイアログを出すかどうか」だけで、最終的には全て `router.push({ name: PatientIdList })` を実行する。そのため、PatientIdList の初期 API が失敗すればどのモードでも同じエラー遷移になる。  
- **対処案**：  
  1. セッション失効を検出したら `redirectLogin()`（`ui/src/util/redirects.ts:19-33`）へ飛ばすなど、`nb_err_cod='401'/'500'` の扱いを統一して “エラー画面” ではなく “再ログイン/セッション再取得” を促す。  
  2. `HttpHelper.catchError` が 401 を返した場合は `ApiModelBase.isGoLoginPage` を用意してログインへリダイレクトする。  
  3. 一覧画面の初期ロード API を `Promise.allSettled` で握り、通信失敗時にスナックバー＋ログインボタンを提示するなど UX を改善する。  
  4. 破棄確認ダイアログでセッション有効性チェックを行い、失効していればその場でログイン画面へ誘導してから一覧へ戻る。

## AuthToken 失效时统一重定向逻辑

- **现状问题**：多个页面（患者ID列表、患者ID信息输入、SP 状况等）在 AuthToken 过期或后端会话超时时，只是收到 `nb_err_cod='401'/'500'` 并直接跳到系统错误页，导致用户误以为是系统异常。  
- **目标**：当检测到 AuthToken 已失效（包括 Cookie 中没有 token、或后端返回 401/403/440 等认证错误）时，立即跳转各自对应的登录入口，而不是继续在当前页面抛错。  
- **统一策略**：  
  1. 在 `HttpHelper.checkToken` 中若 `getAuth()` 为空，直接调用 `redirectLogin()`（`ui/src/util/redirects.ts:19-33`），而不是返回虚假的 `nb_err_cod='401'`。  
  2. `HttpHelper.catchError` 对 401/403/440 等认证类状态码赋值特殊的 `nb_err_cod`（例如 `'401'`），并由 `ApiModelBase.judgeErrorCode` 调用 `redirectLogin()`。可新增 `isGoLoginPage(code)` 分支，优先级高于 `isGoErrorPage`。  
  3. 登录入口依据用户区分：  
     - 医疗机构/Collabo 用户：`redirectLogin()` 会依据 `isTok()` 判定，Tok 用户通过 `window.location.origin + '/auth/logout'`，其他用户跳转 `Names.SHN_LOGIN`。  
     - 社内/得意先用户：同样通过 `isTok()`/角色等信息分发到不同的登录路由。  
     - 如果未来扩展 TOK/SHN 以外的入口，可新增参数 `redirectLogin(target: 'local' | 'collabo')` 并在各调用点带上租户信息。  
  4. 对依赖 `fetch` 的 util（例如 `performLogout`、`resolveCollaboLogoutUrl`）也应在捕获 401 后调用 `redirectLogin()`，避免静默失败。  
- **代码落点建议**：  
  - `ui/src/api/impl/apiModel.ts`：新增 `private isGoLoginPage(code: ErrorCode): boolean`，检测 `'401'|'403'`，并在 `judgeErrorCode` 最前面调用 `redirectLogin()`。  
  - `ui/src/api/impl/httpHelper.ts`：`catchError` 中 `axiosError.response.status === 401` 时直接返回 `nb_err_cod='401'`；`checkToken` 里若 token 缺失则调用 `redirectLogin()` 并抛出 `Promise.reject()` 中断后续流程。  
  - 组件层：对 `snackbar.showIfNetworkError` 返回 false 的场景，若 `nb_err_cod === '401'` 可展示“セッションが切れました。再ログインしてください。”并提供按钮。  
- **预期效果**：任何 API 请求一旦检测到认证失效，就会立即跳转登录页面或显示友好的提示，用户不会反复看到系统错误页。同时避免多处重复判断，便于日后统一维护登录入口。***
