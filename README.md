# projet_spring

## API REST et interface CSR

L'interface CSR est disponible sur `http://localhost:8080/`. Elle utilise le
JavaScript natif (`fetch`) et communique avec les endpoints JSON ci-dessous.
Les contrôleurs passent par les services métier et exposent des DTO dédiés,
sans sérialiser directement les entités JPA.

### Parcours et endpoints

| Ressource | Méthodes et routes principales |
| --- | --- |
| Étudiants | `GET /api/etudiants`, `GET /api/etudiants/{id}`, `POST /api/etudiants`, `PUT /api/etudiants/{id}`, `DELETE /api/etudiants/{id}`. La recherche paginée accepte `?nom=...&page=0&taille=20`. |
| Enseignants | `GET /api/enseignants`, CRUD sur `/api/enseignants/{id}`, et `GET /api/enseignants/{id}/etudiants`. |
| Entreprises | `GET /api/entreprises`, CRUD sur `/api/entreprises/{id}`. Recherche paginée par `?raisonSociale=...&page=0&taille=20`. |
| Stages | `GET /api/stages/{id}`, `GET /api/stages/propositions`, `GET /api/stages/recherche`, vues par étudiant (`/etudiant/{id}/actif`, `/historique`) et enseignant (`/enseignant/{id}`). `POST /api/stages?etudiantId=...&entrepriseId=...` crée une proposition. |
| Cycle de vie du stage | `PUT /api/stages/{id}/encadrant`, `PUT /api/stages/{id}/annulation`, `PUT /api/stages/{id}/validation?enseignantId=...`; l'étudiant peut modifier (`PUT /{id}`) ou retirer (`DELETE /{id}/proposition`) sa proposition. |
| Étapes | `GET /api/stages/{stageId}/etapes`; soumission étudiant `PUT /api/etapes/{id}/soumission?etudiantId=...`; décision enseignant `PUT /api/etapes/{id}/validation?enseignantId=...` ou `/revision`. |
| Avancement et livrables | Déclarations sur `/api/stages/{stageId}/declarations`; livrables sur `/api/stages/{stageId}/livrables`; suppression via `DELETE /api/livrables/{id}?etudiantId=...`. |
| Réunions | Liste sur `/api/stages/{stageId}/reunions`; planification et opérations sur `/api/stages/{stageId}/reunions` et `/api/reunions/{id}` (modification, compte rendu et annulation). Les prochaines réunions d'un enseignant sont sur `/api/enseignants/{id}/reunions-a-venir`. |
| Observations | `GET` et `POST /api/stages/{stageId}/observations`. |
| Statistiques | `GET /api/statistiques`. |

Les paramètres de dates sont transmis au format ISO (`yyyy-MM-dd` pour les
dates du stage et `yyyy-MM-dd'T'HH:mm` pour une réunion). Les corps invalides
retournent `400` avec les champs concernés; une ressource absente retourne
`404`, un accès métier refusé `403`, et une règle métier non satisfaite `409`.
Les créations retournent `201` avec le DTO et un en-tête `Location`.

Pour démarrer l'interface avec la base de données configurée, lancer
l'application Spring Boot (ou `docker compose up --build` avec le fichier
`.env` configuré), puis ouvrir `http://localhost:8080/`.

**Limite de démonstration :** les écrans demandent un identifiant étudiant ou
enseignant et le transmettent à l'API pour appliquer les vérifications
métier existantes. Cela n'est pas une authentification; une mise en production
doit ajouter une gestion de session ou un mécanisme d'identité avant d'exposer
les routes.
