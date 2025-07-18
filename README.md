# 0722_水下魂天工作室_智能数据处理平台
# 智能数据处理平台 (Project Raven & Project Tachy Security)
## 介绍

**智能数据处理平台**是一个现代化的、以 AI Agent 为核心的交互式数据分析与报告生成系统。它旨在通过自然语言交互，赋能用户轻松洞察数据、生成深度分析报告，并利用可视化大屏直观地监控关键业务指标。

本项目采用前后端分离架构，前端为 **Project Raven**，后端为 **Project Tachy Security**。

## 核心功能

-   **智能聊天助手 (`/chat`)**: 与 AI Agent 进行自然语言对话，基于指定的数据源或报表进行多轮问答和分析。
-   **动态仪表盘 (`/dashboard`)**: 实时展示关键业务指标、管理数据源 (CRUD)、并跟踪 AI 生成的报告任务。
-   **数据可视化大屏 (`/screen`)**: 在可拖拽的网格布局中，集中展示多种核心业务图表，如热门智能体调用、消息量趋势等。
-   **智能体管理 (`/agents`)**: 对平台中的不同技能的 AI Agent 进行统一管理。
-   **报表中心 (`/reports`)**: 查看、刷新和创建由 AI 驱动的深度分析报告。
-   **账户设置 (`/account-settings`)**: 管理个人资料与偏好。

## 软件架构

### 前端 (Project Raven)

-   **框架**: [Vue 3](https://vuejs.org/) (使用 Composition API 和 `<script setup>`)
-   **语言**: [TypeScript](https://www.typescriptlang.org/)
-   **路由**: [Vue Router 4](https://router.vuejs.org/)
-   **UI & 样式**: [Tailwind CSS](https://tailwindcss.com/)
-   **图表库**: [ECharts](https://echarts.apache.org/)
-   **布局库**: [GridStack.js](https://gridstackjs.com/)
-   **构建工具**: [Vite](https://vitejs.dev/)
-   **包管理器**: [pnpm](https://pnpm.io/)

### 后端 (Project Tachy Security)

-   **框架**: [Spring Boot](https://spring.io/projects/spring-boot)
-   **语言**: [Java](https://www.java.com/)
-   **数据库**: [PostgreSQL](https://www.postgresql.org/)
-   **数据库迁移**: [Flyway](https://flywaydb.org/)
-   **AI 集成**: [Spring AI](https://spring.io/projects/spring-ai) (对接大语言模型)

## 本地部署指南

### 1. 启动后端服务 (Project Tachy Security)

```bash
# 1. 克隆后端仓库 (假设在与前端同级目录)
git clone <后端仓库地址>
cd project-tachy-security

# 2. (可选) 配置 application.properties
# 主要配置数据库连接和 OpenAI API Key

# 3. 运行后端服务
./gradlew bootRun
```
后端服务将在 `http://localhost:8080` 启动。

### 2. 启动前端服务 (Project Raven)

```bash
# 1. 克隆前端仓库
# cd ../project-raven (如果已在同级目录)

# 2. 安装依赖
pnpm install

# 3. 启动本地开发服务器
pnpm run dev
```
前端开发服务器将在 `http://localhost:5173` (或 Vite 指定的其他端口) 启动。Vite 已配置好代理，所有对 `/api` 的请求都会被转发到 `http://localhost:8080`。

## 开发历程概览

项目采用多阶段迭代开发模式，确保功能逐步完善和交付：
-   **第一阶段**: 前后端基础框架搭建，技术选型，功能验证
-   **第二阶段**: 前端页面框架搭建，将静态页面结合mock数据完成系统运作
-   **第三阶段**: 完成核心聊天流程闭环，实现了基于数据源和报表的上下文感知对话。
-   **第四阶段**: 增强 Agent 管理能力，实现了完整的后端 CRUD 接口和前端管理页面。
-   **第五阶段**: 完善报表生成与管理，实现了 AI 驱动的报表创建和刷新功能。
-   **第六阶段**: 提升用户体验和系统健壮性，统一了全站导航。
-   **第七阶段**: 开发数据大屏，实现了关键指标的可视化集中展示。

### 下一阶段规划：引入 RAG 与会话持久化

-   **第八阶段**: 实现真正的上下文感知对话与历史记录保存。
    -   **会话持久化**: 后端实现完整的会话和消息历史记录保存到数据库。前端实现新建会话、历史会话加载等功能。
    -   **引入 RAG (检索增强生成)**: 
        -   **数据向量化**: 后端在数据源接入时，通过 Embedding 模型将其内容处理为向量并存入向量数据库。
        -   **智能检索**: 用户提问时，后端根据问题从向量数据库中检索最相关的数据片段。
        -   **精准生成**: 将检索到的数据作为上下文，与用户问题一同提交给大语言模型，生成更精准、更具数据洞察力的回答。






## 参与贡献

我们欢迎任何形式的贡献！

1.  Fork 本仓库
2.  新建 `Feat_xxx` 或 `Fix_xxx` 分支
3.  提交代码
4.  新建 Pull Request
