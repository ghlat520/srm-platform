# SRM - 供应商关系管理平台

Spring Boot 3.x + Vue 3 + Element Plus 全栈供应商关系管理系统。

由 [ai-sdlc-claudecode](https://github.com/ghlat520/ai-sdlc-claudecode) Pipeline 自动生成，经人工验证修复后交付。

## 技术栈

| 层 | 技术 |
|---|------|
| 后端框架 | Spring Boot 3.x + Spring Security + JWT |
| ORM | MyBatis-Plus |
| 数据库 | H2（开发）/ MySQL 8（生产） |
| 前端框架 | Vue 3 + Element Plus + Vite |
| 状态管理 | Pinia |
| HTTP | Axios（JWT 拦截器自动注入） |
| 构建 | Maven 多模块 + npm |

## 项目结构

```
srm-platform/
├── srm-common/          # 通用 DTO、枚举、异常、响应封装
├── srm-domain/          # Entity + Mapper + Service（业务逻辑）
├── srm-web/             # Controller + Security + 配置 + SQL
│   └── src/main/resources/db/
│       ├── V1__sys_tables.sql      # 系统表（用户/角色/菜单/部门/字典/日志）
│       ├── V2__biz_tables.sql      # 业务表（供应商/采购/质检/收货）
│       └── V3__seed_data.sql       # 演示数据
├── srm-ui/              # Vue 3 前端 SPA
│   └── src/
│       ├── api/         # Axios API 封装
│       ├── views/       # 页面组件（22 个）
│       ├── layout/      # 侧边栏 + 顶栏 + 面包屑
│       ├── components/  # 通用组件
│       ├── store/       # Pinia（user/app）
│       └── router/      # 路由 + 权限守卫
└── e2e/                 # Playwright E2E 测试
```

## 功能模块

### 基础数据与权限
- 用户管理 — 注册、登录（JWT）、密码修改、启用/禁用
- RBAC 权限 — 角色 → 菜单 → 按钮级权限控制
- 组织架构 — 公司 → 部门，树形 CRUD
- 数据字典 — 系统参数、下拉选项管理
- 物料主数据 — 编码、名称、分类、规格、计量单位
- 操作日志 — 登录日志、操作审计（AOP 切面）

### 供应商管理
- 供应商注册 — 企业信息、联系人、银行账户
- 准入审核 — 多级审批、资质验证
- 分类分级 — 按品类/规模分类，ABC 分级
- 黑名单 — 违规记录、拉黑/解除
- CSV 导出 — 供应商列表一键导出

### 采购订单
- 需求提报 — 部门提报（物料 + 数量 + 期望交期）
- 订单创建 — 需求转订单 / 手动创建
- 多级审批 — 金额分级（<1 万免审 / 1-10 万部门审 / >10 万总经理审）
- 订单跟踪 — 状态看板，逾期预警
- CSV 导出

### 收货质检
- 送货通知（ASN）— 关联采购订单
- 收货确认 — 数量核对，差异记录
- 质量检验（IQC）— 可配置检验模板
- 退货管理 — 申请 → 审批 → 退货
- 质量追溯 — 按批次/供应商/物料查历史

### Dashboard
- KPI 统计卡片（订单数、金额、供应商数、质量合格率）
- 月度采购趋势图（近 6 个月）
- TOP 10 供应商支出排名
- 订单账龄分布（30/60/90/90+ 天）
- 待办事项（待审批、待复审、待检验）

## 快速开始

### 后端

```bash
# 构建
mvn clean install -DskipTests

# 启动（H2 内存库，自动建表 + 导入演示数据）
mvn spring-boot:run -pl srm-web

# 访问 API: http://localhost:8080
# 默认账号: admin / admin123
```

### 前端

```bash
cd srm-ui
npm install
npm run dev

# 访问: http://localhost:5173
```

### 登录

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 系统管理员 |

## API 规范

- RESTful 风格
- 统一响应：`{ code: 200, message: "success", data: ... }`
- 分页响应：`{ code: 200, data: { records: [...], total: N } }`
- 认证：`Authorization: Bearer <JWT token>`
- 导出：`GET /api/v1/<resource>/export` → CSV 下载

## 产出统计

| 指标 | 数量 |
|------|------|
| Java 文件 | 150 |
| Vue 组件 | 33 |
| JS 文件 | 15 |
| Entity | 26 |
| Controller | 22 |
| Service | 18 |
| Mapper | 23 |
| E2E 测试 | 4 |

## 生成过程

本项目由 [ai-sdlc-claudecode](https://github.com/ghlat520/ai-sdlc-claudecode) 13 阶段 Pipeline 自动生成：

1. S0 战略评审 → S1 需求分析 → S2 架构设计 → S2b UI 设计
2. S3 后端代码生成 → S3b 前端代码生成
3. S4 单元测试 → S4b 集成测试 → S4c E2E 测试
4. S5 代码审查 → S6-S10 部署/监控/文档/性能/发布

Pipeline 成本：$2.09 / 62K tokens，15/15 阶段通过。

生成后经过人工验证，修复了 15 个交付缺陷（详见 [Pipeline 复盘](https://github.com/ghlat520/ai-sdlc-claudecode)），修复经验已反馈回 Pipeline 形成自我进化机制。

## License

MIT
