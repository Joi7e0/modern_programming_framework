@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Bookcatalog - install portable psql
rem Lab 11: downloads psql into ..\..\tools\pgsql. Output is also saved to setup-psql.log
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Console]::OutputEncoding=[Text.Encoding]::UTF8; & '%~dp0setup-psql.ps1' 2>&1 | ForEach-Object { \"$_\" } | Tee-Object -FilePath setup-psql.log"
pause
