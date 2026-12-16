# 笔记工坊 Note Workshop

基于 Spring Boot + MyBatis + MySQL 的个人笔记管理系统。
前后端一体部署（前端页面放在 Spring Boot 的 static 目录中，无需单独启动前端服务）。

在原有「用户 / 笔记 / 评论 / 点赞」基础上，本次新增 **Spring AI 对话、RAG 笔记知识库问答、AOP 权限与日志、笔记配图（URL 入库 + 事务）**。

## 项目状态

| 模块 | 状态 |
|---|---|
| 用户注册 / 登录 | ✅ 已完成 |
| **JWT 鉴权 + 接口拦截** | ✅ 已完成 |
| **密码 BCrypt 加密** | ✅ 已完成 |
| 笔记 CRUD（列表 / 详情 / 新增 / 修改 / 删除） | ✅ 已完成 |
| 笔记必须指定图书名 | ✅ 已完成 |
| 私有 / 公开可见性 | ✅ 已完成 |
| 只有作者本人可改 / 删（AOP `@RequireNoteOwner`） | ✅ 已完成 |
| **我的笔记（分页）** | ✅ 已完成 |
| 关键词搜索 | ✅ 已完成 |
| 评论（含多级回复） | ✅ 已完成 |
| **点赞 / 取消点赞** | ✅ 已完成 |
| **热门榜（按点赞数排名，分页）** | ✅ 已完成 |
| **我赞过的笔记（分页）** | ✅ 已完成 |
| **AI 对话（Spring AI + DeepSeek）** | ✅ 已完成 |
| **AI 结构化输出 / 流式输出 / 多轮记忆** | ✅ 已完成 |
| **RAG 笔记问答（Ollama bge-m3 + 向量检索）** | ✅ 已完成 |
| **AOP：权限校验 / 接口日志 / 登录耗时** | ✅ 已完成 |
| **笔记配图（URL 入库 + 事务）** | ✅ 后端已完成（前端上传 / 展示待接） |
| 前端页面（10 个，含 AI 问答） | ✅ 已完成 |
| 图片文件上传（本地文件存储） | 🚧 未做（当前只接收图片 URL） |
| 管理员后台 | 🚧 未做 |

## 本次更新

- **AI 对话**：Spring AI `ChatClient` 接入 DeepSeek（OpenAI 兼容协议），支持 system 提示词、结构化输出、SSE 流式输出、`PromptTemplate` 参数化提示词、多轮记忆（`MessageWindowChatMemory`，保留最近 20 条）
- **RAG 笔记问答**：Ollama `bge-m3` 做向量化 + `SimpleVectorStore` 内存向量库；`/ai/rag/rebuild` 重建索引（公开笔记按 400 字切块），`/ai/rag/ask` 检索 Top3 片段并返回答案 + 引用来源；新增页面 `ai.html`
- **AOP**：`@RequireNoteOwner` + `NoteOwnerAspect` 把「只能改 / 删自己的笔记」从 Controller 抽到切面；`ApiLogAspect` 统一记录 Controller 请求日志；`LoginTimeAspect` 统计登录耗时；`demo/Demo.java` 可零依赖演示「拦截器 + 切面」原理
- **笔记配图**：发布笔记支持 `imageUrls` 数组，写入 `note_image` 表；`@Transactional` 保证「笔记 + 图片」在同一事务，图片 URL 超 255 字符时整条回滚
- **统一异常处理**：新增 `NoResourceFoundException` 处理，`/favicon.ico` 这类静态资源 404 不再打堆栈
- **配置安全**：DeepSeek API Key 移出仓库，改用 `application-local.properties`（已 gitignore）或环境变量 `DEEPSEEK_API_KEY`
- **文档**：README 补充 AI / RAG / AOP / 配图 / 新接口 / 启动步骤

## 技术栈

| 技术 | 版本 | 用途 |
|---|---|---|
| Java | 17 | 开发语言 |
| Spring Boot | 4.0.8 | 后端框架 |
| MyBatis | 3.x（mybatis-spring-boot-starter 4.0.1） | 持久层（注解开发） |
| MySQL | 8.0.30 | 数据库 |
| JJWT | 0.12.6 | JWT 生成与校验 |
| Spring Security Crypto | - | BCrypt 密码加密 |
| **Spring AOP**（spring-boot-starter-aspectj） | - | 权限校验 / 接口日志 / 登录耗时 |
| **Spring AI**（spring-ai-bom 2.0.3） | 2.0.3 | 统一 AI 调用抽象（ChatClient / Advisor / VectorStore） |
| **DeepSeek**（OpenAI 兼容协议） | `deepseek-chat` | 聊天模型 |
| **Ollama** | `bge-m3` | 本地向量（Embedding）模型，免费离线 |
| **SimpleVectorStore** | - | 内存向量库（Spring AI 提供） |
| Lombok | - | 简化实体类（@Data / @Slf4j） |
| Maven | 3.9 | 构建工具 |

