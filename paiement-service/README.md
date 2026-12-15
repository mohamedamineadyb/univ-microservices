# paiement-service

Gestion des paiements. Le montant est demandé à commande-service par OpenFeign.

| | |
|---|---|
| Port | 8083 |
| Profil Spring | `paiement` |
| Base de données | PostgreSQL `paiement_db` (hôte `paiement-db`), utilisée uniquement par ce service |
| Dépend de | discovery-service, config-service, commande-service (OpenFeign) |

## API

| Méthode | Chemin | Description |
|---|---|---|
| GET | `/api/v1/paiements` | Liste des paiements |
| GET | `/api/v1/paiements/{id}` | Détail d'un paiement |
| GET | `/api/v1/paiements/commande/{commandeId}` | Paiements d'une commande |
| POST | `/api/v1/paiements` | Création (appelle commande-service) |
| DELETE | `/api/v1/paiements/{id}` | Suppression |

Modes de paiement : `CARTE_BANCAIRE`, `VIREMENT`, `PAYPAL`, `ESPECES`.

Exemple de corps pour le `POST` :

```json
{"commandeId": 1, "modePaiement": "CARTE_BANCAIRE"}
```

Validation et erreurs : 400 si la commande est absente de la requête ou le mode de paiement inconnu ; 404 si le paiement n'existe pas ; 503 si commande-service est indisponible.

## Variables d'environnement

| Variable | Exemple |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `paiement` |
| `DB_URL` | `jdbc:postgresql://paiement-db:5432/paiement_db` |
| `DB_USER` / `DB_PASSWORD` | voir `.env.example` à la racine |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | `http://discovery-service:8761/eureka/` |
| `CONFIG_SERVER_URI` | `http://config-service:8888` |

## Organisation du code

`controller` (API REST), `service` (logique métier), `domain` (entités JPA), `repository` (accès aux données),
`dto` (objets d'échange et mapper), `exception` (gestion globale des erreurs), `client` (appels OpenFeign).

## Build, tests et image

```bash
mvn clean package
docker build -t paiement-service:1.0 .
```

Santé : `GET /actuator/health`. Manifests Kubernetes : `../k8s/*-paiement-service-*.yaml`.
