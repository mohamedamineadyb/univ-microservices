# catalogue-service

Gestion du catalogue de produits.

| | |
|---|---|
| Port | 8081 |
| Profil Spring | `catalogue` |
| Base de données | PostgreSQL `catalogue_db` (hôte `catalogue-db`), utilisée uniquement par ce service |
| Dépend de | discovery-service, config-service |

## API

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/v1/produits` | Liste des produits |
| GET | `/api/v1/produits/{id}` | Détail d'un produit |
| POST | `/api/v1/produits` | Création |
| PUT | `/api/v1/produits/{id}` | Modification |
| DELETE | `/api/v1/produits/{id}` | Suppression |

Exemple de corps pour le `POST` :

```json
{"nom": "Clavier", "description": "USB", "prix": 25.5, "quantiteStock": 10}
```

Validation et erreurs : 400 si le nom est vide, le prix négatif ou nul, ou le stock négatif ; 404 si le produit n'existe pas.

## Variables d'environnement

| Variable | Exemple |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `catalogue` |
| `DB_URL` | `jdbc:postgresql://catalogue-db:5432/catalogue_db` |
| `DB_USER` / `DB_PASSWORD` | voir `.env.example` à la racine |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | `http://discovery-service:8761/eureka/` |
| `CONFIG_SERVER_URI` | `http://config-service:8888` |

## Organisation du code

`controller` (API REST), `service` (logique métier), `domain` (entités JPA), `repository` (accès aux données),
`dto` (objets d'échange et mapper), `exception` (gestion globale des erreurs).

## Build, tests et image

```bash
mvn clean package
docker build -t catalogue-service:1.0 .
```

Santé : `GET /actuator/health`. Manifests Kubernetes : `../k8s/*-catalogue-service-*.yaml`.
