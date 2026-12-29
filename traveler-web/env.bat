@echo off
rem JDK/Maven: portable copies in ..\..\tools (next to the repository), otherwise whatever is on PATH
if exist "%~dp0..\..\tools\apache-maven-3.9.11\bin\mvn.cmd" (
  for /d %%D in ("%~dp0..\..\tools\jdk-21*") do set "JAVA_HOME=%%~fD"
  set "MAVEN_HOME=%~dp0..\..\tools\apache-maven-3.9.11"
)
if defined MAVEN_HOME set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
set "MAVEN_OPTS=-Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8"
