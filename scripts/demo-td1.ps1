# Démonstration TD1 (§19.6) : démarrage, arrêt et redéploiement indépendant d'un microservice.
# Lancer depuis la racine du projet :  powershell -ExecutionPolicy Bypass -File scripts\demo-td1.ps1
# Appuyer sur Entrée entre chaque étape.

$ErrorActionPreference = "Continue"
$G = "http://localhost:9000/api/v1"
function Step($t) { Write-Host ""; Write-Host "=== $t" -ForegroundColor Cyan; [void](Read-Host "(Entrée pour continuer)") }
function Show-Call($method, $url, $body) {
    try {
        $r = if ($body) { Invoke-WebRequest -Method $method -Uri $url -Body $body -ContentType "application/json" -UseBasicParsing }
             else { Invoke-WebRequest -Method $method -Uri $url -UseBasicParsing }
        Write-Host "$method $url -> $($r.StatusCode)" -ForegroundColor Green; Write-Host $r.Content
    } catch {
        $code = $_.Exception.Response.StatusCode.value__
        Write-Host "$method $url -> $code" -ForegroundColor Yellow
        if ($_.ErrorDetails) { Write-Host $_.ErrorDetails.Message }
    }
}

Step "1. Démarrage de toute l'architecture (bases -> Eureka -> Config -> services -> Gateway)"
docker compose up -d --wait
docker compose ps

Step "2. Eureka : services enregistrés (ouvre le navigateur)"
Start-Process "http://localhost:8761"

Step "3. Parcours métier via la Gateway"
Show-Call GET  "$G/produits"
Show-Call POST "$G/commandes" '{"lignes":[{"produitId":1,"quantite":2}]}'
Show-Call GET  "$G/paiements"

Step "4. Arrêt du seul catalogue-service"
docker compose stop catalogue-service
Start-Sleep -Seconds 5
Show-Call GET  "$G/produits"                                              # 503 : plus d'instance
Show-Call POST "$G/commandes" '{"lignes":[{"produitId":1,"quantite":1}]}' # 503 propre via Feign
Show-Call GET  "$G/commandes"                                             # 200 : les autres continuent

Step "5. Redéploiement indépendant : rebuild + restart de catalogue-service uniquement"
docker compose up -d --build --no-deps --wait catalogue-service
Write-Host "Attente de la réinscription dans Eureka..."
Start-Sleep -Seconds 10
Show-Call GET  "$G/produits"
Show-Call POST "$G/commandes" '{"lignes":[{"produitId":1,"quantite":1}]}'
docker compose ps

Step "6. Arrêt propre en conservant les volumes de données"
docker compose down
docker volume ls | Select-String "_data"
