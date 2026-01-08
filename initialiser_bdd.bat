@echo off
chcp 65001 >nul
echo ==========================================
echo    Initialisation de la base de donnees
echo ==========================================
echo.
echo Compilation en cours...
javac -encoding UTF-8 -d "out\production\StockMaster" -sourcepath src src\database\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Erreur de compilation!
    pause
    exit /b 1
)

echo.
echo Initialisation de la base de donnees...
echo.
cd out\production\StockMaster
java -cp ".;..\..\..\lib\mysql-connector-j-9.4.0.jar" database.Executedatabase
cd ..\..\..
pause

