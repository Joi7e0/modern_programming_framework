@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Bookcatalog - check tables in Render PostgreSQL
rem Lab 11: runs db-check.sql against the Render database. Needs setup-psql.bat and db.local.bat.
rem Output is also saved to db-check.log
set "PSQL=%~dp0..\..\tools\pgsql\bin\psql.exe"
if not exist "%PSQL%" (
  echo psql not found: run setup-psql.bat first
  pause
  exit /b 1
)
if not exist "%~dp0db.local.bat" (
  echo db.local.bat not found - copy db.local.bat.example to db.local.bat and paste the External Database URL
  pause
  exit /b 1
)
call "%~dp0db.local.bat"
set PGCLIENTENCODING=UTF8
set PGSSLMODE=require
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Console]::OutputEncoding=[Text.Encoding]::UTF8; & $env:PSQL -X -f db-check.sql $env:DATABASE_URL 2>&1 | ForEach-Object { \"$_\" } | Tee-Object -FilePath db-check.log"
pause
