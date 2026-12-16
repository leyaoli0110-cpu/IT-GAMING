@echo off
rem Starts practice mode. See README.txt.
call "%~dp0Run_Merged.bat" --args="--demo"
exit /b %ERRORLEVEL%
