@echo off
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build-docs.ps1" %*
exit /b %errorlevel%
