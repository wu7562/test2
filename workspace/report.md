
4. **错误页「戻る」按钮为何会触发登出**  
   - `ui/src/page/Error.vue` 中的 `<c-btn text="戻る">` 绑定了 `@click="onclickBack()"`（见第 12 行），点击按钮不会回退浏览历史，而是调用 `onclickBack`。  
   - `onclickBack`（同文件第 47-51 行）根据 `getAuthLoginTenant()` 取得的租户类型决定登出目标：Collabo 租户会通过 `resolveCollaboLogoutUrl()` 读取系统参数并缓存 `logout_url`，其他租户则保持 `undefined`。之后无论目标是什么，都会调用 `performLogout(target)`。  
   - `getAuthLoginTenant` 的判断依据：函数定义在 `ui/src/util/cookies.ts:738-770`。它会解析登录 Cookie 中的 AuthToken（JWT），从 payload 的 `token_type`/`tokenType` 字段读取签发方标识，并通过 `TOKEN_TYPE_TENANT_MAP` 映射——`collabo-user-token-generator` 映射成 `'collabo'`，`epl-user-token-generator` 映射成 `'local'`，未匹配则返回 `'unknown'`。即便 Cookie 自身没有“tenant”字段，只要 JWT 像你提供的样例那样包含 `"token_type": "collabo-user-token-generator"`，组件就会视其为 Collabo 租户，随后执行调用 DRS API、加载 Collabo logout URL 等路径。  
   - **Collabo URL 是如何传入的**：`resolveCollaboLogoutUrl`（`ui/src/page/Error.vue:105-110`）会在本地还没有缓存 Collabo URL 时调用 `fetchCollaboLogoutUrl`。这个方法通过注入的系统设置 API（`GetSystemSettingsImpl`）读取 `logout_url` 字段，并保存在 `collaboLogoutUrl` ref 中（`ui/src/page/Error.vue:91-104`）。`onclickBack` 将该 ref 返回的字符串作为 `performLogout` 的入参 `target`（`ui/src/page/Error.vue:47-51`），因此“传入 Collabo URL”指的是把这个字符串参数传给 `performLogout(target)`。  
   - **租户类型如何影响登出目标**：`loginTenant` 在脚本 setup 顶部初始化为 `ref<LoginTenant>(getAuthLoginTenant())`（`ui/src/page/Error.vue:35`），即读取登录 Cookie 中的 tenant 标志。`onclickBack` 判断 `loginTenant.value === 'collabo'` 时才调用 `resolveCollaboLogoutUrl`，否则保持 `undefined`。最终 `performLogout` 收到 `undefined` 时会走默认 `/auth/logout`，收到 Collabo URL 时会在重定向前额外通知后端。  
   - **`performLogout` 内部的差异化处理**：实现位于 `ui/src/util/logout.ts:50-68`。无论入参如何都会执行：清除 Cookie（`deleteCookiesWhenLogout()`）、清空 `sessionStorage`/`localStorage`、遍历 `CacheStorage` 并删除所有 key。之后构造默认的 `LOGOUT_ENDPOINT`（`https://<当前域名>/auth/logout`）并与传入参数进行对比：  
     - 入参为空或与默认端点相同 → 直接 `window.location.assign(defaultTarget)`。  
     - 入参为 Collabo URL → 先调用 `requestBackendLogout()`（`ui/src/util/logout.ts:35-48`）对默认端点发起带 Cookie 的 `GET` 请求，确保后端会话被清掉，再 `window.location.assign(target)` 跳转到 Collabo IdP 的登出页面。  
   - **Collabo logout URL 的获取与传参是否统一**：两个入口都依赖同一个系统设置 API（`GetSystemSettingsImpl`）与 `logout_url` 字段，只是触发时机不同。  
     - Header：在 `onMounted` 中调用 `getSystemSettings()`，成功后把 `logoutUrl.value = res.logout_url || ''`（`ui/src/components/view/SPHeader.vue:420-475`），并在 `logoutCollaboAction` 里直接使用该 ref 作为 `performLogout(target)` 的参数（同文件第 330-334 行）。  
     - 错误页：通过 `fetchCollaboLogoutUrl` 注入同一 API，且只在 `loginTenant === 'collabo'` 时执行；若返回有效 `logout_url` 就写入 `collaboLogoutUrl`（`ui/src/page/Error.vue:91-104`），由 `resolveCollaboLogoutUrl` 返回并传入 `performLogout(target)`（同文件第 47-51、105-110 行）。  
     - 因此数据来源与参数格式完全一致：都是字符串 URL，通过 `performLogout` 的 `redirectUrl?: string` 形参传递。差异仅在于 header 预先缓存、错误页懒加载。若系统设置返回空值，两处都会回落到默认 `/auth/logout`。  
   - **与常规「ログアウト」按钮的关系与差异**：页眉组件 `SPHeader` 会根据 `getAuthLoginTenant()` 计算 `logoutMenuKey`，Collabo 租户绑定 `logoutCollaboAction`，其他租户绑定 `logoutLocalAction`（`ui/src/components/view/SPHeader.vue:132-214`）。这两个 action 分别调用 `performLogout(target)` 和 `performLogout()`，与错误页共用同一个工具函数。  
     - Header 菜单里的“ログアウト”先经过 `createActionItem` 的确认逻辑；若某些页面需要“破棄确认”，会弹出对话框让用户确认再执行 `performLogout`（`ui/src/components/view/SPHeader.vue:260-320`）。  
     - `LogoutConfirmDialog` 组件（`ui/src/components/view/LogoutConfirmDialog.vue:1-52`）也仅仅在 OK 时调用 `performLogout()`，因此它和错误页的按钮共享清理流程，只是没有 Collabo 目标参数。  
     - 错误页的「戻る」没有确认流程，且会在 Collabo 租户时传入 `logout_url`；Header 或弹窗按钮则根据当前页面/租户决定是否需要确认以及是否传入 Collabo URL。总体来看，三者动作的核心相同（都调用 `performLogout` 清理本地状态并跳转），区别在于触发条件、是否传参以及是否先提示用户。

