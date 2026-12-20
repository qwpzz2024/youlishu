@echo off
chcp 936 >nul
title AI Review - LAN Server
cd /d "%~dp0"
set "PORT=8765"
set /a TRY=0

rem 优先用内置的 Node（多线程、长连接，人多了也不容易卡死）
set "NODE=%USERPROFILE%\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\node\bin\node.exe"
if not exist "%NODE%" set "NODE="
if not defined NODE (
  where node >nul 2>nul && set "NODE=node"
)

if defined NODE (
  if exist "server.js" goto run_node
)

rem 退回 Python 方案
set "PY=%USERPROFILE%\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\python\python.exe"
if not exist "%PY%" set "PY="
if not defined PY (
  where py >nul 2>nul && set "PY=py"
)
if not defined PY (
  where python >nul 2>nul && set "PY=python"
)
if not defined PY (
  echo.
  echo   [ERROR] Node / Python not found.
  echo   Just double-click the html file instead.
  echo.
  pause
  exit /b 1
)
echo.
echo   Node not found, falling back to Python server...
echo.
for /f "delims=" %%i in ('powershell -NoProfile -Command "(Get-NetIPAddress -AddressFamily IPv4 ^| Where-Object { $_.IPAddress -notlike '127.*' -and $_.PrefixOrigin -ne 'WellKnown' } ^| Select-Object -First 1).IPAddress"') do set "IP=%%i"
echo   Phone (same WiFi):  http://%IP%:%PORT%/
echo   This PC:            http://127.0.0.1:%PORT%/
echo.
"%PY%" -m http.server %PORT% --bind 0.0.0.0
pause
exit /b 0

:run_node
set /a TRY+=1
"%NODE%" server.js
set "CODE=%ERRORLEVEL%"
if "%CODE%"=="0" goto done
if %TRY% GEQ 10 (
  echo.
  echo   Server stopped 10 times, giving up.
  pause
  exit /b 1
)
echo.
echo   Server exited with code %CODE%, restarting in 3s... (%TRY%/10)
timeout /t 3 >nul
goto run_node

:done
pause
