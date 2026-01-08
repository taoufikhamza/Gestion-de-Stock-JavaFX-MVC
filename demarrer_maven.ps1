# Script de demarrage avec Maven portable pour StockMaster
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

$mavenPath = ".\maven"

# Si Maven n'est pas installé, télécharger Maven portable
if (-not (Test-Maven)) {
    Write-Host "Maven n'est pas installe. Telechargement de Maven portable..." -ForegroundColor Yellow
    
    if (-not (Test-Path $mavenPath)) {
        New-Item -ItemType Directory -Path $mavenPath -Force | Out-Null
        
        Write-Host "Telechargement de Maven 3.9.6..." -ForegroundColor Yellow
        $mavenZip = "$mavenPath\apache-maven.zip"
        $mavenUrl = "https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
        
        try {
            Invoke-WebRequest -Uri $mavenUrl -OutFile $mavenZip -ErrorAction Stop
            Write-Host "Extraction de Maven..." -ForegroundColor Yellow
            Expand-Archive -Path $mavenZip -DestinationPath $mavenPath -Force
            Remove-Item $mavenZip -Force
            $mavenBin = Get-ChildItem -Path $mavenPath -Filter "apache-maven-*" -Directory | Select-Object -First 1
            if ($mavenBin) {
                Rename-Item -Path $mavenBin.FullName -NewName "maven" -Force
            }
            Write-Host "Maven telecharge avec succes!" -ForegroundColor Green
        } catch {
            Write-Host "Erreur lors du telechargement de Maven: $_" -ForegroundColor Red
            Write-Host "Veuillez installer Maven manuellement ou utiliser une autre methode." -ForegroundColor Yellow
            Read-Host "Appuyez sur Entree pour quitter"
            exit 1
        }
    }
    
    $mavenCmd = "$mavenPath\maven\bin\mvn.cmd"
    if (Test-Path $mavenCmd) {
        $env:Path = "$mavenPath\maven\bin;$env:Path"
        Write-Host "Maven portable pret!" -ForegroundColor Green
    } else {
        Write-Host "Erreur: Maven portable non trouve!" -ForegroundColor Red
        Read-Host "Appuyez sur Entree pour quitter"
        exit 1
    }
}

Write-Host "Compilation et demarrage en cours..." -ForegroundColor Green
Write-Host ""

# Exécuter Maven
mvn clean compile javafx:run

if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "Erreur lors du demarrage!" -ForegroundColor Red
    Read-Host "Appuyez sur Entree pour quitter"
    exit 1
}

Read-Host "Appuyez sur Entree pour quitter"
