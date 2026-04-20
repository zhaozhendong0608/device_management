# 06_业务拓扑 (Topology)

> [!TIP]
> **用途**: 描述项目的业务边界、上下游依赖关系、以及组织架构映射。

## 1. 系统依赖拓扑
```mermaid
graph LR
    UI[ruoyi-ui (Vue 2)] --> Admin[ruoyi-admin (Gateway/Web)]
    Admin --> System[ruoyi-system (Business Core)]
    Admin --> Framework[ruoyi-framework (Auth/Common)]
    System --> DB[(MySQL)]
    Framework --> Redis[(Redis)]
```

## 2. 模块职责清单
- **ruoyi-admin**: Web 接口入口，处理 HTTP 请求与分发。
- **ruoyi-system**: 核心业务处理层，管理用户、权限、字典等。
- **ruoyi-framework**: 系统底座，包含权限校验、多数据源、全局缓存等。
- **ruoyi-common**: 通用工具包与常量。

## 3. 组织与干系人
- **指挥官**: [联系人/角色]
- **业务专家**: [联系人/角色]
