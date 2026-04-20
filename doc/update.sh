#!/bin/bash

# ================================================================= #
# RuoYi-Vue 离线增量更新脚本 (目标机 AMD64)
# ================================================================= #
# 注意：本脚本仅更新业务镜像，不触碰数据库及持久化数据。

set -e

# 必须在脚本所在目录执行
cd "$(dirname "$0")"

# 配置区域
DEPLOY_DIR="deploy"
TARS=("ruoyi-backend.tar" "ruoyi-frontend.tar")

echo "🚀 开始离线增量更新流程..."

# 1. 加载业务镜像
echo "📦 步骤 1: 正在加载业务镜像包..."

for tar in "${TARS[@]}"; do
    if [ -f "$tar" ]; then
        echo "  -> 正在加载: $tar"
        docker load -i "$tar"
    else
        echo "  ⚠️ 警告: 未找到业务包 $tar，将跳过。如果该组件没有更新，请忽略。"
    fi
done

# 2. 检查 Docker Compose 环境
if [ ! -d "$DEPLOY_DIR" ]; then
    echo "❌ 错误: 未找到部署目录 $DEPLOY_DIR，请确保已经执行过首次部署。"
    exit 1
fi

# 3. 滚动更新业务容器
echo "📦 步骤 2: 正在更新业务服务 (不影响数据库)..."
cd "$DEPLOY_DIR"

# 使用 --no-deps 确保不重启 mysql 和 redis
# 使用 --no-recreate 虽然也可以，但 up -d 本身就会检测镜像 ID 变更并只重建有变化的镜像
docker-compose up -d --no-deps ruoyi-backend ruoyi-frontend

echo "================================================================="
echo "🎉 增量更新完成！"
echo "✅ 已完成 ruoyi-backend 和 ruoyi-frontend 的平滑替换。"
echo "📊 查看日志: docker-compose logs -f ruoyi-backend ruoyi-frontend"
echo "================================================================="
