## 目标
- 在空项目中以 RuoYi-AI 的模块化思想，融合 Spring AI Alibaba（java2ai）能力，重构后端：聊天、RAG、向量存储、工具调用与多智能体基础。
- 接口统一命名为 `gyuan/功能名/接口`，只编写代码不运行测试，联调与压测后续由 gyuan 完成。

## 技术栈与版本
- Java 25、Spring Boot 3.3.x、Maven 3.9、MySQL 8、Redis 7、MyBatis-Plus 3.5.x、Hutool 5.8.x。
- Spring AI & Spring AI Alibaba：
  - 推荐使用 `spring-ai-alibaba-bom:1.0.0.2` 管理版本；接入通义（DashScope）与向量存储。
  - OpenAI/类 OpenAI 兼容：`spring-ai-openai-spring-boot-starter:1.0.0-M6`（如需接入 DeepSeek/兼容 API）。

## Maven 多模块设计
- `gyuan-parent`：父 POM，统一依赖与插件（Java 25）。
- `gyuan-admin`：启动与 Web 基础（`GyuanApplication`、全局异常、统一响应）。
- `gyuan-common-core`：常量、工具、`ApiResult`、异常模型、结果码。
- `gyuan-common-security`：`SecurityConfig`、JWT 颁发与校验、RBAC 表达式。
- `gyuan-common-mybatis`：MyBatis-Plus 配置、分页、MetaHandler、租户插件。
- `gyuan-common-redis`：Redis 连接、缓存与限流封装。
- `gyuan-ai`：Spring AI Alibaba 集成层（ChatClient/ChatModel、Embedding、VectorStore、Memory、Function Calling）。
- `gyuan-system`：系统管理（用户/角色/菜单/部门/租户）。
- `gyuan-chat`：聊天（会话/消息、SSE/WebSocket、模型路由与流式输出统一）。
- `gyuan-knowledge`：知识库/RAG（文档入库、分块、向量化、检索与重建）。
- `gyuan-generator`：代码生成器占位（后续扩展）。

## 关键依赖与配置
- BOM：
  ```xml
  <dependencyManagement>
    <dependencies>
      <dependency>
        <groupId>com.alibaba.cloud.ai</groupId>
        <artifactId>spring-ai-alibaba-bom</artifactId>
        <version>1.0.0.2</version>
        <type>pom</type>
        <scope>import</scope>
      </dependency>
    </dependencies>
  </dependencyManagement>
  ```
- AI 适配：
  ```xml
  <dependencies>
    <dependency>
      <groupId>com.alibaba.cloud.ai</groupId>
      <artifactId>spring-ai-alibaba-starter-dashscope</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.ai</groupId>
      <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
      <version>1.0.0-M6</version>
    </dependency>
  </dependencies>
  ```
- 配置示例：
  ```yaml
  spring:
    ai:
      dashscope:
        api-key: ${SPRING_AI_DASHSCOPE_API_KEY}
      openai:
        api-key: ${OPENAI_API_KEY}
        base-url: https://api.openai-hk.com
  ```

## 数据库模型（最小集）
- 系统：`sys_user`、`sys_role`、`sys_user_role`、`sys_menu`、`sys_role_menu`、`sys_dept`、`sys_tenant`。
- 聊天：`chat_session`、`chat_message`。
- 知识库：`kb_base`、`kb_document`、`kb_chunk`。
- 审计：`op_log`。

## 分层与公共基建
- 统一响应：`ApiResult<T> { code, message, data }`。
- 全局异常：`GlobalExceptionHandler`，参数/鉴权/业务异常统一返回。
- 安全：JWT 登录/退出/刷新；RBAC 注解与表达式校验；租户隔离（字段+插件）。
- MyBatis-Plus：分页、逻辑删除、乐观锁（可选）、`MetaObjectHandler` 自动审计与租户填充。
- Redis：缓存抽象与限流（登录、流式接口）。

