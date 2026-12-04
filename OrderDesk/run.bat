@echo off
setlocal

set "ROOT=%~dp0"
set "MYSQL_JAR=%ROOT%lib\mysql-connector-j.jar"

if not exist "%MYSQL_JAR%" (
    for /r "%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j" %%F in (mysql-connector-j-*.jar) do set "MYSQL_JAR=%%F"
)

if not exist "%MYSQL_JAR%" (
    echo MySQL Connector/J was not found.
    echo Place mysql-connector-j.jar in the project's lib folder.
    exit /b 1
)

where javac >nul 2>nul
if errorlevel 1 (
    echo Java JDK not found. Install a JDK and add its bin folder to PATH.
    exit /b 1
)

if not exist "%ROOT%bin" mkdir "%ROOT%bin"

javac -source 8 -target 8 -cp "%MYSQL_JAR%" -sourcepath "%ROOT%src\java" -d "%ROOT%bin" "%ROOT%src\java\com\orderdesk\Main.java"
if errorlevel 1 exit /b 1

java -cp "%ROOT%bin;%MYSQL_JAR%" com.orderdesk.Main
