# Script de demarrage simple pour StockMaster (sans Maven)
$ErrorActionPreference = "Stop"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "   StockMaster - Gestion de Stock" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

# Créer les répertoires nécessaires
if (-not (Test-Path "lib")) {
    New-Item -ItemType Directory -Path "lib" -Force | Out-Null
}
if (-not (Test-Path "out\production\StockMaster")) {
    New-Item -ItemType Directory -Path "out\production\StockMaster" -Force -Recurse | Out-Null
}

# Télécharger les dépendances si nécessaire
$dependencies = @{
    "mysql-connector-j-9.4.0.jar" = "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.4.0/mysql-connector-j-9.4.0.jar"
    "javafx-controls-21.jar" = "https://repo1.maven.org/maven2/org/openjfx/javafx-controls/21/javafx-controls-21.jar"
    "javafx-fxml-21.jar" = "https://repo1.maven.org/maven2/org/openjfx/javafx-fxml/21/javafx-fxml-21.jar"
    "javafx-base-21.jar" = "https://repo1.maven.org/maven2/org/openjfx/javafx-base/21/javafx-base-21.jar"
    "javafx-graphics-21.jar" = "https://repo1.maven.org/maven2/org/openjfx/javafx-graphics/21/javafx-graphics-21.jar"
    "ikonli-javafx-12.3.1.jar" = "https://repo1.maven.org/maven2/org/kordamp/ikonli/ikonli-javafx/12.3.1/ikonli-javafx-12.3.1.jar"
    "ikonli-fontawesome5-pack-12.3.1.jar" = "https://repo1.maven.org/maven2/org/kordamp/ikonli/ikonli-fontawesome5-pack/12.3.1/ikonli-fontawesome5-pack-12.3.1.jar"
}

Write-Host "Verification des dependances..." -ForegroundColor Yellow
foreach ($dep in $dependencies.GetEnumerator()) {
    $jarPath = "lib\$($dep.Key)"
    if (-not (Test-Path $jarPath)) {
        Write-Host "Telechargement de $($dep.Key)..." -ForegroundColor Yellow
        try {
            Invoke-WebRequest -Uri $dep.Value -OutFile $jarPath -ErrorAction Stop
            Write-Host "  [OK] $($dep.Key) telecharge" -ForegroundColor Green
        } catch {
            Write-Host "  [ERREUR] Erreur lors du telechargement de $($dep.Key)" -ForegroundColor Red
            Write-Host "    URL: $($dep.Value)" -ForegroundColor Gray
        }
    } else {
        Write-Host "  [OK] $($dep.Key) deja present" -ForegroundColor Green
    }
}

# Construire le classpath
$classpath = "out\production\StockMaster"
foreach ($jar in (Get-ChildItem "lib\*.jar")) {
    $classpath += ";$($jar.FullName)"
}

Write-Host ""
Write-Host "Compilation en cours..." -ForegroundColor Yellow

# Compiler tous les fichiers Java
$javaFiles = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse
$sourceFiles = $javaFiles | ForEach-Object { $_.FullName }

if ($sourceFiles.Count -eq 0) {
    Write-Host "Aucun fichier Java trouve!" -ForegroundColor Red
    Read-Host "Appuyez sur Entree pour quitter"
    exit 1
}

# Compiler avec classpath uniquement (les JARs JavaFX de Maven ne sont pas des modules)
$javacArgs = @(
    "-encoding", "UTF-8"
    "-d", "out\production\StockMaster"
    "-cp", $classpath
) + $sourceFiles

javac @javacArgs

if ($LASTEXITCODE -ne 0) {
    Write-Host "Erreur de compilation!" -ForegroundColor Red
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

# Lancer l'application
Push-Location "out\production\StockMaster"
$javaArgs = @(
    "-cp", ".;$classpath"
    "org.stockmaster.App"
)

java @javaArgs
$exitCode = $LASTEXITCODE
Pop-Location

if ($exitCode -ne 0) {
    Write-Host ""
    Write-Host "Erreur lors du demarrage!" -ForegroundColor Red
}

Read-Host "Appuyez sur Entree pour quitter"
