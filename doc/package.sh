#!/bin/bash

# ================================================================= #
# RuoYi-Vue 参数化离线打包脚本 (交互增强版)
# ================================================================= #

set -e

# 默认配置
TARGET_PLATFORM="linux/amd64"
OUT_DIR=""

# 自动获取项目根目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

# 解析参数
while [[ "$#" -gt 0 ]]; do
    case $1 in
        -p|--platform) TARGET_PLATFORM="$2"; shift ;;
        -o|--out-dir) OUT_DIR="$2"; shift ;;
        *) echo "Unknown parameter passed: $1"; exit 1 ;;
    esac
    shift
done

# 如果未指定输出目录，默认为项目根目录下的 doc
if [ -z "$OUT_DIR" ]; then
    OUT_DIR="$PROJECT_ROOT/doc"
fi

DEPLOY_DIR="$PROJECT_ROOT/doc/deploy"
FRONTEND_DIR="$PROJECT_ROOT/ruoyi-ui"
BACKEND_JAR="$PROJECT_ROOT/ruoyi-admin/target/ruoyi-admin.jar"

# 确保输出目录存在
mkdir -p "$OUT_DIR"
mkdir -p "$DEPLOY_DIR"

echo "🚀 开始参数化打包流程..."
echo "📍 目标平台: $TARGET_PLATFORM"
echo "📂 输出目录: $OUT_DIR"

# 1. 编译前端
echo "📦 步骤 1: 编译前端静态资源..."
cd "$FRONTEND_DIR"
npm install --registry=https://registry.npmmirror.com
npm run build:prod
cp -r dist "$DEPLOY_DIR/"
echo "✅ 前端编译完成。"

# 2. 编译后端
echo "📦 步骤 2: 编译后端 JAR 包..."
cd "$PROJECT_ROOT"
mvn clean package -Dmaven.test.skip=true
cp "$BACKEND_JAR" "$DEPLOY_DIR/"
echo "✅ 后端编译完成。"

# 3. 构建核心镜像
echo "📦 步骤 3: 构建业务镜像 ($TARGET_PLATFORM)..."
cd "$DEPLOY_DIR"

if ! docker buildx inspect ry-builder > /dev/null 2>&1; then
    docker buildx create --name ry-builder --use
fi

docker buildx build --platform "$TARGET_PLATFORM" -t ruoyi-backend:latest -f Dockerfile-backend . --load
docker buildx build --platform "$TARGET_PLATFORM" -t ruoyi-frontend:latest -f Dockerfile-frontend . --load

# 4. 准备基础镜像
echo "📦 步骤 4: 准备基础组件镜像 ($TARGET_PLATFORM)..."
docker buildx build --platform "$TARGET_PLATFORM" -t mysql:8.0 --load - <<EOF
FROM mysql:8.0
EOF

docker buildx build --platform "$TARGET_PLATFORM" -t redis:latest --load - <<EOF
FROM redis:latest
EOF

# 5. 导出离线包
echo "📦 步骤 5: 验证并导出分体镜像包..."

function safe_save() {
    local IMAGE_NAME=$1
    local SAVE_FILENAME=$2
    local FULL_PATH="$OUT_DIR/$SAVE_FILENAME"
    echo "  -> 导出镜像: $IMAGE_NAME"
    docker save "$IMAGE_NAME" -o "$FULL_PATH"
    echo "  ✅ 已保存至: $FULL_PATH"
}

# 5. 导出离线包
echo "📦 步骤 5: 验证并导出分体镜像包..."

safe_save "ruoyi-backend:latest" "ruoyi-backend.tar"
safe_save "ruoyi-frontend:latest" "ruoyi-frontend.tar"
safe_save "mysql:8.0" "mysql.tar"
safe_save "redis:latest" "redis.tar"

# 6. 同步配置与脚本 (全家桶增强)
echo "📦 步骤 6: 同步部署配置、SQL 脚本及安装脚本..."

# 同步 deploy 目录 (排除编译产物)
echo "  -> 同步 deploy 配置..."
mkdir -p "$OUT_DIR/deploy"
cp -r "$PROJECT_ROOT/doc/deploy/"* "$OUT_DIR/deploy/"
rm -rf "$OUT_DIR/deploy/dist"
rm -f "$OUT_DIR/deploy/ruoyi-admin.jar"

# 同步 SQL 目录
echo "  -> 同步 SQL 脚本..."
mkdir -p "$OUT_DIR/sql"
cp -r "$PROJECT_ROOT/doc/sql/"* "$OUT_DIR/sql/"

# 分发安装脚本
echo "  -> 分发安装脚本 (deploy.sh/bat)..."
cp "$PROJECT_ROOT/doc/deploy.sh" "$OUT_DIR/"
cp "$PROJECT_ROOT/doc/deploy.bat" "$OUT_DIR/"
chmod +x "$OUT_DIR/deploy.sh"

echo "================================================================="
echo "🎉 离线全家桶打包流程全部完成！"
echo "📂 交付资产目录结构："
echo "   ├── *.tar (Docker 镜像)"
echo "   ├── deploy.sh/bat (安装脚本)"
echo "   ├── sql/ (数据库初始化)"
echo "   └── deploy/ (Compose 配置)"
echo "📍 位置：$OUT_DIR"
echo "================================================================="
