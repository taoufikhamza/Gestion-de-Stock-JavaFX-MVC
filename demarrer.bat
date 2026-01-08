@echo off
chcp 65001 >nul
echo ==========================================
echo    StockMaster - Gestion de Stock
echo ==========================================
echo.
echo Compilation en cours...
javac -encoding UTF-8 -d "out\production\StockMaster" -sourcepath src src\Main.java

if %ERRORLEVEL% NEQ 0 (
    echo Erreur de compilation!
    pause
    exit /b 1
)

echo.
echo Demarrage de l'application...
echo.
cd out\production\StockMaster
java -cp ".;..\..\..\lib\mysql-connector-j-9.4.0.jar" Main
cd ..\..\..
pause

