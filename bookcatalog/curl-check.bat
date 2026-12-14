@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Bookcatalog - curl check (port 8080)
rem Start run.bat first. Output is also saved to curl-check.log
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Console]::OutputEncoding=[Text.Encoding]::UTF8; cmd /c curl-requests.cmd 2>&1 | ForEach-Object { \"$_\" } | Tee-Object -FilePath curl-check.log"
pause
