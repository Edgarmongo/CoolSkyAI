# CoolSkyAI 四阶段 AI 技术栈学习路线图

> 定位：面向 6 年 Java 后端工程师的实战型 AI 工程路线图。以 **Spring AI** 为主线、**LangChain4j** 为对比、**Python** 为精准补位；每个阶段都以可运行的 `demos/` 模块与配套 `notes/` 笔记作为验收闭环。

---

## Phase 1：LLM API、Prompt 工程、结构化输出、流式响应与 Tool Calling

**核心目标**：打通 Java 应用与大模型 API 的通信与可控输出闭环，落地 `Token`、`Context Window`、`Messages`、`Temperature`、`Streaming`、`Structured Output`、`Tool Calling` 等基础能力。

- [x] **仓库结构初始化与 Phase 1 基座**：完成新目录结构、无损迁移已有笔记、Java 21 Maven 父 POM 与 `.env.example`
- [x] **Demo 1 — Chat & Token/Context 实验**（[phase01-llm-basics](../demos/java/phase01-llm-basics/README.md)）
  - Spring AI `ChatClient` 基础对话（支持 OpenAI / DeepSeek / Qwen / Ollama 环境变量切换）
  - `jtokkit` 本地分词、Token ID 还原与中英文/Java 代码效率对比
  - Context Window 预算计算与保留 System Prompt 的滑动窗口裁剪实验
  - 回填 [01-token-and-context-window.md](../notes/phase-01-llm-basics/01-token-and-context-window.md) 代码实践与验证结论
- [ ] **Demo 2 — WebFlux SSE 流式输出 + Java `record` 结构化输出**
  - 实现流式异常诊断接口与强类型 `record` 反序列化（带 JSON Schema 约束与兜底重试）
  - 产出笔记 `notes/phase-01-llm-basics/02-prompt-and-structured-output.md`
- [ ] **Demo 3 — `@Tool` 本地后端工具调用助手**
  - 实现多工具调用、参数校验错误回传自纠正，并对比 `LangChain4j` `AiServices`
  - 产出笔记 `notes/phase-01-llm-basics/03-streaming-and-tool-calling.md`

**阶段验收**：能手写一轮含 `tool_calls` 的完整 HTTP `messages` 往返报文；结构化输出可稳定反序列化为 Java `record`；SSE 流式响应与 TTFT 可观测。

---

## Phase 2：RAG 与检索工程

**核心目标**：将 RAG 当作搜索工程与数据管道来做，解决企业私有知识问答中的切分、召回、重排与幻觉控制问题。

- [ ] **基础设施**：在 `demos/docker/docker-compose.yml` 中配置 PostgreSQL + `pgvector`
- [ ] **Demo 1 — Embedding 与切分策略对比**
  - 以 `CoolSkyAI` 仓库自身的 Markdown 笔记为语料，对比固定长度滑窗与按 Markdown 标题层级切分对召回的影响
- [ ] **Demo 2 — Spring AI + `pgvector` 个人技术知识库**
  - 支持文件 Hash 幂等增量入库、Metadata 过滤、来源引用溯源（Citation）与无依据拒答
- [ ] **Demo 3 — 混合检索（BM25 + 向量 + RRF）+ Rerank + 离线评测**
  - 构建 20~30 条基准问题集，对比纯向量 vs. 混合检索 vs. 混合+重排的 `Recall@K` 与 `MRR`（可结合轻量 Python 评测脚本）

**阶段验收**：能通过日志精确定位「切分 / 召回 / 重排 / 生成」哪个环节出错，并拿出量化评测对比数据。

---

## Phase 3：Agent 编排、MCP、Memory / State 与多步骤工作流

**核心目标**：从单轮问答升级为有状态、可规划、接入标准工具生态的智能体系统，并把 `Hermes` / `tinystruct` / `Solon-AI` 源码理解转化为 Java 实践。

- [ ] **Demo 1 — 手写可观测 Java ReAct Agent Loop**
  - 实现 `ConversationState`、Token 预算监测、上下文摘要压缩与最大步数熔断（呼应 [Hermes 源码追踪](../notes/open-source-analysis/hermes-agent-loop-trace.md)）
- [ ] **Demo 2 — Spring AI MCP Server & Client**
  - 将本地笔记检索与模拟工单工具封装为标准 MCP Server，并用 Java MCP Client 及外部 Host 接入验证
- [ ] **Demo 3 — 多步骤状态化工作流（Workflow vs. Agent）**
  - 实现「路由 → 检索 → 生成 → 审查修订 → 人工确认」工作流，对比确定性编排与自主 Agent 的可控性与成本

**阶段验收**：不依赖黑盒框架也能清晰实现带压缩和熔断的 Agent Loop；理解 MCP 协议边界与 Workflow/Agent 选型权衡。

---

## Phase 4：AI 工程化与生产就绪

**核心目标**：发挥 Java 后端在高可用、可观测性、安全治理与微服务架构上的优势，将 Demo 升级为生产级 AI 服务。

- [ ] **Demo 1 — 可观测性与回归评测（Evals）**
  - Docker 部署本地 Langfuse / Phoenix，接入 Spring AI + Micrometer + OpenTelemetry 链路追踪；构建 JUnit 5 自动化 Eval 回归套件
- [ ] **Demo 2 — 护栏、延迟与成本优化**
  - 通过 Spring AI `Advisor` 实现 PII 脱敏、Prompt 注入基础拦截、Redis 语义缓存、大小模型分级路由与 `Resilience4j` 熔断降级
- [ ] **Demo 3 — Java + Python 跨语言微服务协作**
  - Spring Boot + Spring AI 主业务网关调用 Python FastAPI（文档解析或 RAGAS 评测服务），验证超时、熔断与契约边界

**阶段验收**：修改 Prompt/模型后能一键跑回归 Eval；在 Tracing 面板中清晰观测每步耗时与 Token 成本；形成生产上线治理清单。
