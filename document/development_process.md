
## 第二阶段：搭建 Mock Server

在 API "契约" 确定后，我们立即使用 `json-server` 搭建了一个轻量级的 Mock Server，用以模拟所有已定义的 API 接口。

1.  **安装与配置**:
    *   通过 `pnpm add -D json-server` 将其添加为开发依赖。
    *   创建 `mock/db.json` 文件，将所有前端页面中使用的静态数据（如会话列表、消息、数据源等）迁移至此，作为 Mock API 的数据源。
    *   创建 `mock/routes.json`，配置自定义路由规则，将 API 文档中定义的复杂路由（如 `/api/conversations/:id/messages`）映射到 `json-server` 能理解的查询上。

2.  **版本问题与解决**:
    *   **问题**: 我们最初安装了 `json-server` 的 `1.0.0-beta.3` 版本，但启动时发现它不支持 `--routes` 参数，导致服务失败。
    *   **解决**: 通过 `pnpm add -D json-server@0.17.4` 将其降级到一个功能完整的稳定版本，问题得以解决。

3.  **脚本集成**:
    *   在 `package.json` 的 `scripts` 中添加 `"mock:api": "json-server --watch mock/db.json --routes mock/routes.json --port 3001"`，实现一键启动 Mock Server。

**核心收益**:
*   **前端独立**：前端开发者无需真实的后端环境，即可进行完整的开发和调试。
*   **快速验证**：可以快速验证 API 设计的合理性，并根据前端的实际需求进行调整。

## 第三阶段：前端重构与 API 对接

有了可用的 Mock API，我们开始对前端页面进行全面的重构，使其从依赖本地静态数据转变为通过网络请求获取动态数据。

1.  **代理配置**:
    *   在 `vite.config.ts` 中配置了 `server.proxy`，将所有发往 `/api` 的请求都代理到 `http://localhost:3001` 的 Mock Server 上。这避免了跨域问题，并简化了前端代码中的 API 调用。

2.  **组件重构**:
    *   移除了 `ChatPage.vue` 和 `DashboardPage.vue` 中所有硬编码的 `ref` 数据。
    *   使用 `onMounted`生命周期钩子和 `fetch` API，在组件加载时从 Mock API 获取数据来填充页面。
    *   将所有与用户交互相关的操作（如发送消息、切换会话）都改造为对 Mock API 的调用。

## 第四阶段：功能迭代与 Mock Server 增强

在基础框架搭建完毕后，我们进入了快速的功能迭代阶段，重点实现了 Dashboard 页面的完整 CRUD（创建、读取、更新、删除）功能。

1.  **数据源管理 (CRUD)**:
    *   **API 扩展**: 首先在 `document/api.md` 中定义了 `POST`, `PUT`, `DELETE` 数据源的接口。
    *   **前端实现**:
        *   在 `DashboardPage.vue` 中添加了一个模态框（Modal）作为表单，用于添加和编辑数据源。
        *   实现了 `addDataSource`、`editDataSource`、`deleteDataSource` 等方法，使其能够调用对应的 Mock API，并在操作成功后重新获取列表数据，实现页面刷新。

2.  **报告任务功能**:
    *   **API 扩展**: 在 API 文档中定义了获取单个报告详情 (`GET /reports/:id`) 和刷新报告 (`POST /reports/:id/refresh`) 的接口。
    *   **自定义 Mock 服务逻辑**:
        *   **问题**: `json-server` 默认不支持为特定路由添加复杂的业务逻辑（如模拟异步刷新）。
        *   **解决**:
            *   创建了 `mock/server.cjs` 脚本，通过编程方式启动 `json-server`。
            *   在该脚本中，我们为 `/api/login` 和 `/api/reports/:id/refresh` 添加了自定义的路由处理器，实现了登录验证和模拟异步刷新报告的逻辑。
            *   由于项目使用 ES Module (`"type": "module"`)，我们将脚本从 `.js` 重命名为 `.cjs` 以兼容 CommonJS 的 `require` 语法，解决了模块加载错误。
    *   **前端实现**:
        *   实现了 `viewReport` (弹窗显示报告内容), `downloadReport` (生成并下载文件), 和 `refreshReport` (调用刷新接口并乐观更新 UI) 的功能。

3.  **样式优化**:
    *   **问题**: 报告预览模态框中由 `v-html` 渲染的 Markdown 内容样式简陋。
    *   **解决**:
        *   安装了 `@tailwindcss/typography` 插件。
        *   在 `tailwind.config.js` 中启用该插件。
        *   为报告内容容器添加 `prose` class，轻松实现了一套优美、专业的排版样式。

## 总结

"Project Raven" 的开发过程充分证明了 API-First 和 Mock Server 驱动开发模式的优越性。它不仅**提高了开发效率、降低了前后端耦合度**，还使得整个开发流程**更加规范、迭代更加敏捷**。我们遇到的版本兼容和模块系统问题，也为未来的项目提供了宝贵的避坑经验。这套流程和方法论值得在未来的项目中继续推广和应用。 



