## 目标与产出
- 在本地完成 RuoYi-AI 的逆向梳理与改造，实现旧→新路径的统一映射，命名遵循“gyuan/功能名/接口”。
- 产出：端点清单、映射字典、集中路由改造（Filter/别名路由）、契约测试与灰度发布方案。

## 本地逆向步骤
- 获取源码：拉取 ruoyi-ai 主仓与管理端/用户端代码，依赖以 Maven/Node.js 安装。
- 初始化环境：MySQL 导入 `script/sql/ruoyi-ai.sql`，Redis 启用；配置 `application-dev.yml`。
- 启动后端：`ruoyi-admin` 模块启动，确认基础接口与权限链路正常。
- 可选：启动管理端/用户端，验证流式接口（SSE/WebSocket）与静态资源 MIME 类型（Nginx）。

## 端点清单导出方法
- 运行时导出：通过 `RequestMappingHandlerMapping` 收集所有 `@RequestMapping` 路径，输出为 JSON。
- 静态扫描：遍历 `ruoyi-modules/*/controller` 包，解析注解与方法签名，生成初始清单。
- 合并与分类：按模块（系统/聊天/知识库/生成器）与资源（用户/角色/菜单/会话/消息/文档）归档。

## 命名转换规则（gyuan/功能名/接口）
- 统一前缀：`gyuan`；功能名直译中文（系统管理/聊天/知识库/生成器）。
- 接口命名：资源+动作（获取列表/创建/更新/删除/上传/检索/向量化重建/切换模型/流式响应）。
- 方法语义：GET 查询、POST 创建/动作、PUT 更新、DELETE 删除；响应统一 `{code,message,data}`。

## 旧→新路径映射清单（核心样例）
- 系统管理
  - `POST /login` → `POST gyuan/系统管理/登录`
  - `DELETE /logout` → `DELETE gyuan/系统管理/退出`
  - `GET /system/user/list` → `GET gyuan/系统管理/获取用户列表`
  - `POST /system/user` → `POST gyuan/系统管理/创建用户`
  - `PUT /system/user` → `PUT gyuan/系统管理/更新用户`
  - `DELETE /system/user/{id}` → `DELETE gyuan/系统管理/删除用户`
  - `GET /system/role/list` → `GET gyuan/系统管理/获取角色列表`
  - `POST /system/role/assign` → `POST gyuan/系统管理/分配角色`
  - `GET /system/menu/treeselect` → `GET gyuan/系统管理/获取菜单树`
  - `GET /system/tenant/list` → `GET gyuan/系统管理/获取租户列表`
- 聊天
  - `POST /chat/session` → `POST gyuan/聊天/创建会话`
  - `DELETE /chat/session/{id}` → `DELETE gyuan/聊天/删除会话`
  - `GET /chat/message/list?sessionId=...` → `GET gyuan/聊天/获取会话消息`
  - `POST /chat/message/send` → `POST gyuan/聊天/发送消息`
  - `POST /chat/message/stream` → `POST gyuan/聊天/流式响应`
  - `GET /chat/model/list` → `GET gyuan/聊天/获取模型列表`
  - `POST /chat/session/switchModel` → `POST gyuan/聊天/切换模型`
- 知识库/RAG
  - `POST /knowledge/base` → `POST gyuan/知识库/创建知识库`
  - `GET /knowledge/base/list` → `GET gyuan/知识库/获取知识库列表`
  - `POST /knowledge/document/upload` → `POST gyuan/知识库/上传文档`
  - `GET /knowledge/search` → `GET gyuan/知识库/检索文档`
  - `DELETE /knowledge/document/{id}` → `DELETE gyuan/知识库/删除文档`
  - `POST /knowledge/rebuildVectors` → `POST gyuan/知识库/向量化重建`
- 代码生成
  - `GET /tool/gen/datasource/list` → `GET gyuan/生成器/获取数据源列表`
  - `POST /tool/gen/template` → `POST gyuan/生成器/创建模板`
  - `POST /tool/gen/code` → `POST gyuan/生成器/生成代码`

## 实施方式选择
- 方案A（别名路由）：在现有 Controller 方法上增配 `@RequestMapping("gyuan/...")`，最易回滚；对鉴权注解透明。
- 方案B（Filter 重写）：新增 `OncePerRequestFilter`，按字典将 `gyuan/...` 转发到旧路径，集中改造、零侵入；支持精确与模式匹配。
- 方案C（网关重写）：如使用网关则在路由层做重写；本项目默认无需网关。
- 推荐：以 B 为主，A 作为复杂/需区分鉴权的补充。

## 详细实施步骤
1. 配置开关：`gyuan.api.rewrite.enabled=true`；映射字典放置 `application.yml` 或独立 JSON。
2. 编写 `GyuanApiRewriteFilter`：匹配 `gyuan/功能名/接口` → 旧路径；日志与度量打点，支持 404 兜底与白名单放行。
3. 安全链路：Filter 顺序与 Sa-Token/JWT 适配；保留双栈，登录接口发放 JWT，其他接口兼容两类 Token。
4. 契约测试：MockMvc 针对新路径做端到端用例，覆盖系统/聊天/知识库/生成器核心场景（含分页、异常）。
5. 灰度发布：启用双路径，统计命中新旧比例；逐步切换前端与第三方到新路径，保留公告期。
6. 收尾与回滚：公告期后根据使用率关闭旧路径或保留只读；回滚通过配置开关。

## 验证与风险
- 验证：鉴权/租户矩阵回归、SSE/WebSocket 并发压测、Nginx 静态资源 MIME 校验、接口性能对比。
- 风险：重命名影响第三方；通过双路径兼容与开关回滚降低风险。

## 交付物与时间线
- 交付：端点清单 JSON、映射字典、Filter 与配置、测试报告、灰度与回滚说明。
- 时间线：T+3 天完成清单与 Filter；T+5 天完成测试与灰度；T+7 天完成切换与收尾。
