#!/bin/bash

echo "智能医院管理系统启动脚本"
echo "========================="

# 检查Java是否已安装
if ! command -v java &> /dev/null; then
    echo "错误: 未找到Java，请先安装Java 17+"
    exit 1
fi

# 检查Node.js是否已安装
if ! command -v node &> /dev/null; then
    echo "错误: 未找到Node.js，请先安装Node.js 20+"
    exit 1
fi

# 检查npm是否已安装
if ! command -v npm &> /dev/null; then
    echo "错误: 未找到npm，请先安装npm"
    exit 1
fi

# 启动后端服务
echo "启动后端服务..."
cd "$(dirname "$0")"
nohup mvn spring-boot:run > backend.log 2>&1 &

# 等待后端服务启动
sleep 10

# 启动前端服务
echo "启动前端服务..."
cd hospital_ui
nohup npm run dev > frontend.log 2>&1 &

echo "服务已启动，请检查日志文件 backend.log 和 frontend.log"
echo "前端访问地址: http://localhost:5173"
echo "后端API地址: http://localhost:8080"