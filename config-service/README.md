# config-service

Configuration centralisée (Spring Cloud Config Server, mode `native`).

| | |
|---|---|
| Port | 8888 |
| Profil Spring | `config,native` |
| Base de données | aucune |

## Rôle

Sert les fichiers de `src/main/resources/configurations/` (un par service). catalogue, commande, paiement et la Gateway
les chargent au démarrage avec `spring.config.import=optional:configserver:${CONFIG_SERVER_URI}`.

Exemple : `GET http://localhost:8888/catalogue-service/default`.

`SPRING_CLOUD_CONFIG_SERVER_NATIVE_SEARCHLOCATIONS=classpath:/configurations/` indique l'emplacement des fichiers.

## Build, tests et image

```bash
mvn clean package
docker build -t config-service:1.0 .
```

Santé : `GET /actuator/health`. Manifests Kubernetes : `../k8s/*-config-service-*.yaml`.