# 项目开发过程日志

本文档用于记录项目在迭代开发过程中的关键决策、步骤和遇到的问题，作为技术备忘和团队同步的依据。

## 第三阶段：完善报表生成与管理

**目标**: 将“报表”从静态数据转变为由 AI 驱动、用户可按需创建和刷新的动态分析结果。

### 2025-07-17: 启动第三阶段开发

- **今日计划**:
  1.  创建开发过程日志文档 (`development_process.md`)。
  2.  开始实现 **任务 3.1 (后端)**：为 `POST /api/reports/{id}/refresh` 接口添加核心业务逻辑。
  3.  在 `ReportController` 中注入所需的服务，并实现调用 AI 模型生成新报表内容的逻辑。
  4.  提交第一个小步骤的 commit。

- **完成情况**:
  - `ReportTaskService` 已重构，注入 `ChatClient` 和 `DataSourceRepository`。
  - `refreshReportTask` 方法已实现，包含获取数据源、调用AI、更新报表的完整逻辑。
  - `DataSourceRepository` 已补充 `findByName` 方法。
  - `ReportController` 的 `refresh` 端点已连接到新的 Service 方法。
  - **Commit**: `feat(report): implement refresh report logic`

### 2025-07-17: 实现前端报表列表与刷新

- **今日计划**:
  1.  重构 `ReportGenerationPage.vue`，将其从一个创建页面改造为报表任务的管理列表。
  2.  实现从 `/api/reports` 动态获取和展示报表数据。
  3.  为每个报表任务添加功能完备的“刷新”按钮，并提供即时的 UI 反馈。
  4.  提交前端的修改。

- **完成情况**:
  - `ReportGenerationPage.vue` 已重构为报表任务列表页。
  - `fetchReports` 方法已实现，支持加载和错误状态。
  - `refreshReport` 方法已实现，支持乐观更新 UI (立即显示"Processing") 和定时拉取最新状态。
  - 添加了 `getStatusClass` 方法，为不同状态提供不同的颜色样式。
  - **Commit**: `feat(report): implement report task list and refresh functionality`

### 2025-07-17: 实现报表创建功能

- **今日计划**:
  1.  修改后端 `POST /api/reports` 接口，使其能够接收 `name` 和 `dataSource` 名称。
  2.  在前端 `ReportGenerationPage.vue` 页面添加“新建报表”按钮和模态框表单。
  3.  实现模态框中数据源下拉列表的动态加载。
  4.  实现前端调用创建接口，并在成功后刷新列表的完整流程。
  5.  提交前后端的修改。

- **完成情况**:
  - 后端 `ReportController` 的 `create` 方法已更新。
  - 前端 `ReportGenerationPage.vue` 已添加完整的创建模态框和表单逻辑。
  - `fetchDataSources` 方法已实现，用于填充下拉列表。
  - `createReport` 方法已实现，完成了前后端的功能闭环。
  - **Commit**: `feat(report): implement create report functionality` 


## 第五阶段：数据大屏开发

**目标**: 创建一个可交互的数据可视化大屏，集中展示关键业务指标和分析图表。

### 核心开发计划

1.  **前端基础搭建与布局 (任务 5.1)**
    *   创建基础 Vue 组件 `DataScreenPage.vue` 并为其配置 `/screen` 路由 (我们已经完成)。
    *   安装图表和布局库: `pnpm add echarts gridstack`。
    *   在 `DataScreenPage.vue` 中，使用 `gridstack.js` 初始化一个网格布局，为动态放置图表做准备。

2.  **后端专用数据接口 (任务 5.2)**
    *   在 `project-tachy-security` 项目中创建 `DataScreenController.java`。
    *   设计并实现一个聚合数据接口 `GET /api/screen/main`。
    *   此接口将直接返回前端 ECharts 图表所需的 `option` 配置对象数组，将数据处理逻辑保留在后端。例如，一个返回项可能包含“用户活跃度”的柱状图配置和数据。

3.  **前端图表组件开发与渲染 (任务 5.3)**
    *   创建一个可复用的图表组件 `ChartWidget.vue`。
    *   该组件接收一个 ECharts `option` 作为 prop，并负责渲染图表。
    *   在 `DataScreenPage.vue` 的 `onMounted` 钩子中，调用 `/api/screen/main` 接口。
    *   获取到数据后，遍历 `option` 数组，动态地将多个 `ChartWidget.vue` 组件添加到 `gridstack` 布局中。

4.  **交互与优化 (任务 5.4)**
    *   在大屏顶部添加全局筛选器，例如日期范围选择器。
    *   当筛选器变化时，重新调用后端接口并传递筛选参数，实现整个大屏的数据刷新。
    *   (可选) 探索实现图表间的点击联动效果。 


  