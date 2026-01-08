# Script de demarrage pour StockMaster
$ErrorActionPreference = "Stop"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "   StockMaster - Gestion de Stock" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

# Fonction pour vérifier si Maven est disponible
function Test-Maven {
    try {
        $null = Get-Command mvn -ErrorAction Stop
        return $true
    } catch {
        return $false
    }
}

# Vérifier si Maven est disponible
if (Test-Maven) {
    Write-Host "Maven detecte. Compilation et demarrage en cours..." -ForegroundColor Green
    Write-Host ""
    mvn clean compile javafx:run
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Erreur lors du demarrage!" -ForegroundColor Red
        Read-Host "Appuyez sur Entree pour quitter"
        exit 1
    }
} else {
    Write-Host "Maven n'est pas installe. Telechargement de Maven Wrapper..." -ForegroundColor Yellow
    
    # Créer le répertoire .mvn/wrapper s'il n'existe pas
    if (-not (Test-Path ".mvn\wrapper")) {
        New-Item -ItemType Directory -Path ".mvn\wrapper" -Force | Out-Null
    }
    
    # Télécharger Maven Wrapper si nécessaire
    if (-not (Test-Path "mvnw.cmd")) {
        Write-Host "Telechargement de Maven Wrapper..." -ForegroundColor Yellow
        
        # Télécharger mvnw
        $mvnwUrl = "https://raw.githubusercontent.com/takari/maven-wrapper/master/maven-wrapper/maven-wrapper.jar"
        Invoke-WebRequest -Uri $mvnwUrl -OutFile ".mvn\wrapper\maven-wrapper.jar" -ErrorAction SilentlyContinue
        
        # Créer mvnw.cmd
        $mvnwContent = @"
@echo off
@REM Maven Wrapper startup script
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM     https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.

setlocal

set MAVEN_PROJECTBASEDIR=%~dp0
if "%MAVEN_PROJECTBASEDIR%"=="" set MAVEN_PROJECTBASEDIR=%CD%
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

if not exist %WRAPPER_JAR% (
    echo Could not find %WRAPPER_JAR%
    exit /b 1
)

%JAVA_HOME%\bin\java.exe -Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR% %MAVEN_OPTS% -classpath %WRAPPER_JAR% "-Dmaven.home=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %*
if ERRORLEVEL 1 goto error
goto end

:error
set ERROR_CODE=1

:end
@endlocal & set ERROR_CODE=%ERROR_CODE%

if not "%ERROR_CODE%"=="" exit /b %ERROR_CODE%
"@
        Set-Content -Path "mvnw.cmd" -Value $mvnwContent -Encoding UTF8
    }
    
    Write-Host "Utilisation de Maven Wrapper..." -ForegroundColor Green
    Write-Host ""
    .\mvnw.cmd clean compile javafx:run
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Erreur lors du demarrage!" -ForegroundColor Red
        Write-Host "Veuillez installer Maven ou utiliser le script de compilation manuelle." -ForegroundColor Yellow
        Read-Host "Appuyez sur Entree pour quitter"
        exit 1
    }
}

Read-Host "Appuyez sur Entree pour quitter"