5. **患者ID一覧でセッションタイムアウト後に検索/新規作成を押すとどうなるか**  
   - 再現手順：①患者ID一覧で条件を入れて検索し、一覧にデータが表示された状態で放置する。②セッションタイムアウトが発生した後、再度「検索」ボタンを押す。③表示が消えた状態で「新規登録」を押す。  
   - 検索結果が消える理由：`onSearchClick`（`ui/src/page/PatientIdList.vue:726-730`）の先頭で常に `clearSearchResult()` を実行し、`searchResultList`／カウンタ類を空にしてから API を呼んでいる。タイムアウト後は `HttpHelper.checkToken`（`ui/src/api/impl/httpHelper.ts:90-122`）が `getAuth()` の空判定か、もしくはバックエンドからの `401/500` 応答を `nb_err_cod` に詰めて返すため、`patientListSearch` の `if (res.nb_err_cod !== '200') return`（`ui/src/page/PatientIdList.vue:654-666`）で早期リターンし、再描画用データは空のまま。結果として「検索」直後に一覧が非表示になる。  
   - 新規登録でシステムエラーになる理由：`toPatientInput`（同ファイル:733-742）が遷移先に移ると、`PatientIdInput.vue` の `onMounted`（`ui/src/page/PatientIdInput.vue:874-901`）が `getInputControl`・`getProjectNameList` など複数 API を即時叩く。セッション切れの状態では最初の API 呼び出しで `nb_err_cod='500'`（サーバー側がセッションエラーを 500 として返す構成）になり、`ApiModelBase.judgeErrorCode`（`ui/src/api/impl/apiModel.ts:70-119`）が `redirectError` を実行する。その結果、患者ID入力に入る代わりにエラー画面へリダイレクトされる。  
   - 対策の方向性：①検索ボタン押下時は API 応答が `200` であることを確認してから一覧をクリア/再描画する（例：`patientListSearch` から成否を返し、失敗時は `searchResultList` を維持）。②`nb_err_cod` が `401/302` の場合はログインへ誘導するか、セッション再取得ダイアログを出す。③患者ID入力の初期 API でも `401/500` を受けたら即座にログイン誘導する等、タイムアウト後の UX を改善する。
