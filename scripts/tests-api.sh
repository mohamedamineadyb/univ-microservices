#!/usr/bin/env bash
# Tests des API via la Gateway. Usage : bash scripts/tests-api.sh [url_gateway]
G=${1:-http://localhost:9000}/api/v1; H='Content-Type: application/json'
t() { echo; echo "### $1"; shift; curl -s -w '\n-> HTTP %{http_code}\n' "$@"; }
t "POST produit"                  -X POST $G/produits  -H "$H" -d '{"nom":"Ecran 27","description":"IPS","prix":199.9,"quantiteStock":4}'
P=$(curl -s $G/produits | grep -oE '"id":[0-9]+' | tail -1 | cut -d: -f2)
t "GET produits"                  $G/produits
t "POST commande (Feign -> catalogue, produit $P)" -X POST $G/commandes -H "$H" -d "{\"lignes\":[{\"produitId\":$P,\"quantite\":2}]}"
C=$(curl -s $G/commandes | grep -oE '"id":[0-9]+,"dateCommande' | tail -1 | grep -oE '[0-9]+')
t "POST paiement (Feign -> commande $C)" -X POST $G/paiements -H "$H" -d "{\"commandeId\":$C,\"modePaiement\":\"CARTE_BANCAIRE\"}"
t "GET paiements"                 $G/paiements
t "Validation : prix negatif et nom vide -> 400" -X POST $G/produits -H "$H" -d '{"nom":"","prix":-5,"quantiteStock":1}'
t "Validation : mode de paiement inconnu -> 400" -X POST $G/paiements -H "$H" -d '{"commandeId":1,"modePaiement":"BITCOIN"}'
t "Produit inexistant -> 404"     $G/produits/99999
