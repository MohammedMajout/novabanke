# NovaBank Web

Application Angular (composants autonomes, signaux) pour l’API NovaBank `/api/v1`.

## Démarrage

1. Lancer l’API Spring Boot sur le port 8080.
2. Dans ce dossier :

```bash
npm start
```

Le proxy de développement envoie `/api` vers `http://localhost:8080`. Ouvrir `http://localhost:4200`.

Compte administrateur local défini par le backend : `admin` / `Admin12345`.

L’inscription client passe par `POST /api/v1/auth/register`. Après connexion, un client sans profil est envoyé vers son formulaire. Une fois le profil créé, l’application renouvelle le jeton pour obtenir l’identifiant client.

## Ce que couvre cette version

- Connexion, inscription, jeton d’accès en mémoire, refresh token en `sessionStorage`, renouvellement sur 401
- Espace client : profil et KYC, comptes, mouvements, virements avec clé d’idempotence, relevés
- Back-office : clients et KYC, opérations de compte, revue des virements, journal d’audit, utilisateurs, paramètres, lancement des relevés

Le périmètre actuel couvre la relation client, les comptes, les virements, l’audit et les relevés.

## Vérification

```bash
npm test
npm run build
```
