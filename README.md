# projet_spring

## Organisation

| Partie | Dossier | Technologie | Adresse |
| --- | --- | --- | --- |
| Back | `backend_spring/` | Spring Boot : API REST et pages Thymeleaf (SSR) | `http://localhost:8080/` |
| Front | `frontend_spring/` | Angular 21 (CSR) | `http://localhost:4200/` |

Les deux projets se compilent, se testent et se déploient séparément. Le front
ne communique avec le back que par l'API REST.

Le fichier `docker-compose.yml`, à la racine, réunit les deux avec MySQL et
phpMyAdmin. Tout lancer avec Docker, une fois le fichier `.env` configuré :

```
docker compose up --build
```

En développement, démarrer Spring Boot depuis l'IDE (ou avec
`./mvnw spring-boot:run` dans `backend_spring`), puis le front :

```
cd frontend_spring
npm ci
npm start
```

## API REST

Les contrôleurs passent par les services métier et exposent des DTO dédiés,
sans sérialiser directement les entités JPA.

### Parcours et endpoints

| Ressource | Méthodes et routes principales |
| --- | --- |
| Étudiants | `GET /api/etudiants`, `GET /api/etudiants/{id}`, `POST /api/etudiants`, `PUT /api/etudiants/{id}`, `DELETE /api/etudiants/{id}`. La recherche paginée accepte `?nom=...&page=0&taille=20`. |
| Enseignants | `GET /api/enseignants`, CRUD sur `/api/enseignants/{id}`, et `GET /api/enseignants/{id}/etudiants`. |
| Entreprises | `GET /api/entreprises`, CRUD sur `/api/entreprises/{id}`. Recherche paginée par `?raisonSociale=...&page=0&taille=20`. |
| Stages | `GET /api/stages/{id}`, `GET /api/stages/propositions`, `GET /api/stages/recherche`, vues par étudiant (`/etudiant/{id}/actif`, `/historique`) et enseignant (`/enseignant/{id}`). `POST /api/stages?entrepriseId=...` crée une proposition. |
| Cycle de vie du stage | `PUT /api/stages/{id}/encadrant`, `PUT /api/stages/{id}/annulation`, `PUT /api/stages/{id}/validation`; l'étudiant peut modifier (`PUT /{id}`) ou retirer (`DELETE /{id}/proposition`) sa proposition. |
| Étapes | `GET /api/stages/{stageId}/etapes`; soumission étudiant `PUT /api/etapes/{id}/soumission`; décision enseignant `PUT /api/etapes/{id}/validation` ou `/revision`. |
| Avancement et livrables | Déclarations sur `/api/stages/{stageId}/declarations`; livrables sur `/api/stages/{stageId}/livrables`; suppression via `DELETE /api/livrables/{id}`. |
| Réunions | Liste sur `/api/stages/{stageId}/reunions`; planification et opérations sur `/api/stages/{stageId}/reunions` et `/api/reunions/{id}` (modification, compte rendu et annulation). Les prochaines réunions d'un enseignant sont sur `/api/enseignants/{id}/reunions-a-venir`. |
| Observations | `GET` et `POST /api/stages/{stageId}/observations`. |
| Statistiques | `GET /api/statistiques`. |

Les paramètres de dates sont transmis au format ISO (`yyyy-MM-dd` pour les
dates du stage et `yyyy-MM-dd'T'HH:mm` pour une réunion). Les corps invalides
retournent `400` avec les champs concernés; une ressource absente retourne
`404`, un accès métier refusé `403`, et une règle métier non satisfaite `409`.
Les créations retournent `201` avec le DTO et un en-tête `Location`.

Une requête sans session reçoit `401`; un rôle insuffisant ou le dossier d'une
autre personne, `403`.

## Authentification et rôles

La connexion se fait par email et mot de passe, sur `http://localhost:4200/`
(Angular) ou `http://localhost:8080/login` (Thymeleaf). Les mots de passe sont
enregistrés sous forme d'empreintes BCrypt et ne sont jamais renvoyés par l'API.

| Rôle | Interface | Droits |
| --- | --- | --- |
| Administrateur | Tableau de bord, étudiants, enseignants, entreprises, stages, statistiques | Crée les comptes et leurs mots de passe, affecte les encadrants, annule un stage, consulte tous les dossiers |
| Enseignant | Mes stagiaires | Suit et valide les stages qu'il encadre, planifie les réunions, ajoute des observations |
| Étudiant | Mon stage | Propose un stage, soumet les étapes, déclare son avancement, dépose ses livrables |

Le compte administrateur est préparé à chaque démarrage du back avec
`ADMIN_EMAIL` et `ADMIN_MOT_DE_PASSE`, à définir dans `.env`. L'administrateur
donne ensuite un mot de passe à chaque étudiant et enseignant, à la création de
la fiche ou en la modifiant. Changer un mot de passe ferme les sessions ouvertes
de la personne.

| Méthode et route | Rôle |
| --- | --- |
| `GET /api/auth/moi` | Compte connecté, ou `204` pour un visiteur |
| `POST /api/auth/connexion` | Champs de formulaire `email` et `motDePasse` |
| `POST /api/auth/deconnexion` | Ferme la session |

L'identité vient toujours de la session. Toute écriture doit renvoyer dans
l'en-tête `X-XSRF-TOKEN` la valeur du cookie `XSRF-TOKEN` : Angular le fait seul.
