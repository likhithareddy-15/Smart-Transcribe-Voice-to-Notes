@echo off
REM Minimal Maven Wrapper for Windows
setlocal
set SCRIPT_DIR=%~dp0
rem remove trailing backslash if present
if "%SCRIPT_DIR:~-1%"=="\" set SCRIPT_DIR=%SCRIPT_DIR:~0,-1%
set WRAPPER_JAR=%SCRIPT_DIR%\.mvn\wrapper\maven-wrapper.jar
set MAVEN_MULTI_PROP=-Dmaven.multiModuleProjectDirectory="%SCRIPT_DIR%"
if not exist "%WRAPPER_JAR%" (
  echo maven-wrapper.jar not found in .mvn\wrapper\
  echo Run the helper script scripts\download-maven-wrapper.ps1 or generate the wrapper locally with Maven.
  exit /b 1
)
java %MAVEN_MULTI_PROP% -cp "%WRAPPER_JAR%" org.apache.maven.wrapper.MavenWrapperMain %*
