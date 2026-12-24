<p align="center">
  <img src="logos/nexskill-anime-v4.svg" alt="Nexskill logo" width="220">
</p>


> Analyse. Évalue. Accompagne.

Nexskill est une plateforme intelligente destinée à l’évaluation et au suivi des compétences techniques des apprenants.

## Présentation

Nexskill aide les formateurs à centraliser les projets, les cahiers des charges, les livrables et les évaluations. La plateforme peut également analyser les repositories GitHub et générer des questions techniques contextualisées.

L’intelligence artificielle fournit une aide à l’évaluation, mais la validation finale reste sous la responsabilité du formateur.

## Fonctionnalités principales

### Formateur

- Créer et publier des projets.
- Ajouter les cahiers des charges et les exigences.
- Définir les compétences à évaluer.
- Consulter les livrables et les rapports d’analyse.
- Valider les évaluations et ajouter des commentaires.
- Suivre les apprenants depuis un tableau de bord.

### Apprenant

- Consulter les projets de sa promotion.
- Soumettre un livrable avec un lien GitHub.
- Participer à une session d’évaluation personnalisée.
- Répondre aux questions générées à partir du code.
- Consulter ses résultats et les commentaires.

### Intelligence artificielle

- Analyser la structure et le contenu du code source.
- Comparer les fonctionnalités avec le cahier des charges.
- Identifier les fonctionnalités présentes, partielles ou manquantes.
- Générer des questions techniques contextualisées.
- Proposer des exercices et un feedback pédagogique.

## Workflow

```mermaid
flowchart TD
    A[Publication du projet] --> B[Soumission du lien GitHub]
    B --> C[Analyse du code source]
    C --> D[Comparaison avec le cahier des charges]
    D --> E[Questions personnalisées]
    E --> F[Mise en situation technique]
    F --> G[Rapport et évaluation IA]
    G --> H[Validation par le formateur]
```

## Architecture du projet

```text
Nexskill/
├── backend/              # API Spring Boot et base de données
│   ├── src/
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── README.md
├── conception/           # Documents de conception et diagrammes
├── logos/                # Logos du projet
└── README.md             # Documentation générale
```

## Technologies

| Technologie | Utilisation |
|---|---|
| Java 17 | Langage backend |
| Spring Boot | API REST |
| Spring Data JPA / Hibernate | Persistance des données |
| PostgreSQL | Base de données |
| Spring Security / JWT | Authentification et autorisation |
| Spring AI | Intégration avec un modèle IA |
| MapStruct | Mapping entre entités et DTOs |
| Lombok | Réduction du code répétitif |
| Springdoc OpenAPI | Documentation Swagger |
| Maven | Build et gestion des dépendances |
| Docker Compose | Exécution de l’application et de PostgreSQL |
| Git / GitHub | Gestion du code source |

## Démarrage rapide

Le backend contient sa propre documentation d’installation :

➡️ [Lire la documentation backend](backend/README.md)

Pour lancer rapidement l’application avec Docker :

```powershell
cd backend
docker compose up --build
```

Après le démarrage :

- API : `http://localhost:8080`
- Swagger UI : `http://localhost:8080/swagger-ui/index.html`
- PostgreSQL : `localhost:5432`

## Sécurité

- Les secrets et les mots de passe doivent être définis dans `.env`.
- Le fichier `.env` ne doit jamais être ajouté à GitHub.
- Les accès sont protégés par Spring Security et JWT.
- Le code source analysé doit être considéré comme une donnée non fiable.
- La clé API IA ne doit pas être écrite directement dans le code source.

## État du projet

Le projet est en cours de développement. Les fonctionnalités, les endpoints et l’architecture peuvent encore évoluer.

## Auteur

Projet Fil Rouge — Formation Développement Full Stack.
