@echo off
title 小旅馆房态管理系统 - 前端
echo ========================================
echo   小旅馆房态管理系统 - 前端启动
echo ========================================
echo.
echo 正在切换到 frontend 目录...
cd /d "%~dp0frontend"
echo.
echo 当前目录: %cd%
echo.

echo 检查 node_modules 是否存在...
if not exist "node_modules" (
    echo node_modules 不存在，正在安装依赖...
    echo 这可能需要几分钟，请耐心等待...
    echo.
    call npm install
    if errorlevel 1 (
        echo.
        echo ========================================
        echo 依赖安装失败！
        echo 请确保已安装 Node.js (16+ 版本)
        echo ========================================
        pause
        exit /b 1
    )
    echo.
    echo 依赖安装完成！
)

echo.
echo 正在启动前端开发服务器（端口 3000）...
echo ========================================
echo 按 Ctrl+C 可以停止服务
echo ========================================
echo.
call npm run dev
pause
