# 项目全景图 (Landscape)

> 此文件是 AI 理解项目的核心入口。请保持更新。

## 1. 项目元数据
- **项目名称**: RuoYi-Vue (基于若依前后端分离版)
- **核心目标**: 构建一个功能完善、体验卓越的企业级管理系统，并通过 Sentinel-K 体系实现 AI 原生开发。
- **技术栈**: 
  - **后端**: Spring Boot 4.0.3, Java 17, MyBatis, MySQL, Redis, JWT。
  - **前端**: Vue 2.6.12, Element UI 2.15.14, Vuex 3.6.0, JavaScript。
  - **分层结构**: 内核层 (Kernel) + 工作流层 (Workflows) + 执行层 (Body) + 归档层 (Archive)。
- **架构模式**: 意图驱动 (Intent-Driven) -> 原子执行 (Atomic Execution) -> 证据验证 (Evidence Verification)。

## 2. 核心业务全景
- **内核控制区 (Kernel Layer)**:
  - **SSOT (Single Source of Truth)**: `00_系统总纲` 定义最高宪法。
  - **资产分级**: 实现 `Solid` (强管制) 与 `Liquid` (流动) 资产的分类治理。
  - **启动自检**: 通过 `Pack-0/1/2` 等分层数据包加载策略，物理隔离幻觉。
- **自动化工作流 (Workflow Layer)**:
  - **全生命周期 SOP**: 包含 `/01_启动自检`、`/02_需求雷达`、`/03_受控执行`、`/04_质量关卡`、`/05_归档重启`。
  - **反幻觉自检**: 内置自评模型与信心评分卡 (`[K-SCORE]`)。
- **执行与验证 (Body & Evidence)**:
  - **切披萨法则 (`[K-PIZZA]`)**: 强制复杂任务拆解为 Bone/Stub/Muscle 阶段。
  - **证据链驱动**: 交付物必须附带 `Verification Evidence`，确保逻辑可追溯。
- **业务功能分片 (Feature Slices)**:
  - **设备管理 (Equipment Management)**: 针对消防实验室的设备全生命周期跟踪。包含台账管理、检定记录联动、Quartz 定时预警、证书附件托管。

## 3. 当前里程碑 (Current Milestone)
- **阶段**: 功能分片交付
- **重点**: 已完成“实验室设备管理”功能片的开发（S2-Muscle 阶段）。建立了设备检定联动模型与定时任务扫描体系。

## 4. 已知风险与技术债 (Known Issues)
- **技术栈差异**: 规约中需注意 Vue 2 选项式 API 与 Vue 3 组合式 API 的差异。
- **包路径对齐**: 需确保 `com.ruoyi` 路径下的分层规范被 AI 严格执行。

---
> [!NOTE]
> **维护指引**: 
> 1. 修改 `Solid Asset` 时，必须在此同步受影响范围。
> 2. 任何重大架构变更必须在 `03_决策日志 (ADR).md` 登记，并在此更新“业务全景”。
