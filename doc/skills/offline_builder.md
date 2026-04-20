# Skill: RuoYi-Vue 交互式离线打包导向

## 🎯 目标
本 Skill 旨在引导用户完成 RuoYi-Vue 项目的跨平台离线安装包构建。通过交互式询问，自动适配目标机器架构，并清理存储路径，确保产出的离线资源 100% 可用。

---

## 🛠️ 交互流程指令 (AI 专用)

### 第一步：需求采集 (Interactive Probe)
在开始任何操作前，请务必询问用户以下参数：
1.  **目标系统架构**：默认为 `linux/amd64`。若部署到国产化麒麟/统信 ARM 机器，请选 `linux/arm64`。
2.  **输出路径**：默认为项目根目录下的 `doc/offline_package_[时间戳]`。询问用户是否有自定义存储位置。

### 第二步：环境就绪校验 (Pre-flight Check)
在执行打包前，检查并报告：
- 当前运行环境是否为 Mac M1 (Apple Silicon)。
- `docker buildx` 插件是否可用。
- 前后端依赖是否已准备（mvn/npm）。

### 第三步：驱动构建 (Execution Engine)
使用最新版参数化脚本执行打包。命令示例：
```bash
bash doc/package.sh --platform [用户选定的架构] --out-dir [用户指定的路径]
```

### 第四步：交付汇总 (Manifest Delivery)
打包完成后，以结构化形式展示“离线全家桶”资产清单：
- **核心镜像**: `ruoyi-backend.tar`, `ruoyi-frontend.tar`, `mysql.tar`, `redis.tar`
- **配置文件**: `deploy/` (包含 docker-compose.yml, nginx.conf 等)
- **数据库脚本**: `sql/` (包含自动化初始化的 SQL 脚本)
- **安装脚本**: `deploy.sh` (Linux), `deploy.bat` (Windows)

### 第五步：部署引导 (Deployment Guidance)
告知用户如何在目标机运行：
1.  **Windows**: 双击 `deploy.bat`。
2.  **Linux**: 执行 `bash deploy.sh`。

---

## 📝 使用方法 (对用户说明)
1. 在对话框中发送：`执行离线打包 Skill`。
2. 按照 AI 的提示输入您的目标机架构及期望的保存位置。
3. 等待 AI 完成编译、镜像构建及分体导出。
4. 获取最终生成的本地文件夹。

---
**版本**: v1.1 (Interactive Edition)
**作者**: Antigravity Project Lead