## 功能说明

### 用户模块

- **注册**：用户名查重，密码至少 6 位，注册成功直接返回 token
- **登录**：BCrypt 校验密码，成功后返回 JWT token
- **JWT 鉴权**：登录后写接口需在请求头带 `Authorization: Bearer <token>`
- **密码加密**：BCrypt 哈希存储（自带随机盐），数据库不存明文

### 笔记模块

- **大厅列表**：只显示公开且未删除的笔记，按创建时间倒序
- **关键词搜索**：按标题或内容模糊匹配（`like '%kw%'`）
- **笔记详情**：返回正文、图书名、作者、时间、点赞数
- **发布笔记**：必须填写图书名；可设公开 / 私有；可选传 `imageUrls` 配图地址列表
- **修改 / 删除**：逻辑删除（`deleted = 1`），仅作者本人可操作（AOP 校验）
- **我的笔记**：含私有笔记，分页展示

### 评论模块

- **评论列表**：LEFT JOIN `user` 表取显示名
- **发表评论**：内容非空、不超过 500 字
- **多级回复**：`parent_id` 自关联，`0` 表示顶级评论

### 点赞模块

- **点赞 / 取消**：同一接口切换（`/like/toggle`），返回当前状态
- **防重复点赞**：数据库 `UNIQUE KEY (note_id, user_id)` 约束
- **点赞数**：笔记查询通过子查询统计
- **热门榜**：按点赞数排名，点赞数相同按时间兜底，分页
- **我赞过的**：按点赞时间倒序，分页

### AOP 模块

| 切面 / 注解 | 作用 |
|---|---|
| `@RequireNoteOwner` + `NoteOwnerAspect` | 标在 `/note/update`、`/note/delete` 上。切面从 `request` 取拦截器写入的 `userId`，从方法参数 `Note` 或 URL 参数 `id` 解析笔记 id，查作者比对；不是本人就抛异常（提示语取注解 `message`） |
| `ApiLogAspect` | 环绕所有 `controller` 方法，统一打印 `[API] 方法 URI 用户 耗时 结果`（成功 / 异常） |
| `LoginTimeAspect` | 环绕 `UserServiceImpl.login`，打印 `[登录耗时]` |

- 原来写在 `NoteController` 里的「查笔记 → 比对作者 → 抛异常」已删除，改由切面统一处理，Controller 只留业务。
- `demo/Demo.java`：零依赖纯 Java 演示「拦截器把 userId 贴到 request → 切面从 request 取便签 + 从 URL 取 id → 越权拦下」，在仓库根目录 `java demo/Demo.java` 可直接运行。

### 统一异常处理

`globalexceptionhandler`（`@RestControllerAdvice`）统一返回 `{ code, msg }`：

| 异常 | HTTP 状态 | 返回 |
|---|---|---|
| `RuntimeException`（业务异常） | 400 | `{ "code": 400, "msg": "具体原因" }` |
| `NoResourceFoundException`（静态资源不存在，如 /favicon.ico） | 404 | `{ "code": 404, "msg": "资源不存在" }`（只记一行 warn，不打堆栈） |
| 其他 `Exception` | 500 | `{ "code": 500, "msg": "系统异常" }` |

### AI 对话模块

- 聊天模型：**DeepSeek `deepseek-chat`**，通过 Spring AI 的 OpenAI starter 接入（`spring.ai.openai.base-url=https://api.deepseek.com`）
- 两个 `ChatClient` Bean（`AiConfig`）：
  - `chatClient`：无记忆，用于单轮对话 / 分析 / 总结 / RAG
  - `memoryChatClient`：挂 `MessageChatMemoryAdvisor`，同一 `sessionId` 共享上下文
- `ChatMemory`：`MessageWindowChatMemory`，`maxMessages = 20`（窗口式记忆，只保留最近 20 条，防止上下文无限增长）
- `AiServiceImpl` 用 `@Qualifier` 注入两个 `ChatClient` 和 `ChatMemory`
- Ollama 只负责 Embedding：启动类 `@SpringBootApplication(exclude = OllamaChatAutoConfiguration.class)` 排除 Ollama 聊天自动配置，聊天走 DeepSeek

