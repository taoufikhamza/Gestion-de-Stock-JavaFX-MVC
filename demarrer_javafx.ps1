# Script de demarrage avec modules JavaFX pour StockMaster
$ErrorActionPreference = "Stop"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "   StockMaster - Gestion de Stock" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

# Créer les répertoires nécessaires
if (-not (Test-Path "out\production\StockMaster")) {
    New-Item -ItemType Directory -Path "out\production\StockMaster" -Force -Recurse | Out-Null
}

# Vérifier que les JARs JavaFX existent
$javafxJars = @("javafx-base-21.jar", "javafx-controls-21.jar", "javafx-fxml-21.jar", "javafx-graphics-21.jar")
$missingJars = @()
foreach ($jar in $javafxJars) {
    if (-not (Test-Path "lib\$jar")) {
        $missingJars += $jar
    }
}

if ($missingJars.Count -gt 0) {
    Write-Host "JARs JavaFX manquants: $($missingJars -join ', ')" -ForegroundColor Red
    Write-Host "Veuillez executer demarrer_simple.ps1 d'abord pour telecharger les dependances." -ForegroundColor Yellow
    Read-Host "Appuyez sur Entree pour quitter"
    exit 1
}

Write-Host "Compilation en cours..." -ForegroundColor Yellow

# Construire le module path avec tous les JARs
$modulePath = (Get-ChildItem "lib\*.jar" | ForEach-Object { $_.FullName }) -join ";"

# Construire le classpath (sans JavaFX pour la compilation, on utilise --module-path)
$classpath = "out\production\StockMaster"
$nonJavafxJars = Get-ChildItem "lib\*.jar" | Where-Object { $_.Name -notlike "javafx-*" }
foreach ($jar in $nonJavafxJars) {
    $classpath += ";$($jar.FullName)"
}

# Compiler tous les fichiers Java
$javaFiles = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse
$sourceFiles = $javaFiles | ForEach-Object { $_.FullName }

if ($sourceFiles.Count -eq 0) {
    Write-Host "Aucun fichier Java trouve!" -ForegroundColor Red
    Read-Host "Appuyez sur Entree pour quitter"
    exit 1
}

# Compiler avec modules JavaFX
$javacArgs = @(
    "-encoding", "UTF-8"
    "-d", "out\production\StockMaster"
    "-cp", $classpath
    "--module-path", $modulePath
    "--add-modules", "javafx.controls,javafx.fxml"
) + $sourceFiles

javac @javacArgs

if ($LASTEXITCODE -ne 0) {
    Write-Host "Erreur de compilation!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Note: Si vous voyez des erreurs de modules, essayez d'installer Maven et utilisez:" -ForegroundColor Yellow
    Write-Host "  mvn clean compile javafx:run" -ForegroundColor Yellow
    Read-Host "Appuyez sur Entree pour quitter"
    exit 1
}

Write-Host "Compilation reussie!" -ForegroundColor Green
Write-Host ""
Write-Host "Demarrage de l'application..." -ForegroundColor Green
Write-Host ""

# Copier les ressources
if (Test-Path "src\main\resources") {
    Copy-Item -Path "src\main\resources\*" -Destination "out\production\StockMaster" -Recurse -Force
}

# Lancer l'application avec modules JavaFX
Push-Location "out\production\StockMaster"
$fullModulePath = (Get-ChildItem "..\..\..\lib\*.jar" | ForEach-Object { $_.FullName }) -join ";"
$fullClasspath = ".;$classpath"

$javaArgs = @(
    "--module-path", $fullModulePath
    "--add-modules", "javafx.controls,javafx.fxml"
    "-cp", $fullClasspath
    "org.stockmaster.App"
)

java @javaArgs
$exitCode = $LASTEXITCODE
Pop-Location

if ($exitCode -ne 0) {
    Write-Host ""
    Write-Host "Erreur lors du demarrage!" -ForegroundColor Red
    Write-Host "Essayez d'utiliser Maven avec: mvn clean compile javafx:run" -ForegroundColor Yellow
}

Read-Host "Appuyez sur Entree pour quitter"
