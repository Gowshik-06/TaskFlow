@echo off
:: mvnw - Maven wrapper script for Windows
:: DayFlow requires Maven 3.9+ for Spring Boot 3.3.5 / Java 21 support.
:: Override MVN_DIR or MVN_PORTABLE before running.

set "SCRIPT_DIR=%~dp0"
set "WRAPPER_DIR=%SCRIPT_DIR%.mvn\wrapper"

:: Attempt to use bundled wrapper first
if exist "%WRAPPER_DIR%\maven-wrapper.jar" (
  java -jar "%WRAPPER_DIR%\maven-wrapper.jar" %*
  exit /B %ERRORLEVEL%
)

:: Fall back to portable Maven (set by CI/build environment)
if defined MVN_PORTABLE if exist "%MVN_PORTABLE%\bin\mvn" (
  call "%MVN_PORTABLE%\bin\mvn" %*
  exit /B %ERRORLEVEL%
)

:: Fall back to system Maven
call "C:\Program Files\Apache\Maven\bin\mvn" %*
exit /B %ERRORLEVEL%