| 接口 | 说明 |
|---|---|
| `GET /ai/ping?msg=` | 最简对话（实验 1） |
| `GET /ai/coach?msg=` | system 提示词：Java 老师，100 字内 / 中文 / 举例子（实验 2） |
| `GET /ai/analyze?title=&content=` | 结构化输出：`entity(NoteAnalysis.class)` 自动把模型返回的 JSON 转成 record `{summary, tags, category}`，正文截断 2000 字（实验 3） |
| `GET /ai/stream?msg=` | SSE 流式输出（`Flux<String>`，`produces = text/event-stream`）（实验 4） |
| `GET /ai/summarize?title=&content=&maxWords=` | `PromptTemplate` 参数化提示词（`{title}` / `{content}` / `{maxWords}`）（实验 5） |
| `GET /ai/chat?sessionId=&msg=` | 多轮记忆：同一 `sessionId` 连续提问能记住上文（实验 7） |
| `GET /ai/chat/clear?sessionId=` | 清空某个会话的记忆 |

### RAG 笔记问答

```
公开且未删除的笔记（NoteMapper.findAll）
        ↓  GET /ai/rag/rebuild（或页面上点「重建索引」）
按换行分段、拼成 ≤400 字/块；空正文跳过
        ↓
Document(id = note-{noteId}-{chunkIndex}, text, metadata{noteId, title, chunkIndex})
        ↓  Ollama bge-m3 向量化
SimpleVectorStore（内存向量库）
        ↓  GET /ai/rag/ask?q=xxx（或页面提问）
相似度检索 Top3 片段 → 拼成【材料】+ 问题 → DeepSeek（只依据材料回答，标注 [1]）
        ↓
RagAnswer { answer, sources[] } → 页面显示回答气泡 + 引用来源
```

- 参数：`CHUNK_SIZE = 400`（每块最多 400 字）、`TOP_K = 3`（每次检索 3 块）
- **只索引公开笔记**：私有笔记不会进入向量库，也不会被检索到
- 重建索引时会先删掉上一次入库的 Document，再重新切块入库；`rebuildIndex()` 加了 `synchronized`
- `SimpleVectorStore` 是**内存版**：应用重启后索引清空，需要重新点「重建索引」（或 `GET /ai/rag/rebuild`）
- 页面：`/ai.html`（大厅导航「🤖 AI 问答」进入），支持重建索引、输入问题、显示回答与引用来源
- ⚠️ 当前 `/ai/**` 没有走登录拦截（公开接口），仅作学习演示；生产环境应加鉴权与限流

### 笔记配图（URL 入库 + 事务）

- 发布笔记 `POST /note/add` 支持可选字段：
  ```json
  {
    "bookName": "事务测试书",
    "title": "带图的笔记",
    "content": "正文...",
    "isPublic": 1,
    "imageUrls": ["https://picsum.photos/400/300?random=101", "https://picsum.photos/400/300?random=102"]
  }
  ```
- `Note.imageUrls` 仅用于接收前端参数（不是 `note` 表的列）
- `NoteServiceImpl.add` 加了 `@Transactional(rollbackFor = Exception.class)`：
  1. 先 `insert` 笔记，拿到自增 `noteId`；
  2. 再遍历 `imageUrls` 写入 `note_image(note_id, url, sort)`（`sort` 为下标）；
  3. 任一 URL 为空或长度 > 255 → 抛 `RuntimeException` → **整条事务回滚**（笔记也不会留下）。
- `test.http` 里有两条事务测试：A（正常带 2 张图，应成功）和 B（第 2 张图超长，应回滚、查不到这篇笔记）。
- 目前**仅后端落库**：`/note/detail`、`/note/list` 暂不返回图片；发布页也未加图片输入框（图片 URL 由调用方给出）。

## 接口说明

### 用户接口

| 方法 | 路径 | 说明 | 需登录 |
|---|---|---|---|
| POST | /user/register | 注册 | ❌ |
| POST | /user/login | 登录（返回 token） | ❌ |

### 笔记接口

