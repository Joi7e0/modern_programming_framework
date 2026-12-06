@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Guestbook - mvn jetty:run
for /d %%D in ("%~dp0..\tools\jdk-21*") do set "JAVA_HOME=%%~fD"
set "MAVEN_HOME=%~dp0..\tools\apache-maven-3.9.11"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
(java -version & call mvn -version) > versions.txt 2>&1
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Console]::OutputEncoding=[Text.Encoding]::UTF8; mvn -B jetty:run 2>&1 | ForEach-Object { \"$_\" } | Tee-Object -FilePath run.log"
pause
