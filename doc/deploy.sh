#!/bin/bash

# ================================================================= #
# RuoYi-Vue 离线部署脚本 (目标机 AMD64)
# ================================================================= #

set -e

# 必须在脚本所在目录执行
cd "$(dirname "$0")"

# 配置区域
OFFLINE_TAR="ruoyi-offline.tar"
DEPLOY_DIR="deploy"
SQL_DIR="./sql" # 已移动到 doc 目录下

echo "🚀 开始离线部署流程..."

# 1. 加载镜像 (支持分体包)
echo "📦 步骤 1: 正在加载 Docker 镜像 (离线包)..."
TARS=("ruoyi-backend.tar" "ruoyi-frontend.tar" "mysql.tar" "redis.tar")

for tar in "${TARS[@]}"; do
    if [ -f "$tar" ]; then
        echo "  -> 正在加载: $tar"
        docker load -i "$tar"
    else
        echo "  ⚠️ 警告: 未找到分体包 $tar，将跳过。请确保所有必要的架构镜像已就绪。"
    fi
done
echo "✅ 镜像加载尝试完成。"

# 2. 准备 SQL 初始化脚本
echo "📦 步骤 2: 准备数据库初始化脚本..."
mkdir -p "$DEPLOY_DIR/mysql/init"

# 按顺序重命名并拷贝 SQL 脚本，强制注入字符集声明以防止乱码
if [ -f "$SQL_DIR/ry_20260417.sql" ]; then
    echo "SET NAMES utf8mb4;" > "$DEPLOY_DIR/mysql/init/01_ry.sql"
    cat "$SQL_DIR/ry_20260417.sql" >> "$DEPLOY_DIR/mysql/init/01_ry.sql"
fi
if [ -f "$SQL_DIR/quartz.sql" ]; then
    echo "SET NAMES utf8mb4;" > "$DEPLOY_DIR/mysql/init/02_quartz.sql"
    cat "$SQL_DIR/quartz.sql" >> "$DEPLOY_DIR/mysql/init/02_quartz.sql"
fi
if [ -f "$SQL_DIR/equ_init.sql" ]; then
    echo "SET NAMES utf8mb4;" > "$DEPLOY_DIR/mysql/init/03_equ_init.sql"
    cat "$SQL_DIR/equ_init.sql" >> "$DEPLOY_DIR/mysql/init/03_equ_init.sql"
fi
if [ -f "$SQL_DIR/equ_lab.sql" ]; then
    echo "SET NAMES utf8mb4;" > "$DEPLOY_DIR/mysql/init/04_equ_lab.sql"
    cat "$SQL_DIR/equ_lab.sql" >> "$DEPLOY_DIR/mysql/init/04_equ_lab.sql"
fi

echo "✅ SQL 脚本已就绪 (位置: $DEPLOY_DIR/mysql/init/)"

# 3. 准备环境变量
if [ ! -f "$DEPLOY_DIR/.env" ]; then
    echo "📦 步骤 3: 初始化默认配置 (.env)..."
    echo "MYSQL_ROOT_PASSWORD=root" > "$DEPLOY_DIR/.env"
fi

# 4. 启动容器
echo "📦 步骤 4: 启动 Docker Compose 服务..."
cd "$DEPLOY_DIR"

# 停止可能存在的旧容器
docker-compose down || true

# 启动服务
docker-compose up -d

echo "================================================================="
echo "🎉 部署启动完成！"
echo "🌐 访问地址: http://localhost"
echo "📊 查看日志: docker-compose logs -f"
echo "💡 提示: 首次启动 MySQL 初始化可能需要 30-60 秒，请耐心等待。"
echo "================================================================="
