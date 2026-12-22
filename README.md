# NovaBank

Banque en ligne pour le Maroc. Un client ouvre sa relation, suit ses comptes et demande un virement. Le personnel valide le dossier, opère les comptes, revoit les virements sensibles et consulte l’audit.

Le serveur décide. L’interface affiche le solde, le statut et le droit renvoyés par l’API.

## Ce que fait l’application

- Inscription, connexion, jetons JWT et verrouillage après plusieurs échecs
- Profil client et dossier KYC, avec ouverture automatique du compte courant après validation
- Comptes courant et épargne, mouvements, dépôts et retraits
- Virements par numéro de compte, plafond journalier, revue de risque et protection contre le double envoi
- Journal d’audit en ajout seul
- Paramètres métier modifiables
- Relevés mensuels générés par lot

Cinq rôles se partagent l’application : client, conseiller, analyste risque, auditeur et administrateur. Chacun ne voit que ses écrans, et le serveur refuse toute action hors de son privilège.

## Architecture

```text
Navigateur Angular  →  API Spring Boot /api/v1  →  Base de données
     port 4200              port 8080              Oracle en local
                                                   PostgreSQL sur Render
```

L’API est organisée par domaine : `auth`, `customer`, `account`, `transfer`, `audit`, `statement` et `parametre`. Les modules se parlent par des interfaces communes, sans se passer leurs entités.

L’interface est une application Angular 21. Le jeton d’accès reste en mémoire. Le jeton de rafraîchissement reste dans l’onglet, le temps de la session.

## Démarrer en local

Prérequis : Java 21, Node.js, Oracle 21c XE.

1. Créer l’utilisateur Oracle `novabank` sur le service `XEPDB1`, ou adapter `DB_URL`, `DB_USER` et `DB_PASSWORD`.
2. Lancer l’API depuis la racine :

```bash
./mvnw spring-boot:run
```

Sous Windows :

```bash
mvnw.cmd spring-boot:run
```

3. Lancer l’interface :

```bash
cd novabank-web
npm install
npm start
```

Ouvrir [http://localhost:4200](http://localhost:4200).

Au premier démarrage, l’API crée l’administrateur `admin`. En développement, le mot de passe vient de `ADMIN_PASSWORD` dans `application.properties`. Un client se crée depuis la page d’inscription. Tant que le conseiller n’a pas validé le KYC, aucun compte n’est ouvert.

## Parcours d’un virement

1. Le client choisit son compte source et saisit le numéro destinataire, de la forme `NB` suivie de 12 chiffres.
2. **Continuer** ouvre une confirmation. **Virer** envoie la demande avec une clé d’idempotence.
3. Le serveur vérifie le propriétaire, la devise, le plafond journalier et le risque.
4. Un montant élevé, ou plusieurs virements rapprochés, place le dossier en revue. L’argent ne part qu’après l’accord de l’analyste risque.

## Documentation

- [Déploiement Render et Vercel](DEPLOIEMENT.md)
- [Script de présentation, 10 minutes](SCRIPT_VIDEO_10MIN.md)
- Présentation des parcours et des privilèges : `livrables/Presentation_flux_et_privileges.pptx`

## Stack

| Couche | Choix |
|---|---|
| API | Java 21, Spring Boot 4.1, Spring Security, JWT |
| Données | JPA, Flyway, Oracle en local, PostgreSQL en production |
| Interface | Angular 21, Angular Material, locale `fr-MA` |
| Lots | Spring Batch pour les relevés mensuels |