## AI 能力落地
- Chat 接入：注入 `ChatModel` 或 `ChatClient`，保持应用层 API 不变，底层模型可切换。
- 向量存储：使用 `VectorStore` 抽象（Document、SearchRequest），结合 `EmbeddingModel` 实现 RAG 检索与上下文拼接。
- Function Calling/结构化输出：基于 Spring AI 的工具调用与 POJO 映射输出。
- 记忆与会话：Memory 组件与自定义会话存储结合 `chat_session/chat_message`。

## API 命名规范与端点
- 系统管理
  - `POST gyuan/系统管理/登录`
  - `DELETE gyuan/系统管理/退出`
  - `GET gyuan/系统管理/获取用户列表`
  - `POST gyuan/系统管理/创建用户`
  - `PUT gyuan/系统管理/更新用户`
  - `DELETE gyuan/系统管理/删除用户`
  - `GET gyuan/系统管理/获取角色列表`
  - `POST gyuan/系统管理/分配角色`
  - `GET gyuan/系统管理/获取菜单树`
  - `GET gyuan/系统管理/获取租户列表`
- 聊天
  - `POST gyuan/聊天/创建会话`
  - `DELETE gyuan/聊天/删除会话`
  - `GET gyuan/聊天/获取会话消息`
  - `POST gyuan/聊天/发送消息`
  - `POST gyuan/聊天/流式响应`
  - `GET gyuan/聊天/获取模型列表`
  - `POST gyuan/聊天/切换模型`
- 知识库
  - `POST gyuan/知识库/创建知识库`
  - `GET gyuan/知识库/获取知识库列表`
  - `POST gyuan/知识库/上传文档`
  - `GET gyuan/知识库/检索文档`
  - `DELETE gyuan/知识库/删除文档`
  - `POST gyuan/知识库/向量化重建`

## 代码骨架（示例签名）
```java
@RestController
@RequestMapping("gyuan/系统管理")
public class AuthController {
  @PostMapping("/登录")
  public ApiResult<TokenVO> login(@RequestBody LoginDTO dto) { return ApiResult.ok(new TokenVO()); }
  @DeleteMapping("/退出")
  public ApiResult<Void> logout() { return ApiResult.ok(null); }
}
```
```java
@RestController
@RequestMapping("gyuan/聊天")
public class ChatController {
  private final ChatModel chatModel;
  public ChatController(ChatModel chatModel) { this.chatModel = chatModel; }
  @PostMapping("/发送消息")
  public ApiResult<MessageVO> send(@RequestBody MessageDTO dto) { return ApiResult.ok(new MessageVO()); }
  @PostMapping("/流式响应")
  public void stream(HttpServletResponse response) { }
}
```
```java
@Service
public class RagService {
  private final VectorStore vectorStore;
  public List<Document> search(String q) { return vectorStore.similaritySearch(SearchRequest.query(q)); }
}
```

## 实施步骤
1. 初始化父 POM 与模块骨架，接入 BOM 与依赖。
2. 完成 `gyuan-admin` 基础：启动类、统一响应、全局异常与 WebMvc 配置。
3. 接入 `gyuan-common-security`：JWT 与 RBAC；`gyuan-system` 完成用户/角色/菜单等基础 CRUD。
4. 接入 `gyuan-ai`：ChatModel/ChatClient、EmbeddingModel、VectorStore；落地 `gyuan-chat` 与 `gyuan-knowledge` 端点。
5. 增强 `gyuan-common-mybatis` 与 `gyuan-common-redis`：分页、审计、租户、缓存与限流。
6. 提交代码骨架与端点清单，不运行测试；联调由 gyuan 执行。

## 版本与兼容建议
- 首选使用 `spring-ai-alibaba-bom:1.0.0.2`；如需类 OpenAI 模型，使用 `spring-ai-openai-spring-boot-starter:1.0.0-M6`。
- 如遇跨版本兼容问题，优先统一到 BOM 管理版本并选择同一代适配器。

## 交付物
- 多模块骨架代码、核心配置与控制器签名；`gyuan/功能名/接口` 端点清单；后续联调与压测计划由 gyuan 负责。