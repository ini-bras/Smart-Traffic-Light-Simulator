@echo off
setlocal

call "%~dp0compile.bat"
if errorlevel 1 exit /b 1

set "JAR_CMD=jar"
where jar >nul 2>nul
if errorlevel 1 (
    if exist "C:\Program Files\Apache NetBeans\jdk\bin\jar.exe" (
        set "JAR_CMD=C:\Program Files\Apache NetBeans\jdk\bin\jar.exe"
    ) else (
        echo Utilitas jar tidak ditemukan di PATH maupun di Apache NetBeans.
        pause
        exit /b 1
    )
)

echo Membuat SmartTrafficLightSimulator.jar...
"%JAR_CMD%" --create --file SmartTrafficLightSimulator.jar --main-class smarttraffic.Main -C out .

if errorlevel 1 (
    echo Gagal membuat file JAR.
    pause
    exit /b 1
)

echo File SmartTrafficLightSimulator.jar berhasil dibuat.
endlocal
