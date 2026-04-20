# 04_答疑库 (FAQ)

> [!TIP]
> **用途**: 记录项目特有的坑点、环境配置难点、以及 AI 经常犯错的领域知识。

## 1. 环境与配置
- **问题**: `程序包 javax.servlet.http 不存在`
- **场景**: 在 Spring Boot 4 / Jakarta EE 10+ 环境下引用旧版 Servlet API。
- **方案**: 必须将所有 `javax.servlet` 替换为 `jakarta.servlet`。

- **问题**: `无法读取外部 DTD 'mybatis-3-0.xml'`
- **场景**: 高版本 JDK (如 JDK 17) 限制外部访问 DTD。
- **方案**: 确保 Mapper XML 的 DOCTYPE 声明为 `PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN" "http://mybatis.org/dtd/mybatis-3-mapper.dtd"`，以便命中本地解析缓存。

## 2. 业务逻辑避坑
- **方案**: 定时任务 Bean 应放置在 `ruoyi-system` (业务模块) 下，若依框架会通过 ComponentScan 自动发现。

## 3. 前端与交互避坑
- **问题**: `failed to detect charset with sufficient confidence` 或 Vue 文件内出现中文字符乱码。
- **场景**: 在 MacOS/Windows 混合环境下，部分 Vue 文件可能携带 GBK/latin-1 编码的不可见字符，导致标准工具识别失败。
- **方案**: 采用 Python 进行 **字节流级（Byte-level）** 读写。搜索 ASCII 锚点（如 `<script>`），在字节维度进行替换，并强制写回为 `UTF-8` 以固化编码。

- **问题**: 工具栏操作按钮在窄屏下挤压严重。
- **场景**: 看板模式按钮过多，且带有“新增/修改/删除”文字。
- **方案**: 使用响应式类 `hidden-xs` 包裹按钮文案，在大屏幕显示文字，在 `max-width: 768px` 以下仅保留图标，极大提升了看板模式的屏幕适应能力。

## 4. 容器与离线部署
- **问题**: `Public Key Retrieval is not allowed` (MySQL 8.0)
- **场景**: 离线环境下使用 `useSSL=false` 连接 MySQL 8.0 容器。
- **方案**: 在 JDBC URL 后面增加 `&allowPublicKeyRetrieval=true`。

- **问题**: SQL 导入后中文字符乱码（è®¾å¤‡）。
- **场景**: 宿主机与容器字符集不一致，或 `.sql` 文件编码误判。
- **方案**: 在部署脚本 `copy` SQL 时，通过 `echo SET NAMES utf8mb4;` 强行注入脚本头部。

- **问题**: 访问 `prod-api` 报 502 Bad Gateway。
- **场景**: 后端服务尚未完全启动（尤其是首次启动导入 SQL 时较慢）。
- **方案**: 检查 `docker-compose logs -f ruoyi-backend`，等待显示“启动成功”字符。

- **问题**: AI 环境中 `mvn`、`npm` 或 `docker` 找不到（Command not found）。
- **场景**: 在 Mac 环境下执行脚本，环境变量未覆盖 Homebrew 或特定 App 路径。
- **方案**: 执行前通过 `export PATH="/opt/homebrew/bin:/Applications/Docker.app/Contents/Resources/bin:$PATH"` 进行路径动态补齐。

## 5. 技术面试官 (AI Knowledge)
- **核心逻辑**: 本项目设备统计（Total/Normal/Warning/Overdue）不走 Java 应用层过滤，由 Mapper 层 CASE-WHEN SQL 完成，以换取最高的统计性能。
