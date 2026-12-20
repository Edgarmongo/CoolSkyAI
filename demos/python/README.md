# Python 轻量补充实验区

本目录遵循 CoolSkyAI 的 **Java 主线 + 精准 Python 补位** 策略，仅用于承接 Python 具备明显生态优势的补充实验与协作服务：

- **Phase 2（计划中）**：`rag-eval/` —— RAG 检索与生成质量离线评测脚本（Recall@K、MRR、RAGAS）
- **Phase 4（计划中）**：`doc-parse-service/` —— 复杂 PDF/表格文档解析 FastAPI 微服务，用于演示 Java（Spring Boot）+ Python（FastAPI）跨语言协作

建议使用 Python 3.11+ 配合 `uv` 或标准 `venv` 隔离环境，依赖与虚拟环境目录（`.venv/`）已由根目录 `.gitignore` 忽略。
