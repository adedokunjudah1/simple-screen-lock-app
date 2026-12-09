@echo off
rem Simple Screen Lock - Gradle launcher for Windows.
rem Downloads the Gradle distribution once, then runs it.

setlocal
set GRADLE_VERSION=8.7
if "%GRADLE_USER_HOME%"=="" set "GRADLE_USER_HOME=%USERPROFILE%\.gradle"
set "DIST_DIR=%GRADLE_USER_HOME%\wrapper\dists"
set "DIST_ZIP=%DIST_DIR%\gradle-%GRADLE_VERSION%-bin.zip"
set "GRADLE_BIN=%DIST_DIR%\gradle-%GRADLE_VERSION%\bin\gradle.bat"

if exist "%GRADLE_BIN%" goto run

if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"
if not exist "%DIST_ZIP%" (
    echo Downloading Gradle %GRADLE_VERSION% ...
    powershell -NoProfile -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%DIST_ZIP%'"
)
echo Unpacking Gradle %GRADLE_VERSION% ...
powershell -NoProfile -Command "Expand-Archive -Force '%DIST_ZIP%' '%DIST_DIR%'"

:run
call "%GRADLE_BIN%" %*
endlocal
