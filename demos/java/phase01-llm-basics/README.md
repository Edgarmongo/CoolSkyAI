# Phase 01 - Demo 1：`phase01-llm-basics`

> 对应学习笔记：[01-token-and-context-window.md](../../../notes/phase-01-llm-basics/01-token-and-context-window.md)

本模块是 **CoolSkyAI Phase 1** 的第一个可运行 Java 项目，使用 **Java 21 + Spring Boot 3.5 + Spring AI 1.1 + `jtokkit`**，包含两部分能力：

1. **完全离线可跑的 Token & Context Window 实验**（无需任何 API Key）：
   - 查看任意文本在 `o200k_base` / `cl100k_base` 分词器下的精确 Token 切分、Token ID 与解码还原；
   - 对比中英文与不同编码器的 Token 消耗差异；
   - 模拟 Context Window 预算计算与「保留 System Prompt + 滑动窗口裁剪历史消息」策略。
2. **Spring AI `ChatClient` 多厂商对话实验**（配置任意 OpenAI 兼容环境变量即可运行）：
   - 零代码切换 OpenAI / DeepSeek / 通义千问 / 本地 Ollama；
   - 每次调用同时返回本地 `jtokkit` 预估 Prompt Token 与模型 API 实际计费 `Usage`（`promptTokens` / `completionTokens` / `totalTokens`），直观核对误差与成本。

---

## 1. 运行离线单元测试（无需 API Key）

```bash
cd demos/java
mvn test
```

或仅测试本模块：

```bash
cd demos/java
mvn -pl phase01-llm-basics test
```

---

## 2. 启动本地服务

### 仅体验离线 Token / Context 接口（无需配置 Key）

```bash
cd demos/java
mvn -pl phase01-llm-basics spring-boot:run
```

### 体验在线 `/api/v1/chat` 接口（支持多厂商切换）

在仓库根目录复制 `.env.example` 为 `.env` 并填好密钥后导出环境变量，再启动服务：

```bash
# 示例 1：OpenAI
export OPENAI_API_KEY="sk-..."
export OPENAI_BASE_URL="https://api.openai.com"
export OPENAI_MODEL="gpt-4o-mini"

# 示例 2：DeepSeek（OpenAI 兼容）
# export OPENAI_API_KEY="sk-..."
# export OPENAI_BASE_URL="https://api.deepseek.com"
# export OPENAI_MODEL="deepseek-chat"

# 示例 3：本地 Ollama（无需真实 Key）
# export OPENAI_API_KEY="ollama"
# export OPENAI_BASE_URL="http://localhost:11434"
# export OPENAI_MODEL="qwen2.5:7b"

cd demos/java
mvn -pl phase01-llm-basics spring-boot:run
```

---

## 3. 接口调用示例（`curl`）

### ① 离线检视分词切片与 Token ID

```bash
curl -s http://localhost:8080/api/v1/tokens/inspect \
  -H 'Content-Type: application/json' \
  -d '{"text":"你好，我是一名Java程序员","encoding":"o200k_base"}'
```

### ② 离线对比 `o200k_base` 与 `cl100k_base` 编码器

```bash
curl -s "http://localhost:8080/api/v1/tokens/compare?text=I%20love%20Java."
```

### ③ 离线模拟 Context Window 溢出与滑动窗口裁剪

```bash
curl -s http://localhost:8080/api/v1/tokens/context-trim \
  -H 'Content-Type: application/json' \
  -d '{
    "encoding": "o200k_base",
    "contextWindowLimit": 55,
    "reserveOutputTokens": 20,
    "messages": [
      {"role": "system", "content": "Always answer in Chinese."},
      {"role": "user", "content": "Turn 1: What is JVM memory model and garbage collection?"},
      {"role": "assistant", "content": "Turn 1 answer: JVM divides memory into heap, metaspace, and stacks."},
      {"role": "user", "content": "Turn 2: Explain Token briefly."}
    ]
  }'
```

### ④ 调用 Spring AI `ChatClient` 对话并对比本地/远端 Token 统计

```bash
curl -s http://localhost:8080/api/v1/chat \
  -H 'Content-Type: application/json' \
  -d '{
    "message": "用 Java 后端开发熟悉的类比，3 句话解释什么是 Token 和 Context Window。",
    "temperature": 0.3,
    "maxTokens": 256
  }'
```
