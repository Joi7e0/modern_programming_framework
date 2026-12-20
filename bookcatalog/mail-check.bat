@echo off
rem Checks the format of mail.local.bat WITHOUT showing the login or password.
rem Prints only variable names, lengths and yes/no checks. Output: mail-check.log
if not exist "%~dp0mail.local.bat" (
  echo mail.local.bat not found
  pause
  exit /b 1
)
call "%~dp0mail.local.bat"
powershell -NoProfile -ExecutionPolicy Bypass -Command "& { Get-ChildItem env: | Where-Object { $_.Name -like 'MAIL*' } | ForEach-Object { $v = $_.Value; $o = '[' + $_.Name + '] length=' + $v.Length + ' spaces=' + $v.Contains(' ') + ' quotes=' + $v.Contains([char]34); if ($_.Name -eq 'MAIL_PASSWORD') { $o += ' only_a-z=' + ($v -cmatch '^[a-z]+$') + ' letters_without_spaces=' + ($v -replace ' ','').Length } else { $o += ' ends_gmail=' + ($v -match '@gmail[.]com$') }; $o } }" > "%~dp0mail-check.log"
type "%~dp0mail-check.log"
pause
