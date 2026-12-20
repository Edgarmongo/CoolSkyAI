# 本地基础设施编排（Docker Compose）

本目录用于集中管理 Phase 2~4 所需的本地依赖服务（按 profile 按需启停，Phase 1 无需启动任何容器）：

- **Phase 2（计划中）**：PostgreSQL + `pgvector`（向量存储与全文混合检索）
- **Phase 4（计划中）**：Redis（语义缓存）、OpenTelemetry Collector + Langfuse / Phoenix（链路追踪与可观测性）

进入 Phase 2 时将在此目录补充一键启停的 `docker-compose.yml`。
