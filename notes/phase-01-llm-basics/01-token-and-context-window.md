# Phase 1 - 01：LLM 基础——Token 与 Context Window

> **所属阶段**：Phase 1（原 `Day-001-LLM-Token.md` 迁移并补齐实践闭环）  
> **对应可运行代码**：[demos/java/phase01-llm-basics](../../demos/java/phase01-llm-basics/README.md)  
> **关联阅读**：[学习方法与 14 概念地图](../00-learning-method-and-map.md) · [Hermes Agent Loop 链路追踪](../open-source-analysis/hermes-agent-loop-trace.md)

## 🎯 今日目标
**Token 到底是什么？它在 Java 代码里怎么实测，又如何决定 Context Window 的上限？**

## 📚 今日学习
简单理解：Token是大模型处理文本的基本单位。更深入的理解是：文字-->Token-->AI模型-->Token-->文字。

### 1、首先我们要先建立一个最重要的认知
很多初学者，就像我刚接触这个概念的时候一样，会认为:
> LLM大模型是直接阅读我们输入的文字

但是实际却不是这样的。举个例子：假设我输入：
> 你好，我是一名Java程序员

把这个问题提交给大模型处理的时候，大模型内部首先需要把这段文本转换成一组Token。我们可以粗略的理解成：
> 你好，我是一名Java程序员-->调用一个位于大模型内部的工具【Tokenizer】处理-->[Token1,Token2,Token3,...]-->LLM大模型处理

经过这个处理的流程我们可以知道：
> Token是文字进入到大模型之前的一种“数字化切片”

### 2、Token到底是什么？
我们现在先把token理解成是：
> 大模型处理文本时使用的基本单位

但是这里需要我们注意的是：
> Token不等于字符，Token也不等于单词，同时Token也不是汉字

它可能是：
+ 一个字符
+ 一个汉字
+ 一个单词
+ 一个单词的一部分
+ 标点符号
+ 空格
+ 某些常用的词组

具体怎么去做切分，是由具体大模型使用的分词器Tokenizer来决定的

#### 通过例子来理解
比如：
> I love java.

从我们人类看的话，可能认为是：
>I
> love
> Java
> .

总共是4个东西，但是大模型的分词器Tokenizer不一定能去这么做切分。它可能把文本切分为：
> I love Java
> .

所以的话怎么切分，由模型的分词器Tokenizer来具体决定。

### 3、为什么LLM大模型需要Token?
假设我们直接把文字交给计算机这句话：
> 你好，我喜欢Java

而计算机本质上是并不能直接把这些文字进行神经网络计算。神经网络需要的是：数字。所以中间需要经过一个过程：
> 我们人类的文字-->Tokenizer-->Token-->Token ID-->数字向量-->神经网络-->输出Token ID-->Token-->文字

因此我们可以把它理解成：
> 人类的世界-->“你好，我喜欢Java”-->Tokenizer-->[Token,Token,Token]-->Token ID-->[1323,3849,321...]-->神经网络

因此我们可以得到这样的答案：**Token是我们人类语言和神经网络之间的一座桥梁**。

### 4、Tokenizer是干什么的？
我们可以把Tokenizer理解成一个：文本切割和编码器。比如我们输入：
> I love Java

这个时候Tokenizer可能把这句话拆分成类似：
> ["I"," love"," Java"]

然后再给每个token一个编号：
> ["I"," love"," Java"]
>       =>
> [40,3021,5738]

这些数字我们叫它们：Token ID。但是在这里我们需要注意的是：具体的Token和Token ID 会根据不同的模型或Tokenizer分词器的不同而不同的。

### 5、Token不一定等于一个字
不管是中文还是英文，我们初学者在开始接触的时候，可能会认为一个token就是一个汉字或一个英文单词，但是实际上不一定是这样的
这一点需要我们能够辨别清楚就行。

### 6、为什么tokenizer不直接按照“单词或汉字”切呢？
举个例子：如果直接按照单词来切分：
> I love Programming

