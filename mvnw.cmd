@REM ============================================================
@REM  Hospital RBAC System — Maven Wrapper for Windows
@REM  Uses cached Maven at %USERPROFILE%\.m2\wrapper\dists
@REM ============================================================
@echo off
setlocal

SET "MVN_BASE=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.12"
SET "MVN_CMD="

FOR /D %%D IN ("%MVN_BASE%\*") DO (
    IF EXIST "%%D\bin\mvn.cmd" (
        SET "MVN_CMD=%%D\bin\mvn.cmd"
    )
)

IF "%MVN_CMD%"=="" (
    echo [ERROR] Maven not found in %MVN_BASE%
    echo Please run: mvn wrapper:wrapper   or install Maven manually.
    exit /b 1
)

"%MVN_CMD%" %*
