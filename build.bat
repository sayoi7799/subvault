@echo off
echo === Building SubVault ===

echo [1/3] Building frontend...
cd /d D:\vibecoding\folder\subtitle-finder
call npm run build
if %errorlevel% neq 0 (echo Frontend build failed! && pause && exit /b 1)

echo [2/3] Copying frontend to backend...
if not exist "D:\vibecoding\folder\subtitle-finder-backend\src\main\resources\static" mkdir "D:\vibecoding\folder\subtitle-finder-backend\src\main\resources\static"
xcopy /e /y dist\* "D:\vibecoding\folder\subtitle-finder-backend\src\main\resources\static\"

echo [3/3] Building backend JAR...
cd /d D:\vibecoding\folder\subtitle-finder-backend
set JAVA_HOME=D:\jdk
set MAVEN_HOME=D:\vibecoding\folder\subtitle-finder-backend\maven-dist\apache-maven-3.9.6
set PATH=%MAVEN_HOME%\bin;%JAVA_HOME%\bin;%PATH%
call mvn package -DskipTests
if %errorlevel% neq 0 (echo Backend build failed! && pause && exit /b 1)

echo === Done ===
echo Run with: java -jar D:\vibecoding\folder\subtitle-finder-backend\target\subtitle-finder-backend-1.0.0.jar
pause
