# univ-microservices — TD1 (Docker / Compose) & TD2 (Kubernetes / Minikube)

Migration du projet `slamalotfi/univ` en six applications Spring Boot autonomes,
conteneurisées avec Docker et Docker Compose (TD1), puis déployées sur Minikube (TD2).

| Service | Rôle | Port | Base |
|---|---|---|---|
| [discovery-service](discovery-service/README.md) | Eureka Server | 8761 | — |
| [config-service](config-service/README.md) | Spring Cloud Config (native) | 8888 | — |
| [catalogue-service](catalogue-service/README.md) | Produits `/api/v1/produits` | 8081 | catalogue-db |
| [commande-service](commande-service/README.md) | Commandes `/api/v1/commandes` (Feign → catalogue) | 8082 | commande-db |
| [paiement-service](paiement-service/README.md) | Paiements `/api/v1/paiements` (Feign → commande) | 8083 | paiement-db |
| [gateway-service](gateway-service/README.md) | Spring Cloud Gateway MVC (point d'entrée unique) | 9000 | — |

Images publiées sur Docker Hub : [medshop](https://hub.docker.com/u/medshop) (`medshop/<service>:1.0`).

## Structure

| Dossier / fichier | Contenu |
|---|---|
| `*-service/` | Code, `pom.xml`, configuration et `Dockerfile` de chaque microservice |
| `docker-compose.yml`, `.env.example` | Orchestration locale : 6 services + 3 bases PostgreSQL, healthchecks, volumes |
| `k8s/` | Manifests Kubernetes : ConfigMaps, Secrets (valeurs de démonstration), PVC, Deployments, Services, NodePort, Ingress |
| `docs/schemas/` | Schémas : architecture initiale, architecture microservices, architecture Kubernetes |
| `rapport/` | Comptes rendus TD1 et TD2 (PDF) |
| `scripts/` | `tests-api.sh` (tests des API), `run-individuel.sh` (lancement conteneur par conteneur), `demo-td1.ps1` (démonstration) |

## TD1 — Docker Compose

```powershell
mvn clean package                    # depuis la racine : 6 services + tests
docker compose up -d --build --wait
docker compose ps
bash scripts/tests-api.sh            # tests via la Gateway (http://localhost:9000)
docker compose logs -f
docker compose down                  # conserve les volumes de données
```

Lancement sans Compose (TD1 §14) : `bash scripts/run-individuel.sh start`, puis `verif` et `clean`.

## TD2 — Kubernetes / Minikube

```powershell
minikube start --driver=docker
minikube addons enable dashboard
minikube addons enable ingress
minikube addons enable metrics-server
foreach ($s in "discovery","config","catalogue","commande","paiement","gateway") { minikube image load "$s-service:1.0" }
kubectl apply -f k8s/
kubectl get pods -w
kubectl port-forward svc/gateway-service 9000:9000
```

Ingress : `minikube tunnel` (terminal administrateur), puis ajouter `127.0.0.1 univ.local` dans
`C:\Windows\System32\drivers\etc\hosts`, et tester `http://univ.local/api/v1/produits`.

Nettoyage en conservant les données :

```powershell
kubectl delete deploy,svc,ingress,cm,secret -l app.kubernetes.io/part-of=univ-ecommerce
minikube stop
```
