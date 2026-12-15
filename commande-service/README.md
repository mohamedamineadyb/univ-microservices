# commande-service

Gestion des commandes. Le nom et le prix des produits sont demandés à catalogue-service par OpenFeign, puis recopiés dans la commande.

| | |
|---|---|
| Port | 8082 |
| Profil Spring | `commande` |
| Base de données | PostgreSQL `commande_db` (hôte `commande-db`), utilisée uniquement par ce service |
| Dépend de | discovery-service, config-service, catalogue-service (OpenFeign) |

## API

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/v1/commandes` | Liste des commandes |
| GET | `/api/v1/commandes/{id}` | Détail d'une commande |
| POST | `/api/v1/commandes` | Création (appelle catalogue-service) |
| PATCH | `/api/v1/commandes/{id}/statut?statut=CONFIRMEE` | Changement de statut |
| DELETE | `/api/v1/commandes/{id}` | Suppression |

Statuts : `EN_ATTENTE`, `CONFIRMEE`, `EXPEDIEE`, `LIVREE`, `ANNULEE`.

Exemple de corps pour le `POST` :

```json
{"lignes": [{"produitId": 1, "quantite": 2}]}
```

Validation et erreurs : 400 si la commande n'a aucune ligne ou une quantité nulle ; 404 si elle n'existe pas ; 503 si catalogue-service est indisponible.

## Variables d'environnement

| Variable | Exemple |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `commande` |
| `DB_URL` | `jdbc:postgresql://commande-db:5432/commande_db` |
| `DB_USER` / `DB_PASSWORD` | voir `.env.example` à la racine |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | `http://discovery-service:8761/eureka/` |
| `CONFIG_SERVER_URI` | `http://config-service:8888` |

## Organisation du code

`controller` (API REST), `service` (logique métier), `domain` (entités JPA), `repository` (accès aux données),
`dto` (objets d'échange et mapper), `exception` (gestion globale des erreurs), `client` (appels OpenFeign).

## Build, tests et image

```bash
mvn clean package
docker build -t commande-service:1.0 .
```

Santé : `GET /actuator/health`. Manifests Kubernetes : `../k8s/*-commande-service-*.yaml`.