看起来很简单，但是问题来了，比如说：
> program
> 
> programming
> 
> programmer
> 
> programmers

如果我们认真观察会发现有很多词有相同的部分，如果每一个完整的单词都单独搞一个token，那么词表会非常的庞大。如果我们允许拆分：
> program
> 
> ming
 
这样操作的话，那么我们模型就可以利用已有的token组合出很多新词。 这个是一个非常重要的思想











## 💡 核心概念

用 Java 后端开发熟悉的模型建立直觉对照：

| AI 概念 | 一句话解释 | Java 后端类比 |
| --- | --- | --- |
| **Token** | 文本进入大模型前被切分出的最小计算与计费单元 | 网络传输中的协议帧 / 编码后的最小字节切片 |
| **Tokenizer** | 负责「文本 ↔ Token ID 数组」双向编解码的算法与词表（如 BPE：`o200k_base`、`cl100k_base`） | `Charset` / 序列化编解码器（不同模型词表不通用） |
| **Context Window** | 模型单次请求可同时处理的 `输入 Token + 输出 Token` 总量上限 | 固定大小的请求缓冲区 / JVM 堆内存上限（超出直接报超限或截断） |
| **Sliding Window Trim** | 超出上下文预算时，始终保留 `system` 指令，按时间倒序淘汰最早的历史对话轮次 | 固定容量的有界队列 / LRU 淘汰策略 |

## 💻 代码实践

本篇配套的 Java 21 + Spring Boot 3.5 + Spring AI 1.1 + `jtokkit` 可运行模块位于 [`demos/java/phase01-llm-basics`](../../demos/java/phase01-llm-basics/README.md)。

### 1. 一键运行离线验证（无需 API Key）

```bash
cd demos/java
mvn -pl phase01-llm-basics test
```

### 2. 用 `jtokkit` 实测笔记中的原始例子

通过 `TokenInspectorService#inspect` 对前面笔记里举的例子做真实 BPE 编码实测，得到以下准确结果：

| 输入文本 | 字符数 | `o200k_base`（GPT-4o 系列） | `cl100k_base`（GPT-4/3.5 系列） | 关键观察 |
| --- | --- | --- | --- | --- |
| `I love Java.` | 12 | **4 tokens** · `["I", " love", " Java", "."]` · IDs `[40, 3047, 13114, 13]` | **4 tokens** · `["I", " love", " Java", "."]` · IDs `[40, 3021, 8102, 13]` | 即使切分结果一样，不同词表下的 **Token ID 也不同**（空格通常粘在后续词前） |
| `你好，我是一名Java程序员` | 14 | **7 tokens** · `["你好", "，我", "是一", "名", "Java", "程序", "员"]` · IDs `[177519, 40824, 122958, 6224, 21220, 57376, 14369]` | **10 tokens** · `["你", "好", "，", "我", "是", "一", "名", "Java", "程序", "员"]` · IDs `[57668, 53901, 3922, 37046, 21043, 15120, 13372, 15391, 75320, 43323]` | `o200k_base` 扩充 20 万词表后，把常用中文词组合入单个 Token，同样一句话比 `cl100k_base` 节省 **30% Token** |
| `program programming programmer programmers` | 42 | **4 tokens** · `["program", " programming", " programmer", " programmers"]` | — | 高频完整英文词在现代大词表中会被整体收录；而低频词、长变量名（如 `TokenInspectorService`）则会被拆成多个子词 |

### 3. Context Window 预算与滑动窗口裁剪实验

在 `TokenInspectorService` 中同时实现了两类工程能力（对应离线接口 `POST /api/v1/tokens/context-budget` 与 `POST /api/v1/tokens/context-trim`）：

- **预算估算**：按 OpenAI Chat 协议统计每条消息的 framing 开销（角色标记 + 边界约 4 tokens/条 + 最终回复引导 3 tokens），并预留 `reserveOutputTokens`，计算出剩余可用输入预算与是否超限。
- **滑动窗口裁剪**：当历史对话超出 `contextWindowLimit - reserveOutputTokens` 时，**强制保留 `system` 消息**，再从最新消息向前累加，优先淘汰最早的历史轮次。这正是多轮 Agent/对话系统避免“上下文爆炸”的最基础机制（更进一步则是 Hermes `context_compressor.py` 中的摘要压缩）。

