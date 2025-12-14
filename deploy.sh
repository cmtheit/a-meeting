#!/bin/bash

# 会议预约系统前端部署脚本
# 使用方法: ./deploy.sh [build] [upload]

set -e

SERVER_URL="http://staging.hilfs.cn"
SERVER_USER="hilfs"
SERVER_HOST="staging.hilfs.cn"
SERVER_PATH="/home/hilfs/meeting"
BUILD_DIR="frontend/dist"
ARCHIVE_NAME="meeting-frontend-$(date +%Y%m%d-%H%M%S).tar.gz"

echo "=========================================="
echo "会议预约系统前端部署脚本"
echo "部署服务器: $SERVER_URL"
echo "目标路径: $SERVER_PATH"
echo "=========================================="

# 检查是否需要构建
if [ "$1" = "build" ] || [ ! -d "$BUILD_DIR" ]; then
    echo ""
    echo "开始构建前端..."
    
    if [ ! -d "frontend" ]; then
        echo "错误: frontend 目录不存在"
        exit 1
    fi
    
    cd frontend
    
    # 检查 pnpm 是否安装
    if ! command -v pnpm &> /dev/null; then
        echo "错误: pnpm 未安装，请先安装 pnpm"
        echo "安装方法: npm install -g pnpm"
        exit 1
    fi
    
    echo "安装依赖..."
    pnpm install
    
    echo "构建生产版本..."
    pnpm run build
    
    cd ..
    echo "✓ 前端构建完成"
fi

# 检查打包文件是否存在
echo ""
echo "检查打包文件..."
if [ ! -d "$BUILD_DIR" ]; then
    echo "错误: 前端打包文件不存在，请先运行 './deploy.sh build'"
    exit 1
fi

echo "✓ 打包文件检查通过"

# 创建压缩包
echo ""
echo "创建部署压缩包..."
tar -czf "$ARCHIVE_NAME" -C frontend dist
echo "✓ 压缩包创建完成: $ARCHIVE_NAME"

echo ""
echo "开始上传到服务器..."
echo "目标: $SERVER_USER@$SERVER_HOST:$SERVER_PATH"

# 创建目标目录
echo "创建目标目录..."
ssh "$SERVER_USER@$SERVER_HOST" "mkdir -p $SERVER_PATH"

# 上传压缩包
echo "上传压缩包..."
scp "$ARCHIVE_NAME" "$SERVER_USER@$SERVER_HOST:$SERVER_PATH/"

# 解压并部署
echo "解压并部署..."
ssh "$SERVER_USER@$SERVER_HOST" << EOF
    cd $SERVER_PATH
    # 备份旧版本（如果存在）
    if [ -d "dist" ]; then
        mv dist "dist.backup.\$(date +%Y%m%d-%H%M%S)"
    fi
    # 解压新版本
    tar -xzf $ARCHIVE_NAME
    # 设置权限
    chmod -R 755 dist
    # 清理压缩包
    rm -f $ARCHIVE_NAME
    echo "✓ 部署完成"
EOF

echo ""
echo "=========================================="
echo "部署成功！"
echo "前端地址: $SERVER_URL"
echo "=========================================="

# 清理本地压缩包
rm -f "$ARCHIVE_NAME"
echo "✓ 已删除本地压缩包"


