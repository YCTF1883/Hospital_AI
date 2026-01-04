@echo off
echo 智能医院管理系统启动脚本
echo =========================

REM 检查Java是否已安装
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Java，请先安装Java 17+
    pause
    exit /b 1
)

REM 检查Node.js是否已安装
node -v >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Node.js，请先安装Node.js 20+
    pause
    exit /b 1
)

REM 检查npm是否已安装
npm -v >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到npm，请先安装npm
    pause
    exit /b 1
)

echo 启动后端服务...
cd /d "%~dp0"

REM 启动后端服务
start "Hospital_AI_Backend" cmd /c "mvn spring-boot:run"

REM 等待后端服务启动
timeout /t 10 /nobreak >nul

echo 启动前端服务...
cd hospital_ui

REM 启动前端服务
start "Hospital_AI_Frontend" cmd /c "npm run dev"

echo 服务已启动
echo 前端访问地址: http://localhost:5173
echo 后端API地址: http://localhost:8080
pause