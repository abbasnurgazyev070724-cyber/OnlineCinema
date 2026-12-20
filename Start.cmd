@echo off
setlocal
cd /d "%~dp0"
if exist "%USERPROFILE%\.jdks\temurin-21.0.13\bin\java.exe" set "JAVA_HOME=%USERPROFILE%\.jdks\temurin-21.0.13"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
where java >nul 2>&1 || (echo Install JDK 21 and set JAVA_HOME. & pause & exit /b 1)
echo Open http://127.0.0.1:8080 after startup. Press Ctrl+C to stop.
if exist online-cinema-1.0.0.jar (
  java -jar online-cinema-1.0.0.jar
) else if exist target\online-cinema-1.0.0.jar (
  java -jar target\online-cinema-1.0.0.jar
) else (
  call mvnw.cmd spring-boot:run
)
if errorlevel 1 pause
