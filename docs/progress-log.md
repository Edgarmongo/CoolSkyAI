# CoolSkyAI 学习进度日志

> 按里程碑轻量记录学习进展、关键产出、验证结果与踩坑复盘。

---

## 2026-12-20 — 仓库结构重构与 Phase 1 首个可运行 Java Demo 落地

- **所属阶段**：基础建设 + Phase 1（LLM API & Token/Context）
- **完成内容**：
  - 完成仓库结构重构：`docs/`、`templates/`、`notes/`、`demos/java/`、`demos/python/`、`demos/docker/`、`archive/`；补齐根 `.gitignore`、`.env.example`，取消 `.idea/` 跟踪。
  - 无损迁移原有 AI 笔记与 Hermes 开源项目源码追踪（修复全部相对图片路径），并将 14 个传统后端空占位目录归档至 `archive/CoolSkyAI-Learning-Legacy/`。
  - 搭建 `demos/java/` Maven 多模块父工程（Java 21 + Spring Boot 3.5.16 + Spring AI 1.1.8 + LangChain4j 1.25.0 BOM + `jtokkit` 1.1.0）。
  - 实现首个可运行模块 `demos/java/phase01-llm-basics`：支持 `jtokkit` 本地分词检视、Context Window 预算与滑动窗口裁剪、Spring AI `ChatClient` 多厂商对话调用，并配套完整离线 JUnit 5 单元测试。
  - 回填 `notes/phase-01-llm-basics/01-token-and-context-window.md` 中的代码实践、实测分词数据与验证结论。
- **关键收获**：
  - 用 `jtokkit` 实测验证了英文与中文在不同分词编码（`o200k_base` vs. `cl100k_base`）下的 Token 切片差异，直观理解了为何“同样字数的中文通常比英文消耗更多/更细的 Token”以及“上下文窗口耗尽时必须保留 `system` 消息并按预算裁剪历史对话”。
  - Spring AI 1.1.x 与 Spring Boot 3.5.x 版本线匹配，使用 OpenAI-Compatible 配置即可零代码切换 OpenAI / DeepSeek / 通义千问 / Ollama。
- **下一步**：继续推进 Phase 1 Demo 2（WebFlux SSE 流式输出 + Java `record` 结构化输出）与 Demo 3（`@Tool` 工具调用助手）。

---

## 2026-09-28 ~ 2026-09-30 — 仓库初始化、学习方法确立与首批概念/源码笔记

- **所属阶段**：准备期 + Phase 1 / Phase 3 预研
- **完成内容**：
  - 初始化 `CoolSkyAI` 仓库并规划从 Java 到 AI 应用开发的学习方向。
  - 总结学习方法（`概念 → 生活类比 → 技术原理 → API 示例 → 小练习`）并梳理 14 个核心概念映射表（现位于 `notes/00-learning-method-and-map.md`）。
  - 完成 Token 概念理论笔记（现位于 `notes/phase-01-llm-basics/01-token-and-context-window.md`）。
  - 开展开源项目对比分析（Hermes Agent / tinystruct / Solon-AI），完成 Hermes CLI 到 `run_conversation()` 与 `messages` 构造链路的源码追踪（现位于 `notes/open-source-analysis/`）。
