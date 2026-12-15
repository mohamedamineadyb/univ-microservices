# discovery-service

Annuaire des services (Eureka Server).

| | |
|---|---|
| Port | 8761 |
| Profil Spring | `eureka` |
| Base de données | aucune |

## Rôle

catalogue, commande, paiement et la Gateway s'y enregistrent au démarrage. Les clients retrouvent ensuite une instance
par son nom logique (`lb://catalogue-service`, `@FeignClient(name = "commande-service")`), sans connaître son adresse.

Tableau de bord : `http://localhost:8761`.

`EUREKA_SERVER_ENABLESELFPRESERVATION=false` est utilisé en développement pour retirer plus vite les instances arrêtées.

## Build, tests et image

```bash
mvn clean package
docker build -t discovery-service:1.0 .
```

Santé : `GET /actuator/health`. Manifests Kubernetes : `../k8s/*-discovery-service-*.yaml`.
