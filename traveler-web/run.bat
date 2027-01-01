@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Traveler Web (port 8080)
call "%~dp0env.bat"
call "%~dp0db-start.bat" || (pause & exit /b 1)
call mvn -B -q spring-boot:run
pause
