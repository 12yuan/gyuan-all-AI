# API 规范（英文统一命名）

本项目统一采用英文 API 命名：`gyuan/<feature>/<operation>`，feature 使用英文 kebab-case 表示模块，operation 使用英文 kebab-case 表示接口动作。

## 命名示例（中英文映射）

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

## 兼容说明

当前代码中 API 已改写为英文路径。如果需要兼容旧中文路径，可通过路由别名或过滤器映射实现，建议在灰度阶段启用，默认不开启。

