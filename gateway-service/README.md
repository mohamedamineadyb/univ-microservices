# gateway-service

Point d'entrée unique des API (Spring Cloud Gateway MVC).

| | |
|---|---|
| Port | 9000 |
| Profil Spring | `gateway` |
| Base de données | aucune |

## Routes

| Chemin | Service cible |
|---|---|
| `/api/v1/produits/**` | `lb://catalogue-service` |
| `/api/v1/commandes/**` | `lb://commande-service` |
| `/api/v1/paiements/**` | `lb://paiement-service` |

Les instances sont trouvées dans Eureka. Si le service cible est indisponible, la Gateway répond 503.

## Variables d'environnement

| Variable | Exemple |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `gateway` |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | `http://discovery-service:8761/eureka/` |
| `CONFIG_SERVER_URI` | `http://config-service:8888` |

## Build, tests et image

```bash
mvn clean package
docker build -t gateway-service:1.0 .
```

Santé : `GET /actuator/health`. Manifests Kubernetes : `../k8s/*-gateway-service-*.yaml`.
