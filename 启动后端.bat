@echo off
title 小旅馆房态管理系统 - 后端
echo ========================================
echo   小旅馆房态管理系统 - 后端启动
echo ========================================
echo.
echo 正在切换到 backend 目录...
cd /d "%~dp0backend"
echo.
echo 当前目录: %cd%
echo.
echo 正在启动后端服务（端口 8080）...
echo 首次启动会自动下载 Maven 依赖，请耐心等待...
echo.
echo ========================================
echo 按 Ctrl+C 可以停止服务
echo ========================================
echo.
call mvnw.cmd spring-boot:run
pause
