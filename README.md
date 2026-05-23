# Ragent — AI 智能体平台

Ragent（RAG + Agent）是一个基于 **Spring AI** 和 **阿里云通义千问（DashScope）** 的 AI 智能体平台，集成了 ReAct 自主代理、RAG 检索增强生成、工具调用、MCP 服务以及 Vue3 前端聊天界面。

## 功能特性

### 核心能力

- **ReAct 自主代理框架** — 分层抽象（BaseAgent → ReActAgent → ToolCallAgent → RagManus），支持思考-行动循环，可自主规划并使用工具完成复杂任务
- **工具调用** — 内置 6 个工具：文件读写、网页搜索、网页抓取、资源下载、终端执行、PDF 生成
- **RAG 检索增强生成** — 文档加载 → 分割 → AI 关键词增强 → 向量检索 → 重排序，支持内存向量库和 PGVector
- **MCP 服务集成** — 通过 SSE 连接外部 MCP 服务器（图片搜索、高德地图等）
- **流式对话** — 基于 SSE 的实时流式输出，支持同步和异步两种模式
- **聊天记忆** — 基于 Kryo 序列化的文件持久化对话历史

### 前端

- **AI 恋爱大师** — 专业的恋爱心理顾问，支持 RAG 知识库问答
- **AI 超级智能体** — 全能 AI 助手，可调用工具完成复杂任务
- 实时 SSE 流式对话、多会话管理

## 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **语言** | Java | 21 |
| **框架** | Spring Boot | 3.5.3 |
| **AI** | Spring AI + DashScope (通义千问) | 1.1.2 |
| **向量库** | PGVector / SimpleVectorStore | — |
| **数据库** | PostgreSQL | — |
| **前端** | Vue 3 + Vite + Pinia + Vue Router | 3.4 / 5.4 |
| **文档** | Knife4j (Swagger) | 4.4.0 |
| **工具库** | Lombok, Hutool, Jsoup, iText, Kryo | — |

## 项目结构

```
ragent/
├── src/main/java/org/example/ragent/
│   ├── agent/              # 智能体框架
│   │   ├── BaseAgent.java          # 抽象基类：状态管理、步骤循环
│   │   ├── ReActAgent.java         # ReAct 模式：think() + act()
│   │   ├── ToolCallAgent.java      # 工具调用代理实现
│   │   ├── RagManus.java           # 超级智能体（@Component）
│   │   └── model/AgentState.java   # 状态枚举
│   ├── app/
│   │   └── LoveApp.java            # 恋爱大师应用服务
│   ├── tools/                      # 工具集
│   │   ├── ToolRegistration.java   # 工具注册（@Configuration）
│   │   ├── FileOperationTool.java  # 文件读写
│   │   ├── WebSearchTool.java      # 网页搜索
│   │   ├── WebScrapingTool.java    # 网页抓取
│   │   ├── ResourceDownloadTool.java # 资源下载
│   │   ├── TerminalOperationTool.java # 终端命令
│   │   ├── PDFGenerationTool.java  # PDF 生成
│   │   └── TerminateTool.java      # 终止工具
│   ├── rag/                        # RAG 检索增强
│   │   ├── LoveAppVectorStoreConfig.java
│   │   ├── LoveAppDocumentLoader.java
│   │   ├── QueryRewriter.java
│   │   └── LoveAppRagCustomAdvisorFactory.java
│   ├── advisor/                    # 对话顾问（日志、Re2）
│   ├── chatmemory/                 # 聊天记忆（Kryo 持久化）
│   ├── controller/                 # REST API 控制器
│   └── demo/invoke/                # 多种 AI 调用方式演示
├── src/main/resources/
│   ├── application.Yml             # 主配置（开源版，不含密钥）
│   └── application-local.yml       # 本地敏感配置（已 Git 忽略）
├── ragent-fronted/                 # Vue3 前端项目
│   └── src/
│       ├── views/Home.vue          # 主页
│       ├── views/LoveApp.vue       # 恋爱大师聊天
│       ├── views/ManusApp.vue      # 智能体聊天
│       └── components/ChatRoom.vue # 通用聊天组件
└── ragent-image-search_server/     # MCP 图片搜索服务
```

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.6+
- Node.js 18+（前端）
- PostgreSQL（可选，用于 PGVector）

### 1. 克隆项目

```bash
git clone <your-repo-url>
cd ragent
```

### 2. 配置密钥

创建 `src/main/resources/application-local.yml`，填入你的 API 密钥：

```yaml
spring:
  ai:
    dashscope:
      api-key: ${AI_DASHSCOPE_API_KEY:your-dashscope-api-key}
  datasource:
    url: jdbc:postgresql://your-host:5432/your-database
    username: your-username
    password: your-password

search-api:
  api-key: your-search-api-key
```

或通过环境变量配置：

```bash
export AI_DASHSCOPE_API_KEY=your-api-key
```

### 3. 启动后端

```bash
mvn spring-boot:run
```

服务默认运行在 `http://localhost:8123/api`。

### 4. 启动前端

```bash
cd ragent-fronted
npm install
npm run dev
```

前端运行在 `http://localhost:5173`，通过 Vite 代理自动将 `/api` 转发至后端。

### 5. API 文档

启动后访问 `http://localhost:8123/api/swagger-ui.html` 查看 Knife4j 接口文档。

## API 端点

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/health` | 健康检查 |
| GET | `/api/ai/love_app/chat/sync` | 恋爱大师同步对话 |
| GET | `/api/ai/love_app/chat/sse` | 恋爱大师 SSE 流式对话 |
| GET | `/api/ai/manus/chat` | 超级智能体 SSE 流式对话 |

## 智能体架构

```
BaseAgent（状态管理、步骤循环、消息历史）
  └─ ReActAgent（think → act 模式）
       └─ ToolCallAgent（手动工具调用循环）
            └─ RagManus（预配置提示词、20 步上限）
```

执行流程：

1. 用户输入 → `UserMessage` 加入消息列表
2. `think()` — 调用 LLM，判断是否需要工具
3. 如需工具 → `act()` — 执行工具，结果加入上下文
4. 循环直至 LLM 给出最终回复或达到步数上限
5. 最终文本回复通过 SSE 实时推送给前端

## 开源许可

[MIT License](LICENSE)