| 方法 | 路径 | 说明 | 需登录 |
|---|---|---|---|
| GET | /note/list | 公开笔记列表 | ❌ |
| GET | /note/detail/{id} | 笔记详情 | ❌ |
| GET | /note/search?keyword= | 关键词搜索 | ❌ |
| GET | /note/hot?page=&size= | 热门榜（按点赞数排名） | ❌ |
| POST | /note/add | 新增笔记（可选 `imageUrls`） | ✅ |
| PUT | /note/update | 修改笔记（仅作者，AOP 校验） | ✅ |
| DELETE | /note/delete?id= | 逻辑删除（仅作者，AOP 校验） | ✅ |
| GET | /note/my?page=&size= | 我的笔记（含私有，分页） | ✅ |

### 评论接口

| 方法 | 路径 | 说明 | 需登录 |
|---|---|---|---|
| GET | /comment/list?noteId= | 某篇笔记的评论 | ❌ |
| POST | /comment/add | 发表评论 | ✅ |

### 点赞接口

| 方法 | 路径 | 说明 | 需登录 |
|---|---|---|---|
| POST | /like/toggle?noteId= | 点赞 / 取消（切换） | ✅ |
| GET | /like/my?page=&size= | 我点赞过的笔记（分页） | ✅ |

### AI 接口

| 方法 | 路径 | 说明 | 需登录 |
|---|---|---|---|
| GET | /ai/ping?msg= | 最简对话 | ❌ |
| GET | /ai/coach?msg= | 带 system 提示词的对话 | ❌ |
| GET | /ai/analyze?title=&content= | 结构化输出（JSON → NoteAnalysis） | ❌ |
| GET | /ai/stream?msg= | SSE 流式输出 | ❌ |
| GET | /ai/summarize?title=&content=&maxWords= | 参数化提示词总结 | ❌ |
| GET | /ai/chat?sessionId=&msg= | 多轮对话（带记忆） | ❌ |
| GET | /ai/chat/clear?sessionId= | 清空会话记忆 | ❌ |

### RAG 接口

| 方法 | 路径 | 说明 | 需登录 |
|---|---|---|---|
| GET | /ai/rag/rebuild | 重建向量索引（返回片段数） | ❌ |
| GET | /ai/rag/ask?q= | 检索 Top3 + 生成回答，返回 `answer` 与 `sources` | ❌ |

### 请求示例

**登录（返回 token）：**

```http
POST http://localhost:8080/user/login
Content-Type: application/json

{ "username": "admin", "password": "123456" }
```

**带 token 新增笔记（含 2 张配图）：**

```http
POST http://localhost:8080/note/add
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...

{
  "bookName": "深入理解 Java 虚拟机",
  "title": "JVM 内存区域划分",
  "content": "堆、虚拟机栈、本地方法栈...",
  "isPublic": 1,
  "imageUrls": [
    "https://picsum.photos/400/300?random=101",
    "https://picsum.photos/400/300?random=102"
  ]
}
```

> 注意：请求体里的 `userId` 会被后端忽略，实际作者从 token 解析，防止冒充。

**点赞 / 取消：**

```http
POST http://localhost:8080/like/toggle?noteId=1
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

返回 `{ "liked": true }` 表示刚点赞，`{ "liked": false }` 表示刚取消。

**AI 对话（需要 DeepSeek Key）：**

```http
GET http://localhost:8080/ai/chat?sessionId=u1&msg=我叫谢思辰
GET http://localhost:8080/ai/chat?sessionId=u1&msg=我叫什么
```

**RAG 问答（需要 Ollama + bge-m3）：**

```http
# 1) 先重建索引
GET http://localhost:8080/ai/rag/rebuild
# → 索引重建完成，共 15 个片段

