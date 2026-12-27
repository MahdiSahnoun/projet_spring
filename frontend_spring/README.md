# Front : interface CSR (Angular 21)

Application indépendante du back. Elle appelle l'API REST par des adresses en
`/api`, transmises à Spring Boot par un proxy : `proxy.conf.json` en
développement, `nginx.conf.template` dans Docker.

Prérequis : Node.js 22 et le back démarré sur le port 8080.

```
npm ci
npm start
```

L'interface s'ouvre sur `http://localhost:4200/`. Les tests se lancent avec
`npm test`, la compilation avec `npm run build` (résultat dans `dist`).

- `src/app/core` : types de l'API, accès HTTP, messages, choix de l'acteur
- `src/app/partage` : composants communs (statut, champ, fenêtre, parcours)
- `src/app/pages` : écrans des espaces administration, étudiant et encadrant
