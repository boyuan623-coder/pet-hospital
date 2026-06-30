@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.11"
if not exist "%JAVA_HOME%\bin\java.exe" (
  echo Please set JAVA_HOME to JDK 17+ before building.
  exit /b 1
)
cd /d "%~dp0"
mvn %*