# 2) 再提问
GET http://localhost:8080/ai/rag/ask?q=索引为什么用 B+ 树
# → {
#     "answer": "B+ 树的非叶子节点只存键，因此能放更多索引项、树更矮；叶子节点用链表相连，范围查询快 [1]。",
#     "sources": ["索引为什么用 B+ 树", "垃圾回收算法笔记", "通过接口插入的笔记"]
#   }
```

**结构化输出：**

```http
GET http://localhost:8080/ai/analyze?title=MyBatis分页&content=今天学了分页插件和PageHelper
# → { "summary": "...", "tags": ["MyBatis", "分页", "Java"], "category": "数据库" }
```

更多接口测试见仓库根目录的 `test.http` 文件（IDEA HTTP Client 格式，可直接点击运行），已包含笔记 / 评论 / 点赞 / 配图事务 / AI / RAG 示例。

## 数据库设计

| 表名 | 说明 | 关键字段 |
|---|---|---|
| `user` | 用户表 | `username` 唯一索引；密码存 BCrypt 哈希 |
| `note` | 笔记表 | `user_id` 关联作者、`book_name` 图书名、`is_public` 可见性 |
| `note_image` | 笔记图片表 | `note_id` 关联笔记、`url` 图片地址（≤255 字符）、`sort` 排序 |
| `comment` | 评论表 | `parent_id` 自关联，支持多级回复 |
| `note_like` | 点赞表 | `UNIQUE KEY (note_id, user_id)` 防重复点赞 |

### 设计说明

- **逻辑删除**：`note`、`comment`、`user` 三张表有 `deleted` 字段，
  删除只置 1，查询统一加 `where deleted = 0` 过滤。
- **点赞用物理删除**：取消点赞直接 `DELETE`，因为点赞可随时重做，
  没有「恢复」需求，也不必长期保留历史记录。这是和笔记（逻辑删除）不同的取舍。
- **防重复点赞**：`note_like` 建 `(note_id, user_id)` 联合唯一索引，
  从数据库层面保证一个用户对一篇笔记只能点一次赞，不依赖代码判断。
- **自关联**：`comment.parent_id` 指向本表 `id`，`0` 表示顶级评论。
- **点赞数统计**：笔记查询带子查询 `(select count(*) from note_like where note_id = n.id) as likeCount`，
  映射到 `Note.likeCount`（非数据库列）。
- **配图事务**：`note` 与 `note_image` 在同一个 `@Transactional` 方法里写入，
  先插笔记拿到自增 id，再写图片；任一步失败整条回滚。
- **索引**：`note` 对 `user_id`、`create_time` 建索引；
  `note_like` 对 `user_id` 建索引（`where user_id = ?` 查我赞过的）。

建表脚本见 `db/init.sql`（含建库、5 张表结构、测试数据）。

## 项目结构

```
Note-Workshop/
├─ db/
│   └─ init.sql                       建库建表 + 测试数据
├─ demo/
│   └─ Demo.java                      零依赖演示：拦截器 + 切面鉴权原理（java demo/Demo.java）
├─ Note-Web/
│   ├─ application-local.properties.example   本地私有配置示例（填 DeepSeek Key，复制为 application-local.properties 使用）
│   ├─ pom.xml
│   └─ src/main/
│       ├─ java/com/noteworkshop/
│       │   ├─ annotation/            @RequireNoteOwner 自定义注解
│       │   ├─ aspect/                AOP 切面：权限校验 / 接口日志 / 登录耗时
│       │   ├─ controller/            控制层：接收请求、返回 JSON（含 AiController / RagController）
│       │   ├─ service/               业务层：接口（含 AiService / RagService）
│       │   │   └─ impl/              业务层：实现（校验、分页、AI 调用、RAG 切块检索）
│       │   ├─ mapper/                数据访问层：MyBatis 注解 SQL（含 NoteImageMapper）
│       │   ├─ pojo/                  实体类：Note / NoteImage / User / Comment / NoteAnalysis / RagAnswer
│       │   ├─ interceptor/           登录拦截器（校验 JWT）
│       │   ├─ config/                配置（BCrypt、拦截器注册、密码迁移、AiConfig、RagConfig）
│       │   ├─ exception/             全局异常处理
│       │   ├─ utils/                 JWT 工具类
│       │   └─ NoteWebApplication     启动类（排除 OllamaChatAutoConfiguration）
│       └─ resources/
│           ├─ static/                前端页面（HTML + 原生 JS，含 ai.html）
│           └─ application.properties
├─ test.http                          接口测试文件（含 AI / RAG / 配图事务）
└─ README.md
```

## 分层架构

```
前端（浏览器 / static 下的 HTML+JS）
    ↓ HTTP（JWT 放在 Authorization 头）
LoginInterceptor                    校验 token，解析出 userId 放进 request
    ↓
AOP 切面                            @RequireNoteOwner 校验作者；ApiLogAspect 记日志
    ↓
Controller                          接收请求、取 userId、返回 JSON
    ↓
Service（接口 + impl）              业务校验、分页、权限/事务、AI 调用、RAG 检索
    ↓
Mapper（MyBatis 注解）              只写 SQL，不含业务逻辑
    ↓
MySQL

