@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Bookcatalog - mvn clean install (tests)
call "%~dp0env.bat"
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Console]::OutputEncoding=[Text.Encoding]::UTF8; mvn -B clean install 2>&1 | ForEach-Object { \"$_\" } | Tee-Object -FilePath build.log"
pause
