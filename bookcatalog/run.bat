@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Bookcatalog - Spring MVC (port 8080)
call "%~dp0env.bat"
rem Lab 7: mail settings (MAIL_USERNAME, MAIL_PASSWORD, MAIL_TO) from a local file that is not in git
if exist "%~dp0mail.local.bat" (
  call "%~dp0mail.local.bat"
  echo Mail settings loaded from mail.local.bat
) else (
  echo mail.local.bat not found - e-mail sending is off. See mail.local.bat.example
)
call mvn -B -q install -DskipTests
if errorlevel 1 (
  echo BUILD FAILED
  pause
  exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Console]::OutputEncoding=[Text.Encoding]::UTF8; mvn -B -pl web spring-boot:run 2>&1 | ForEach-Object { \"$_\" } | Tee-Object -FilePath run.log"
pause
