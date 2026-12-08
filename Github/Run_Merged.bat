@echo off
setlocal
cd /d "%~dp0"

rem Use an installed IntelliJ Temurin 21 if JAVA_HOME has not been set.
if not defined JAVA_HOME (
    for /d %%J in ("%USERPROFILE%\.jdks\temurin-21*") do (
        if exist "%%~fJ\bin\java.exe" set "JAVA_HOME=%%~fJ"
    )
)

call gradlew.bat run %*
set "result=%ERRORLEVEL%"
if not "%result%"=="0" (
    echo Gradle could not finish. Check the error above and use Java 21.
    pause
)
exit /b %result%
