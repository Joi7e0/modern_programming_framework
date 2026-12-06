@echo off
cd /d "%~dp0"
title Guestbook - setup JDK and Maven
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0setup-tools.ps1"
timeout /t 5
