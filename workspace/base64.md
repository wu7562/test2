## 前端编码逻辑（`ui/src/api/impl/httpHelper.ts`）

- `createNoEmptyParam()` 会在所有 HTTP 动词里统一调用，先过滤掉 `null`/`undefined`/`''` 的字段，然后对剩余字段逐一调用 `encodeParamValue()`，确保**每个**参数都以 Base64URL 形式发送（279-318 行）。
- `encodeParamValue()` 规则：
  - 字符串直接做 Base64URL 包装，避免再要求调用方提前编码（303-309 行）。
  - 数字/布尔值先转成字符串再编码，保证 `"0"`/`false` 等值也能透传（310-312 行）。
  - 对象、数组等结构会 `JSON.stringify` 后编码，方便一次性打包复杂参数（313-315 行）。
- `toBase64Url()` 仍沿用 TextEncoder+btoa 的实现，替换 `+`/`/` 并去掉 padding，便于 URL/querystring 传输（321-335 行）。
- 由于所有字段都被编码，上层调用只需构造普通的 `param` 对象即可，`HttpHelper` 会统一封装。

## 后端解码逻辑

- `Base64FilterConfig` 把 `Base64DecodingFilter` 注册为最高优先级过滤器，对所有 URL 生效，保证控制器看到的永远是解码后的 `HttpServletRequest`（`api/.../Base64FilterConfig.java` 1-31 行）。
- 过滤器用 `Base64DecodedRequestWrapper` 包裹请求：
  - Query/Form 参数：遍历 `request.getParameterMap()`，将每个值都交给 `Base64Utils.decode()`，无论字段名为何（37-66 行）。
  - JSON Body：若 `Content-Type` 含 `application/json`，读取 body 构造成 `JsonNode`，对所有文本节点递归解码（43-108 行），因此对象/数组内的任意字段都会被还原。
  - Wrapper 同时重写了 `getInputStream()/getReader()` 与 `getParameter*` 系列方法，让后续链路和 Spring MVC 透明地读到解码后的数据（119-188 行）。
- `Base64Utils.decode()` 选用 `Base64.getUrlDecoder()`，自动支持 `-/_` 和缺失 padding 的 Base64URL；若解码报 `IllegalArgumentException` 或结果包含 Unicode 置换字符 `\uFFFD`，会直接返回原始字符串，避免把明文误判为 Base64（`api/.../Base64Utils.java` 18-38 行）。

## 数据流小结

1. 前端和后端都对 **全部参数/JSON 文本** 进行 Base64URL 编码-解码，无需区分字段。
2. 对未被 Base64 化的字符串，`Base64Utils.decode()` 会在解析失败或检测到 `\uFFFD` 时返回原值，因此第三方客户端仍能以明文调用。
3. Base64URL 在编码端去掉 padding，解码端也能正常识别；新增字段时不需要额外开发即可同步生效。

## 时序图（Base64 传参流程）

```mermaid
sequenceDiagram
    autonumber
    participant UI as 页面组件
    participant Helper as HttpHelper
    participant Wire as HTTP 请求
    participant Filter as Base64DecodingFilter
    participant Wrapper as Base64DecodedRequestWrapper
    participant Controller as Spring Controller

    UI->>Helper: 组装 param 对象
    Helper->>Helper: createNoEmptyParam() 过滤空值
    Helper->>Helper: encodeParamValue() Base64URL 每个字段
    Helper->>Wire: axios 发送（query/body = Base64 文本）
    Wire->>Filter: 请求进入服务端
    Filter->>Wrapper: 包裹 HttpServletRequest
    Wrapper->>Wrapper: decodeParameters()/decodeJsonNode()
    Wrapper->>Wrapper: Base64Utils.decode() 逐值还原
    Wrapper-->>Controller: getParameter()/getInputStream() 返回明文
    Controller-->>UI: 正常业务响应
```
