# Nexskill Backend

API REST Spring Boot du projet Nexskill.

## Prérequis

- Docker Desktop avec Docker Compose, ou Java 17 et Maven.
- Un fichier `.env` dans le dossier `backend`.
- Une clé IA si les fonctionnalités Spring AI sont utilisées.

## Variables d’environnement

Créer `backend/.env` avec les variables nécessaires :

```env
POSTGRES_DB=nexskill
POSTGRES_USER=ismail
POSTGRES_PASSWORD=change-this-password
DB_HOST=localhost
DB_PORT=5432
DEEPSEEK_API_KEY=your-api-key
```

Le fichier `.env` contient des secrets et ne doit pas être commité.

## Lancer avec Docker Compose

Depuis le dossier `backend` :

```powershell
docker compose up --build
```

Cette commande construit l’image Spring Boot puis démarre les services suivants :

| Service | Rôle | Port |
|---|---|---|
| `postgres` | Base de données PostgreSQL | `5432` |
| `app` | API Spring Boot Nexskill | `8080` |

Le service `app` attend que PostgreSQL soit prêt avant de démarrer.

Pour lancer les services en arrière-plan :

```powershell
docker compose up -d --build
```

Pour afficher les logs de l’API :

```powershell
docker compose logs -f app
```

Pour arrêter les containers :

```powershell
docker compose down
```

Pour arrêter les containers et supprimer aussi les volumes de données :

```powershell
docker compose down -v
```

> Cette dernière commande supprime les données PostgreSQL locales.

## Lancer sans Docker

Configurer PostgreSQL et les variables d’environnement, puis exécuter :

```powershell
mvn spring-boot:run
```

Pour construire le fichier WAR :

```powershell
mvn clean package -DskipTests
```

Le fichier généré se trouve dans `target/`.

## URLs utiles

- API : `http://localhost:8080`
- Swagger UI : `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON : `http://localhost:8080/v3/api-docs`

## Structure principale

```text
src/main/java/youcode/ma/Nexskill/
├── controllers/       # Endpoints REST
├── dto/               # Objets request et response
├── entities/          # Entités JPA
├── exceptions/        # Gestion globale des erreurs
├── mappers/           # Mapping entité/DTO
├── repositories/      # Accès aux données
├── security/          # JWT et configuration Spring Security
└── services/          # Logique métier
```

## Dockerfile

Le [Dockerfile](Dockerfile) utilise un build multi-stage :

1. Maven et Java 17 construisent le fichier WAR.
2. Une image Java Runtime plus légère exécute l’application.

L’application écoute sur le port `8080`.
