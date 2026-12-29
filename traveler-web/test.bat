@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Traveler Web - tests
call "%~dp0env.bat"
call "%~dp0db-start.bat" || (pause & exit /b 1)
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Console]::OutputEncoding=[Text.Encoding]::UTF8; mvn -B clean verify 2>&1 | ForEach-Object { \"$_\" } | Tee-Object -FilePath build.log"
pause
