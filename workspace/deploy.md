# Azure Pipeline 部署包说明

## 目的
- 在 Azure Pipelines 上统一构建并发布本项目的前端（Vue）、後端（Spring Boot）与最终运行镜像。
- 实现前後端产物的自动化集成：前端静态文件由 `dockerfile_mr_ui_build` 构建生成；後端 jar 由 `dockerfile_mr_web_build` 构建；最终运行镜像通过 `dockerfile_mr_run` 组合。
- 将完整的 CI/CD 流程固化到 `spnouhin-dev-pipeline.yml` 中，覆盖镜像构建、推送与 Azure App Service 部署。

## 用法
1. **前端构建镜像 `dockerfile_mr_ui_build`**  
   - 基于 `node:20-bullseye-slim`。  
 - 复制 `ui/package.json`、`yarn.lock` 安装依赖，再复制 `ui` 源码执行 `yarn build`。
  - 输出：`/usr/workspace/ui/dist` 静态资源，供後续阶段复制。

2. **後端构建镜像 `dockerfile_mr_web_build`**  
   - ARG `UI_BUILD_IMAGE` 指向前端构建产物镜像。  
   - 基于 Java 17 + Maven 3.9.3。  
   - 复制 `api/`，先在 `common` 模块执行 `mvn clean install -DskipTests`，再清空 `spnohin/src/main/resources/static/assets/ui` 并写入前端 dist，最后在 `spnohin` 模块执行 `mvn clean package -DskipTests`。  
   - 输出：`/usr/workspace/api/spnohin/target/spnohin.jar`。

3. **运行镜像 `dockerfile_mr_run`**  
  - ARG `API_BUILD_IMAGE` 指向後端构建产物镜像。  
  - 基于 `azul/zulu-openjdk-debian:17`，在 `/app` 拷入 `spnohin.jar`，设置非 root 用户与 8080 端口，使用固定 JVM 参数启动。

## 本次调整概要
- **`dockerfile_mr_ui_build`**：改用 `node:20-bullseye-slim`，通过 `corepack` 固定 Yarn 版本，并按依赖 → 源码的顺序复制，利用 Docker 层缓存提升构建效率。
- **`dockerfile_mr_web_build`**：引入前端构建镜像为多阶段依赖，构建后替换 `spnohin/src/main/resources/static/assets/ui` 下的旧资产，确保后端打包时整合最新的前端 `dist`。
- **`dockerfile_mr_run`**：从 API 构建镜像中复制 `spnohin.jar`，并强制使用非 root 用户运行，符合容器安全最佳实践。
- **`spnouhin-dev-pipeline.yml`**：新增镜像名称和 tag 变量，构建时将阶段成果串联（UI → API → APP），部署阶段使用具体 BuildId tag，保持流水线的可追溯性。

4. **Azure Pipeline `spnouhin-dev-pipeline.yml`**  
   - 触发分支：`dev-master`。  
   - 使用变量 `uiBuildImageName`、`apiBuildImageName`、`appImageName`、`imageTag` 管理构建输出。  
   - 构建阶段依次执行：  
     1. 从 Key Vault 拉取机密；  
     2. 清理 Docker 存储；  
     3. build & push `spnohin-ui-build`（传入 `$(imageTag)` 与 `latest`）；  
     4. build & push `spnohin-api-build`，传入 UI 镜像作为 build-arg；  
     5. build & push `spnohin-app`，传入 API 镜像作为 build-arg。  
   - 部署阶段：  
     - 取消 App Service 槽位的既存 swap；  
     - 启动 source slot；  
     - 以容器方式部署 `spnohin-app:$(imageTag)`；  
     - 重启 source slot、等待 30 秒、执行 slot swap，并停止 source slot。

## 动机
- **一致性**：确保前後端构建产物在同一流水线中生成，避免手动复制或版本不一致。  
- **可移植性**：Dockerfile 将构建环境容器化，便于本地与 CI 环境重用。  
- **安全与合规**：透过 Key Vault 取机密，使用非 root 运行容器，降低安全风险。  
- **自动化部署**：Azure Pipeline 全量覆盖从构建到部署的流程，支持多槽位部署与零停机切换。  
- **可维护性**：将配置、依赖、环境参数集中在 `dockerfile_*` 与 `spnouhin-dev-pipeline.yml`，便于未来调整或扩展。
