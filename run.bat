@echo off
setlocal

set "JAVA_CMD=java"
where java >nul 2>nul
if errorlevel 1 (
    if exist "C:\Program Files\Apache NetBeans\jdk\bin\java.exe" (
        set "JAVA_CMD=C:\Program Files\Apache NetBeans\jdk\bin\java.exe"
    ) else (
        echo Java runtime tidak ditemukan di PATH maupun di Apache NetBeans.
        pause
        exit /b 1
    )
)

if not exist out\smarttraffic\Main.class (
    call "%~dp0compile.bat"
    if errorlevel 1 exit /b 1
)

echo Menjalankan Smart Traffic Light Simulator...
"%JAVA_CMD%" -cp out smarttraffic.Main
endlocal
