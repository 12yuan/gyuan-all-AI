## 改造目标
- 修正并统一 API 命名规范为英文：`gyuan/<feature>/<operation>`，示例：`POST gyuan/admin-system/login` 对应原规范 `POST gyuan/系统管理/登录`
- 在根目录新增/更新 README.md 说明该规范与中英文映射
- 仅编写代码与文档，不运行测试；后续联调与压测由 gyuan 完成

## 命名规范
- 前缀：`gyuan`
- feature（模块名，英文 kebab-case）：`admin-system`、`chat`、`knowledge`、`generator`
- operation（接口名，英文 kebab-case）：`login`、`logout`、`get-user-list`、`create-user`、`update-user`、`delete-user`、`get-role-list`、`assign-role`、`get-menu-tree`、`get-tenant-list`、`send-message`、`stream-response`、`create-session`、`delete-session`、`get-session-messages`、`switch-model`、`get-model-list`、`upload-document`、`search-document`、`delete-document`、`rebuild-vectors`、`get-knowledge-base-list`、`generate-code` 等

## 中英文映射示例
- 系统管理（admin-system）
  - `POST gyuan/admin-system/login` ⇔ `POST gyuan/系统管理/登录`
  - `DELETE gyuan/admin-system/logout` ⇔ `DELETE gyuan/系统管理/退出`
  - `GET gyuan/admin-system/get-user-list` ⇔ `GET gyuan/系统管理/获取用户列表`
  - `POST gyuan/admin-system/create-user` ⇔ `POST gyuan/系统管理/创建用户`
  - `PUT gyuan/admin-system/update-user` ⇔ `PUT gyuan/系统管理/更新用户`
  - `DELETE gyuan/admin-system/delete-user` ⇔ `DELETE gyuan/系统管理/删除用户`
  - `GET gyuan/admin-system/get-role-list` ⇔ `GET gyuan/系统管理/获取角色列表`
  - `POST gyuan/admin-system/assign-role` ⇔ `POST gyuan/系统管理/分配角色`
  - `GET gyuan/admin-system/get-menu-tree` ⇔ `GET gyuan/系统管理/获取菜单树`
  - `GET gyuan/admin-system/get-tenant-list` ⇔ `GET gyuan/系统管理/获取租户列表`
- 聊天（chat）
  - `POST gyuan/chat/send-message` ⇔ `POST gyuan/聊天/发送消息`
  - `POST gyuan/chat/stream-response` ⇔ `POST gyuan/聊天/流式响应`
  - `POST gyuan/chat/create-session` ⇔ `POST gyuan/聊天/创建会话`
  - `DELETE gyuan/chat/delete-session` ⇔ `DELETE gyuan/聊天/删除会话`
  - `GET gyuan/chat/get-session-messages` ⇔ `GET gyuan/聊天/获取会话消息`
  - `POST gyuan/chat/switch-model` ⇔ `POST gyuan/聊天/切换模型`
  - `GET gyuan/chat/get-model-list` ⇔ `GET gyuan/聊天/获取模型列表`
- 知识库（knowledge）
  - `POST gyuan/knowledge/upload-document` ⇔ `POST gyuan/知识库/上传文档`
  - `GET gyuan/knowledge/search-document` ⇔ `GET gyuan/知识库/检索文档`
  - `DELETE gyuan/knowledge/delete-document` ⇔ `DELETE gyuan/知识库/删除文档`
  - `POST gyuan/knowledge/rebuild-vectors` ⇔ `POST gyuan/知识库/向量化重建`
  - `GET gyuan/knowledge/get-knowledge-base-list` ⇔ `GET gyuan/知识库/获取知识库列表`

## 代码改写范围
- 控制器根路径由中文改为英文：
  - `gyuan-system` 模块：`@RequestMapping("gyuan/admin-system")`
  - `gyuan-chat` 模块：`@RequestMapping("gyuan/chat")`
  - `gyuan-knowledge` 模块：`@RequestMapping("gyuan/knowledge")`
- 方法级路径名改为英文 kebab-case（如 `"/login"`、`"/send-message"`、`"/upload-document"` 等）
- 安全配置：`SecurityConfig` 中放行路径调整为 `"/gyuan/admin-system/login"`

## README.md 更新内容
- 强制采用英文 API 规则的说明与约束
- 中英文映射表（核心端点列表）
- 版本兼容策略：如需保留旧中文路径，可选新增别名路由或过滤器映射（默认不启用）

## 可选兼容层（不默认启用）
- OncePerRequestFilter：在不改 Controller 的前提下，将中文路径转发到英文路径，或反向；通过配置开关控制

## 交付与验证
- 交付：代码改写与 README.md 说明文档
- 验证：不运行测试；联调与压测由 gyuan 完成
