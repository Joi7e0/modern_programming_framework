@echo off
setlocal
set "LABS=%USERPROFILE%\Documents\dds_labs"
if not defined PGBIN set "PGBIN=%LABS%\tools\pgsql\bin"
if not defined TW_PGDATA set "TW_PGDATA=%LABS%\pgdata_traveler_web"
"%PGBIN%\pg_ctl.exe" -D "%TW_PGDATA%" -m fast stop
