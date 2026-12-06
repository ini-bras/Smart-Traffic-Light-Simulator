@echo off
setlocal

set "JAVAC_CMD=javac"
where javac >nul 2>nul
if errorlevel 1 (
    if exist "C:\Program Files\Apache NetBeans\jdk\bin\javac.exe" (
        set "JAVAC_CMD=C:\Program Files\Apache NetBeans\jdk\bin\javac.exe"
    ) else (
        echo JDK javac tidak ditemukan di PATH maupun di Apache NetBeans.
        pause
        exit /b 1
    )
)

if not exist out mkdir out

echo Mengompilasi Smart Traffic Light Simulator...
"%JAVAC_CMD%" -encoding UTF-8 -d out ^
    src\smarttraffic\model\*.java ^
    src\smarttraffic\repository\*.java ^
    src\smarttraffic\core\*.java ^
    src\smarttraffic\ui\*.java ^
    src\smarttraffic\Main.java

if errorlevel 1 (
    echo Kompilasi gagal.
    pause
    exit /b 1
)

echo Kompilasi berhasil. Output berada di folder out\.
endlocal
