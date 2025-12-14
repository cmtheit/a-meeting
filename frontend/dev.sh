#!/bin/bash

# 前端开发启动脚本

echo "=========================================="
echo "  会议预约系统 - 前端开发环境启动"
echo "=========================================="

# 检查 Node.js 是否安装
if ! command -v node &> /dev/null; then
    echo "❌ 错误: 未检测到 Node.js，请先安装 Node.js 16+"
    exit 1
fi

# 检查 pnpm 是否安装
if ! command -v pnpm &> /dev/null; then
    echo "❌ 错误: 未检测到 pnpm，请先安装 pnpm"
    echo "   安装命令: npm install -g pnpm"
    echo "   或访问: https://pnpm.io/installation"
    exit 1
fi

# 显示 Node.js 和 pnpm 版本
echo "📦 Node.js 版本: $(node -v)"
echo "📦 pnpm 版本: $(pnpm -v)"
echo ""

# 检查 node_modules 是否存在
if [ ! -d "node_modules" ]; then
    echo "📥 检测到未安装依赖，开始安装..."
    pnpm install
    if [ $? -ne 0 ]; then
        echo "❌ 依赖安装失败，请检查网络连接或 pnpm 配置"
        exit 1
    fi
    echo "✅ 依赖安装完成"
    echo ""
else
    echo "✅ 依赖已存在，跳过安装"
    echo ""
fi

# 检查后端服务是否运行
echo "🔍 检查后端服务连接..."
if curl -s http://localhost:8080/api/meeting/list > /dev/null 2>&1; then
    echo "✅ 后端服务连接正常"
else
    echo "⚠️  警告: 无法连接到后端服务 (http://localhost:8080)"
    echo "   请确保后端服务已启动"
fi
echo ""

# 启动开发服务器
echo "🚀 启动前端开发服务器..."
echo "   访问地址: http://localhost:3000"
echo "   API 代理: http://localhost:8080/api"
echo ""
echo "按 Ctrl+C 停止服务器"
echo "=========================================="
echo ""

pnpm run serve
