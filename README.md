# CoolSkyAI

> 一名 6 年 Java 后端工程师从零系统构建 AI 应用开发能力的学习、实践与复盘仓库。
>
> **技术路线**：Java 主线（Spring Boot 3 + Spring AI / LangChain4j）+ Python 精准补位（评测 / 文档解析 / 开源源码对照）

---

## 学习进度总览

| 阶段 | 主题 | 状态 | 核心笔记 | 可运行代码 |
| --- | --- | --- | --- | --- |
| 准备与方法论 | 学习方法与 14 概念总图 / 开源源码地图 | 已完成 | [学习方法与概念地图](notes/00-learning-method-and-map.md) · [开源源码地图](notes/open-source-analysis/README.md) | — |
| **Phase 1** | LLM API、Prompt、结构化输出、流式响应、Tool Calling | 进行中（1/3） | [01-Token 与 Context Window](notes/phase-01-llm-basics/01-token-and-context-window.md) | [demos/java/phase01-llm-basics](demos/java/phase01-llm-basics/README.md) |
| **Phase 2** | RAG 与检索工程（切分、向量/混合检索、重排、评估） | 待开始 | `notes/phase-02-rag/` | `demos/java/phase02-rag`（计划中） |
| **Phase 3** | Agent 编排、MCP、Memory / State、多步骤工作流 | 待开始（源码预研已启动） | [Hermes Agent Loop 追踪](notes/open-source-analysis/hermes-agent-loop-trace.md) | `demos/java/phase03-agent-mcp`（计划中） |
| **Phase 4** | AI 工程化与生产就绪（Evals、可观测性、成本/护栏、跨语言） | 待开始 | `notes/phase-04-ai-engineering/` | `demos/java/phase04-ai-engineering`（计划中） |

完整任务清单见 [docs/roadmap.md](docs/roadmap.md)，里程碑进展见 [docs/progress-log.md](docs/progress-log.md)。

---

## 仓库目录结构

```text
CoolSkyAI/
├── README.md                              # 总导航与进度看板
├── .env.example                           # OpenAI 兼容多模型环境变量模板
├── docs/
│   ├── roadmap.md                         # 四阶段学习路线图与勾选清单
│   └── progress-log.md                    # 按里程碑记录的学习日志
├── templates/
│   └── note-template.md                   # 单篇主题笔记标准模板
├── notes/
│   ├── README.md                          # 笔记区总索引
│   ├── 00-learning-method-and-map.md      # 学习方法论与 14 概念映射表
│   ├── phase-01-llm-basics/               # Phase 1：LLM 基础与控制
│   ├── phase-02-rag/                      # Phase 2：RAG 与检索工程
│   ├── phase-03-agent-mcp/                # Phase 3：Agent、MCP 与工作流
│   ├── phase-04-ai-engineering/           # Phase 4：工程化与生产就绪
│   └── open-source-analysis/              # Hermes / tinystruct / Solon-AI 源码剖析
├── demos/
│   ├── java/                              # Java 主战区（Java 21 + Maven 多模块）
│   │   ├── pom.xml                        # 父 POM（Spring Boot 3.5 + Spring AI 1.1 + LangChain4j）
│   │   └── phase01-llm-basics/            # Phase 1 Demo 1：ChatClient + jtokkit Token/Context 实验
│   ├── python/                            # Python 轻量补充区（按需新增）
│   └── docker/                            # 本地基础设施编排（Phase 2+ 使用）
└── archive/
    └── CoolSkyAI-Learning-Legacy/         # 历史非 AI 后端占位目录归档
```

---

## 快速开始（本地运行）

### 1. 环境准备

- **JDK 21+**（推荐 OpenJDK 21）
- **Maven 3.8+**
- **（可选，仅调用在线大模型时需要）** 复制 `.env.example` 为 `.env`，填入任意 OpenAI 兼容厂商（OpenAI / DeepSeek / 通义千问 / 本地 Ollama）的 Key 与 Base URL。

```bash
cp .env.example .env
```

### 2. 离线运行全部单元测试（无需 API Key）

```bash
cd demos/java
mvn test
```

### 3. 启动 Phase 1 首个 Demo

详细接口与 `curl` 示例请查看 [demos/java/phase01-llm-basics/README.md](demos/java/phase01-llm-basics/README.md)。

```bash
cd demos/java
mvn -pl phase01-llm-basics spring-boot:run
```

---

## 维护约定

1. **笔记与代码强绑定**：每个主题先建立概念与 Java 后端类比，再写最小可运行 Demo 验证，并把真实输出与踩坑记录回填到对应笔记。
2. **安全第一**：真实密钥仅保存在本地 `.env`（已被 `.gitignore` 忽略），绝不提交到 Git。
3. **写新笔记**：复制 [templates/note-template.md](templates/note-template.md) 放到对应阶段目录，配图统一放该目录的 `assets/` 子目录下。
