@echo off
rem Starts a separate PostgreSQL server for this project (port 5434). The lab server on port 5432 is not touched.
setlocal
set "LABS=%USERPROFILE%\Documents\dds_labs"
if not defined PGBIN set "PGBIN=%LABS%\tools\pgsql\bin"
if not defined TW_PGDATA set "TW_PGDATA=%LABS%\pgdata_traveler_web"
if not exist "%PGBIN%\pg_ctl.exe" (
  echo PostgreSQL not found in %PGBIN%. Set PGBIN or use: docker compose up -d
  exit /b 1
)
"%PGBIN%\pg_ctl.exe" -D "%TW_PGDATA%" status >nul 2>&1 && (echo PostgreSQL is already running & exit /b 0)
set "PGPASSWORD=traveler_web"
if not exist "%TW_PGDATA%\PG_VERSION" (
  >"%TEMP%\tw_pw.txt" echo traveler_web
  "%PGBIN%\initdb.exe" -D "%TW_PGDATA%" -U traveler_web --pwfile="%TEMP%\tw_pw.txt" -A scram-sha-256 -E UTF8 --locale=C --locale-provider=icu --icu-locale=uk || exit /b 1
  del "%TEMP%\tw_pw.txt"
  set "NEWDB=1"
)
"%PGBIN%\pg_ctl.exe" -D "%TW_PGDATA%" -o "-p 5434 -c listen_addresses=127.0.0.1" -l "%TW_PGDATA%\server.log" -w start >nul || exit /b 1
if defined NEWDB (
  "%PGBIN%\createdb.exe" -h 127.0.0.1 -p 5434 -U traveler_web traveler_web || exit /b 1
  "%PGBIN%\createdb.exe" -h 127.0.0.1 -p 5434 -U traveler_web traveler_web_test || exit /b 1
)
echo PostgreSQL is running on port 5434
