# Déploiement NovaBank

L’API Spring Boot va sur **Render**. L’interface Angular va sur **Vercel**.

Render ne fournit pas Oracle. En production, l’API utilise PostgreSQL. En local, Oracle reste la base par défaut.

Le code doit être sur GitHub avant de créer les services.

## 1. Pousser le code

Depuis la racine du projet, après un commit :

```bash
git push origin main
```

## 2. API sur Render

1. Ouvrir [https://dashboard.render.com](https://dashboard.render.com) et connecter le dépôt GitHub `MohammedMajout/novabanke`.
2. Créer un **Blueprint** à partir de `render.yaml`, ou créer à la main :
   - une base **PostgreSQL** nommée `novabank-db` ;
   - un **Web Service** Java.
3. Réglages du service si création manuelle :
   - Runtime : Java
   - Build : `chmod +x mvnw && ./mvnw -DskipTests package`
   - Start : `sh scripts/render-start.sh`
   - Health check : `/actuator/health`
4. Variables :
   - `SPRING_PROFILES_ACTIVE` = `postgres`
   - `DATABASE_URL` = URL interne de la base Render
   - `JWT_SECRET` = une chaîne d’au moins 32 caractères
   - `ADMIN_PASSWORD` = mot de passe admin de production
   - `FRONTEND_ORIGIN` = URL Vercel, par exemple `https://novabank.vercel.app`

Au premier démarrage, Flyway crée le schéma PostgreSQL et l’admin `admin` est créé avec `ADMIN_PASSWORD`.

Noter l’URL publique, par exemple `https://novabank-api.onrender.com`.

Vérifier : `https://novabank-api.onrender.com/actuator/health` doit répondre `UP`.

Le plan gratuit de Render endort le service après une période d’inactivité. Le premier appel peut prendre une minute.

## 3. Front sur Vercel

1. Ouvrir [https://vercel.com](https://vercel.com) et importer le même dépôt.
2. Root Directory : `novabank-web`
3. Framework : Other
4. Build Command : `node scripts/write-api-url.mjs && npm run build`
5. Output Directory : `dist/novabank-web/browser`
6. Variable d’environnement :
   - `API_URL` = URL Render de l’API, sans slash final, par exemple `https://novabank-api.onrender.com`

`vercel.json` contient déjà ces réglages et renvoie les routes Angular vers `index.html`.

## 4. Relier les deux

Après la création Vercel, remettre l’URL exacte du front dans `FRONTEND_ORIGIN` sur Render, puis redéployer l’API.

Sans cette origine, le navigateur bloque les appels de Vercel vers Render.

## 5. Connexion

- Admin : `admin` et le mot de passe `ADMIN_PASSWORD`
- Un client se crée depuis la page d’inscription du front Vercel

## Local

Le développement local ne change pas : Oracle sur `localhost:1521`, API sur `8080`, front sur `4200`.
