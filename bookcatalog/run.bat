@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Bookcatalog - Spring MVC (port 8080)
call "%~dp0env.bat"
call mvn -B -q install -DskipTests
if errorlevel 1 (
  echo BUILD FAILED
  pause
  exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Console]::OutputEncoding=[Text.Encoding]::UTF8; mvn -B -pl web spring-boot:run 2>&1 | ForEach-Object { \"$_\" } | Tee-Object -FilePath run.log"
pause