### 4. Spring AI `ChatClient` 本地预估 vs. API 计费核对

在 `BasicChatService`（接口 `POST /api/v1/chat`）中，每次发送请求前先通过 `TokenInspectorService` 估算本地 Prompt Token，再通过 Spring AI `ChatClient` 读取 `ChatResponse#getMetadata().getUsage()` 返回的远端真实计费（`apiPromptTokens` / `apiCompletionTokens` / `apiTotalTokens`），形成“发前可预算、发后可对账”的工程习惯。

> 所有离线单元测试（`TokenInspectorServiceTest`、`BasicChatServiceTest`、`LlmBasicsControllerTest`、`Phase01LlmBasicsApplicationTests`，共 14 个用例）均已在无真实 API Key 条件下通过 `mvn verify`。

## 🧠 我的理解

1. **Token 直接决定三件事：成本、延迟、上下文容量**。写 Java 后端接口我们习惯关注字节数（Byte / KB），而在 AI 应用里必须把“Token 数”当作核心度量单位。
2. **本地 `jtokkit` 是估算，模型 API 返回的 `Usage` 才是最终计费真相**。不同厂商模型（OpenAI / DeepSeek / 通义千问）使用的词表略有差异，但本地分词器非常适合做**发送前熔断保护、长文本切分（Phase 2 RAG）与上下文窗口裁剪（Phase 3 Agent）**。
3. **无状态 HTTP 是理解一切上下文问题的钥匙**：模型本身不“记住”历史，所谓多轮记忆，本质上是客户端把历史 `messages` 每次重新打包进请求里，因此随着轮次增加，Token 消耗会按平方级累积。

## ❓ 遇到的问题

1. **版本匹配问题（Spring Boot 3.5 vs. Spring AI 1.1 / 2.x）**：
   - **现象**：Maven Central 上同时存在 Spring AI `1.1.x` 与 `2.x`，两者分别对应 Spring Boot `3.x` 与 `4.x`。
   - **解决**：本项目统一锁定 `spring-boot-starter-parent:3.5.16` + `spring-ai-bom:1.1.8`（搭配 JDK 21），避免跨大版本自动装配冲突。
2. **无 API Key 环境下如何保证本地开发与 CI 可测**：
   - **现象**：学习仓库不能提交真实 Key，如果直接依赖线上接口，每次跑单测都会失败或花钱。
   - **解决**：在 `application.yml` 提供安全占位默认值 `demo-not-set`，离线 Token/Context 接口零配置可用；在线 `/api/v1/chat` 检测到占位 Key 时快速返回 HTTP `503` 与配置提示；单测通过 Mock `ChatModel` 验证 Spring AI `ChatClient` 选项传递与 `Usage` 提取。

## 📝 今日总结

- 用 Java (`jtokkit`) 亲手验证了 BPE 分词、词表差异（`o200k_base` vs. `cl100k_base`）以及 Context Window 预算与滑动窗口裁剪逻辑，把“Token 是什么”从概念认知落成了可测试、可运行的 Spring Boot 服务。
- 下一步将进入 Phase 1 Demo 2：使用 Spring WebFlux SSE 实现流式响应，并用 Java `record` 落地强类型结构化输出（Structured Output）。

## 🔗 参考资料

- [OpenAI Tokenizer 交互工具](https://platform.openai.com/tokenizer)
- [jtokkit（Java BPE Tokenizer）GitHub 仓库](https://github.com/knuddelsgmbh/jtokkit)
- [Spring AI Reference Documentation — ChatClient API](https://docs.spring.io/spring-ai/reference/api/chatclient.html)
- 本仓库实践模块：[demos/java/phase01-llm-basics/README.md](../../demos/java/phase01-llm-basics/README.md)