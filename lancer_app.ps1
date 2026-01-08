# Script pour lancer StockMaster
$ErrorActionPreference = "Stop"

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "   StockMaster - Demarrage" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

$mavenRepo = "$env:USERPROFILE\.m2\repository"

# Vérifier que le projet est compilé
if (-not (Test-Path "target\classes\org\stockmaster\App.class")) {
    Write-Host "Erreur: Le projet n'est pas compile!" -ForegroundColor Red
    Write-Host "Veuillez compiler le projet d'abord avec IntelliJ ou Maven." -ForegroundColor Yellow
    Read-Host "Appuyez sur Entree pour quitter"
    exit 1
}

# Construire le module path JavaFX
$javafxModules = @("javafx-base", "javafx-controls", "javafx-fxml", "javafx-graphics")
$modulePath = @()

foreach ($module in $javafxModules) {
    $jarPath = Get-ChildItem "$mavenRepo\org\openjfx\$module\21" -Recurse -Filter "*.jar" -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
    if ($jarPath) {
        $moduleDir = Split-Path $jarPath -Parent
        $modulePath += $moduleDir
        Write-Host "[OK] Module $module trouve: $moduleDir" -ForegroundColor Green
    } else {
        Write-Host "[ERREUR] Module $module non trouve!" -ForegroundColor Red
        Read-Host "Appuyez sur Entree pour quitter"
        exit 1
    }
}

$modulePathStr = $modulePath -join ";"

# Construire le classpath avec les autres dépendances
$classpath = "."
$otherDeps = @(
    "$mavenRepo\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar",
    "$mavenRepo\org\kordamp\ikonli\ikonli-javafx\12.3.1\ikonli-javafx-12.3.1.jar",
    "$mavenRepo\org\kordamp\ikonli\ikonli-fontawesome5-pack\12.3.1\ikonli-fontawesome5-pack-12.3.1.jar"
)

foreach ($dep in $otherDeps) {
    if (Test-Path $dep) {
        $classpath += ";$dep"
        Write-Host "[OK] Dependance trouvee: $(Split-Path $dep -Leaf)" -ForegroundColor Green
    } else {
        Write-Host "[ATTENTION] Dependance non trouvee: $dep" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "Demarrage de l'application StockMaster..." -ForegroundColor Green
Write-Host ""

# Lancer l'application
Push-Location "target\classes"

try {
    java --module-path $modulePathStr `
         --add-modules javafx.controls,javafx.fxml `
         -cp $classpath `
         org.stockmaster.App
} catch {
    Write-Host "Erreur lors du lancement: $_" -ForegroundColor Red
} finally {
    Pop-Location
}

Read-Host "Appuyez sur Entree pour quitter"
