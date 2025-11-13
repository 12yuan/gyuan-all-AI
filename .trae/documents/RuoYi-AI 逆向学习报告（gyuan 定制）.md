## 报告目标与范围

* 逆向梳理 RuoYi-AI 的架构、模块、接口风格，形成可执行的 gyuan 定制化方案

* 输出统一的 API 命名规范（“gyuan/功能名/接口”），提供示例映射与落地步骤

* 明确改造路径、风险与验证方法，指定开发负责人：gyuan

## 项目架构分析

* 技术栈与运行环境：Spring Boot 3、JDK 17、Maven、MySQL、Redis、Node.js；前后端分离；SSE/WebSocket 用于对话流式传输

* 多模块结构（参考官方文档）

  * 核心模块：`ruoyi-admin`（启动/配置/控制器）、`ruoyi-common-*`（安全、Redis、MyBatis、Web、日志、加密、限流、幂等、租户、对象存储、支付、短信、邮件、Excel、JSON 等）

  * 业务模块：`ruoyi-system`（用户/角色/菜单/部门）、`ruoyi-chat`（模型适配与聊天服务：OpenAI、GLM、星火、Dify、FastGPT 等）、`ruoyi-generator`（代码生成）

  * API 定义：`ruoyi-modules-api`（系统/聊天/知识库 API 接口契约）

  * 扩展：`ruoyi-mcp-server`（MCP 服务器）、`ruoyi-ai-copilot`

  * 脚本与部署：`script`（SQL 初始化与更新、Docker/Weaviate 配置、镜像构建与部署脚本）

* 分层设计：Controller（Web 层）/Service（业务层）/Mapper（DAO）/Domain（实体）；Sa-Token 权限模块与安全拦截、MyBatis 持久化、Redis 缓存

* 配置与文档：`application.yml`/`dev`/`prod` 环境、`mcp-server.json`、`logback-plus.xml`、SQL 脚本（`ruoyi-ai.sql`）

## 功能模块拆解

* 系统管理：用户、角色、菜单、部门、租户；权限认证与授权、字典/参数、操作日志、数据加解密、数据脱敏、限流、幂等

* 聊天能力：多模型适配（OpenAI/GLM/星火/Dify/FastGPT 等），会话管理、消息流（SSE/WebSocket）、模型配置与按需切换

* 知识库/RAG（通过扩展与 API 模块）：向量数据库（Milvus/Weaviate）、文档入库与检索、召回与生成

* 代码生成器：元数据驱动的 CRUD 生成，前后端模板覆盖

* 扩展能力：MCP 服务器、AI Copilot、插件（联网、SQL、Text2API）、支付/短信/邮件/对象存储

## API 命名规范（“gyuan/功能名/接口”）

* 路径规则：统一前缀 `gyuan`，`功能名`直译为中文名词，`接口`为动词或动宾短语

* 方法约定：GET（查询/列表/详情）、POST（创建/动作）、PUT（更新）、DELETE（删除）

* 命名风格：短句、可读、避免歧义；必要时添加领域限定词（如“模型/会话/消息/知识库/租户”）

* 示例（部分）

  * 系统管理：

    * `POST gyuan/系统管理/登录`

    * `DELETE gyuan/系统管理/退出`

    * `GET gyuan/系统管理/获取用户列表`

    * `POST gyuan/系统管理/创建用户`

    * `PUT gyuan/系统管理/更新用户`

    * `DELETE gyuan/系统管理/删除用户`

    * `GET gyuan/系统管理/获取角色列表`

    * `POST gyuan/系统管理/分配角色`

    * `GET gyuan/系统管理/获取菜单树`

    * `GET gyuan/系统管理/获取租户列表`

  * 聊天：

    * `POST gyuan/聊天/发送消息`

    * `GET gyuan/聊天/获取会话消息`

    * `POST gyuan/聊天/创建会话`

    * `DELETE gyuan/聊天/删除会话`

    * `POST gyuan/聊天/切换模型`

    * `GET gyuan/聊天/获取模型列表`

    * `POST gyuan/聊天/流式响应`

  * 知识库/RAG：

    * `POST gyuan/知识库/创建知识库`

    * `GET gyuan/知识库/获取知识库列表`

    * `POST gyuan/知识库/上传文档`

    * `GET gyuan/知识库/检索文档`

    * `DELETE gyuan/知识库/删除文档`

    * `POST gyuan/知识库/向量化重建`

  * 代码生成：

    * `GET gyuan/生成器/获取数据源列表`

    * `POST gyuan/生成器/创建模板`

    * `POST gyuan/生成器/生成代码`

* 对应与迁移：将现有 REST/Controller 路径通过 Spring MVC 映射层统一映射到上述命名，不改变服务内部方法签名

## 独有化改造方案

* 命名空间统一

  * 增加路径前缀拦截器或集中路由配置，适配现有模块到 `gyuan/功能名/接口` 路径

  * 编写路径映射表，逐模块（系统/聊天/知识库/生成器）灰度替换，兼容旧路径一段时间

* 安全栈与会话

  * 保留 Sa-Token；增加 JWT 适配（双栈），在 `gyuan/系统管理/登录` 发放 JWT，过滤器链支持两类 Token 验证

  * 统一 RBAC 与多租户隔离策略，权限注解与路由级别校验同步

* RAG/知识库落地

  * 选择 Weaviate（已有 Docker 配置）或 Milvus；定义文档入库流程（清洗→分块→向量化→存储）

  * 增加批处理与增量更新接口：`gyuan/知识库/向量化重建`

* 聊天模型管理

  * 抽象模型 Provider（OpenAI/GLM/星火/Dify/FastGPT 等）统一接口；支持按会话切换与策略路由

  * SSE/WebSocket 统一输出格式，保障前端一致性

* 生成器与开发提效

  * 对生成器模板增加 gyuan 命名规则与中文路径支持

  * 增强日志、限流、幂等、中间件观测（Logback、Prometheus/Grafana 可选）

* DevOps 与配置

  * 使用现有 `script/docker` 与 `sql` 脚本；环境变量集中管理；分环境 `application-*` 配置完善

  * 提供灰度方案与回滚预案，API 双路径共存期的监控与告警

* 验证与风险

  * 接口契约测试（API 自动化）、权限回归、性能与并发（SSE/WebSocket）

  * 风险：路径更名影响前端与三方对接；通过兼容层与版本公告降低风险

## 开发人员

* 开发负责人：gyuan

* 角色与分工：接口命名规范落地、映射层实现、JWT 适配、RAG 管线接入、生成器模板更新

## 交付物

* 完整逆向学习报告（含架构、模块、接口规范与改造步骤）

* API 映射清单（旧→新路径）、测试用例集、部署与灰度策略说明