AI / RAG 侧：
Controller → AiService / RagService → ChatClient（DeepSeek）/ VectorStore（Ollama bge-m3）
```

## 前端页面

| 页面 | 访问路径 | 功能 |
|---|---|---|
| 大厅 | / | 笔记列表、搜索、点赞、登录状态、AI 问答入口 |
| 登录 | /login.html | 账号密码登录 |
| 注册 | /register.html | 注册新账号 |
| 写笔记 | /add.html | 发布新笔记 |
| 详情 | /detail.html?id= | 查看笔记、点赞、评论 |
| 编辑 | /edit.html?id= | 修改自己的笔记 |
| 我的笔记 | /my.html | 我的全部笔记（含私有，分页） |
| 热门榜 | /hot.html | 按点赞数排名（分页） |
| 我赞过的 | /liked.html | 我点赞过的笔记（分页） |
| **AI 问答** | **/ai.html** | **重建索引、向笔记库提问、显示回答与引用来源** |

前端未使用任何框架，采用原生 JavaScript + `fetch` 调用接口。
公共逻辑（登录状态、token 管理、请求封装、401 自动跳登录）统一放在 `static/common.js`。

## 启动步骤

> 以下命令均在**仓库根目录**执行。

### 1. 建库建表

```bash
mysql -u root -p < db/init.sql
```

### 2. 修改数据库密码

打开 `Note-Web/src/main/resources/application.properties`，把密码改成你自己的：

```properties
spring.datasource.password=你的数据库密码
```

### 3. 配置 DeepSeek API Key（AI 功能需要）

**不要把 Key 写进 `application.properties`！** 二选一：

**方式一（推荐）**：复制 `Note-Web/application-local.properties.example` 为 `Note-Web/application-local.properties`，填入自己的 Key：

```properties
spring.ai.openai.api-key=sk-你的DeepSeek密钥
```

> `application-local.properties` 已在 `.gitignore` 中，不会被提交；`application.properties` 通过 `spring.config.import=optional:file:./application-local.properties` 自动加载它。

**方式二**：设置环境变量 `DEEPSEEK_API_KEY`（IDEA：Run → Edit Configurations → Environment variables）。

### 4. 准备 Ollama 向量模型（RAG 需要）

1. 安装并启动 [Ollama](https://ollama.com/)（默认监听 `http://localhost:11434`）
2. 拉取向量模型：

```bash
ollama pull bge-m3
ollama list        # 确认 bge-m3 已存在
```

> 只做 AI 对话（`/ai/ping` 等）可以不启动 Ollama；RAG（`/ai/rag/*`）必须要有 Ollama + bge-m3。

### 5. 启动项目

运行 `Note-Web/src/main/java/com/noteworkshop/NoteWebApplication.java` 的 main 方法，或：

```bash
cd Note-Web
mvn spring-boot:run
```

### 6. 访问

```
http://localhost:8080/
```

### 7. 体验 AI / RAG

1. 首页点导航「🤖 AI 问答」→ 进入 `/ai.html`
2. 先点「重建索引」（把公开笔记切块、向量化写入内存向量库）
3. 在输入框提问，例如：`索引为什么用 B+ 树`（用库里已有笔记的主题，检索更容易命中）
4. 回答下方会显示引用来源（命中的笔记标题）

也可以直接用 `test.http` 或浏览器访问：
`/ai/rag/rebuild`、`/ai/rag/ask?q=...`、`/ai/chat?sessionId=u1&msg=...`

## 测试账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 管理员（role=1） |
| zhangsan | 123456 | 普通用户 |
| lisi | 123456 | 普通用户 |

> 数据库中密码以 BCrypt 哈希存储。首次启动时 `PasswordMigrator` 会把历史明文密码自动迁移成哈希。

## 说明与注意事项

- **API Key 安全**：Key 只放本地 `application-local.properties`（已 gitignore）或环境变量，仓库里只有占位符示例；如果 Key 曾经发到聊天/截图/其他仓库，建议去 DeepSeek 控制台重新生成一个。
- 数据库密码、JWT 签名密钥当前写在本地配置/代码中（便于演示）；生产环境应改为环境变量或配置中心。
- **AI 接口目前未登录拦截**（`/ai/**` 均为公开接口），仅作学习演示；生产环境应加鉴权、限流与调用配额。
- **RAG 索引是内存版**：应用重启后 `SimpleVectorStore` 清空，需要重新点「重建索引」；只索引公开笔记，私有笔记不会被检索。
- **配图**：当前只支持传图片 URL，写入 `note_image`；本地文件上传、详情/列表返回图片、发布页图片输入均尚未实现。
- 管理员后台（审核、下架、AI 统计）为进阶功能，暂未实现。
- 学习演示：`demo/Demo.java` 用纯 Java 模拟「拦截器贴便签 → 切面读便签 + URL 参数 → 鉴权 → Controller」，可执行 `java demo/Demo.java` 直接观察输出。
