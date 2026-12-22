# Script vidéo — NovaBank, 10 minutes

Texte à dire face caméra ou pendant l’enregistrement de l’écran. Les temps sont indicatifs. Parler lentement : environ 130 mots par minute.

Avant d’enregistrer, préparer quatre sessions, dans des fenêtres séparées ou en se déconnectant entre chaque rôle :

- un client dont le KYC est déjà validé, avec un compte courant approvisionné
- un conseiller
- un analyste risque
- l’administrateur `admin`

Avoir aussi un client dont le KYC est encore en attente, pour montrer qu’aucun compte n’existe avant la validation.

---

## 0:00 — 0:40 · Ouverture

**À l’écran :** page de connexion NovaBank.

Bonjour. Je présente NovaBank, une banque en ligne. Le projet a deux parties : une API Spring Boot, qui porte les règles, et une interface Angular, qui permet à chaque rôle de travailler.

La devise est le dirham. Le serveur décide du solde, du droit et du résultat d’un virement. L’écran ne fait qu’afficher cette décision.

Aujourd’hui je montre le projet, son architecture, puis son fonctionnement, rôle par rôle.

---

## 0:40 — 2:00 · Le projet

**À l’écran :** rester sur la connexion, puis ouvrir l’inscription sans la valider.

NovaBank couvre le parcours d’une relation bancaire.

Un visiteur crée son accès. Il se connecte, complète son profil, et son dossier KYC passe en attente. Tant que ce dossier n’est pas validé, aucun compte n’est ouvert.

Après validation, un compte courant est ouvert automatiquement. Le client consulte ses mouvements, ouvre un compte épargne, et demande un virement vers un numéro de compte.

Autour de ce parcours, l’application ajoute ce qu’une banque doit contrôler : un plafond journalier, une revue des virements sensibles, un journal d’audit, des paramètres métier, et des relevés mensuels.

Cinq rôles se partagent le travail : le client, le conseiller, l’analyste risque, l’auditeur et l’administrateur.

---

## 2:00 — 3:30 · Architecture

**À l’écran :** un schéma simple, ou le README, section Architecture. Puis montrer rapidement les dossiers `src/main/java` et `novabank-web`.

L’architecture tient en trois blocs.

Le navigateur exécute l’interface Angular, sur le port 4200 en local. Cette interface appelle uniquement l’API, sous `/api/v1`.

L’API Spring Boot écoute sur le port 8080. Elle est rangée par domaine : authentification, client, compte, virement, audit, relevé et paramètre. Un module ne manipule pas directement les tables d’un autre. Le virement, par exemple, demande au grand livre des comptes de déplacer l’argent.

Le troisième bloc est la base. En local, c’est Oracle. Flyway crée les tables. Hibernate vérifie le schéma, il ne le modifie pas.

En production, l’API peut partir sur Render avec PostgreSQL, et l’interface sur Vercel. Le fonctionnement métier reste le même.

Côté navigateur, le jeton d’accès reste en mémoire. S’il expire, l’application demande un nouveau jeton, puis rejoue l’appel.

---

## 3:30 — 4:40 · Sécurité et privilèges

**À l’écran :** la présentation `Presentation_flux_et_privileges.pptx`, diapositive de la matrice des droits. Sinon, rester sur le README.

La sécurité repose sur le rôle porté par le jeton.

Le client gère son profil, ses comptes et ses virements. Il ne voit pas le compte d’un autre client.

Le conseiller valide ou refuse le KYC. Lui seul dépose, retire, bloque ou clôture un compte.

L’analyste risque est le seul à approuver ou refuser un virement retenu.

L’auditeur lit le journal et la liste des virements. Il ne valide rien.

L’administrateur crée les comptes du personnel, déverrouille un accès, règle les plafonds et lance les relevés. Il peut consulter les clients, mais il n’approuve pas le KYC à la place du conseiller.

Après cinq échecs de connexion, le compte est verrouillé quinze minutes. Le message d’échec reste le même, que le nom soit inconnu ou le mot de passe faux.

---

## 4:40 — 6:20 · Démonstration client et conseiller

**À l’écran :** connexion avec le client dont le KYC est en attente. Montrer le tableau de bord, puis les comptes. Se déconnecter.

Je me connecte d’abord comme client, avec un dossier encore en attente.

Le tableau de bord s’ouvre, mais aucun compte n’apparaît. L’écran des comptes dit la même chose : le premier compte sera ouvert après validation. Le client ne peut pas contourner cette règle.

**À l’écran :** connexion conseiller. Ouvrir la liste des clients, puis la fiche du dossier en attente. Approuver le KYC.

Je passe au conseiller. Il voit les dossiers, filtre ceux qui sont en attente, et ouvre la fiche. Il approuve le KYC.

**À l’écran :** revenir au client, actualiser ou se reconnecter. Montrer le compte courant. Ouvrir la fiche du compte. Si le solde est à zéro, le conseiller dépose un montant, puis le client actualise.

De retour chez le client, le compte courant est là. Le solde vient du serveur. Sur la fiche, on voit le numéro complet et les mouvements. Un dépôt fait par le conseiller apparaît ensuite dans cet historique.

---

## 6:20 — 8:00 · Le virement

**À l’écran :** client, Nouveau virement. Montrer le formulaire. Faire un petit virement, par exemple 100 MAD, vers le compte d’un autre client. Montrer la confirmation, puis l’historique.

Le client ouvre un nouveau virement. Il choisit son compte source. Le destinataire n’est pas un nom : c’est un numéro, NB suivi de 12 chiffres.

Continuer n’envoie pas encore l’argent. Une confirmation rappelle le montant et les deux comptes. Virer envoie la demande.

Chaque demande porte une clé d’idempotence. Si le réseau coupe et que le client renvoie la même opération, le serveur reconnaît la clé et ne débite pas une seconde fois.

Le serveur vérifie que le compte source appartient bien au client, que les deux comptes ont la même devise, et que le plafond journalier n’est pas dépassé. Ce plafond vaut 50 000 dirhams par défaut.

**À l’écran :** si possible, montrer un virement au-dessus de 10 000 MAD, puis la file de l’analyste. Sinon, expliquer sur l’écran de revue.

Au-dessus de 10 000 dirhams, ou si le même compte envoie plusieurs virements en peu de temps, le dossier passe en revue. Le solde ne bouge pas encore.

**À l’écran :** connexion analyste risque. Ouvrir la revue, approuver ou montrer un virement déjà exécuté.

L’analyste risque ouvre la revue. Il approuve, et l’argent part, ou il refuse avec un motif. L’administrateur et l’auditeur peuvent consulter cette liste. Ils ne peuvent pas trancher.

---

## 8:00 — 9:20 · Audit, administration, relevés

**À l’écran :** connexion auditeur ou admin. Ouvrir le journal d’audit, lancer une recherche.

L’auditeur ouvre le journal. Chaque action sensible laisse une ligne : qui, quelle action, quel résultat, à quelle heure. L’écran sert à chercher. Il ne permet pas de modifier le journal. La base refuse aussi la modification et la suppression.

**À l’écran :** connexion admin. Montrer Utilisateurs, puis Paramètres, puis Relevés.

L’administrateur voit les utilisateurs et leurs rôles. Il peut déverrouiller un compte. Dans Paramètres, il retrouve le plafond journalier et le seuil de revue. Ces valeurs sont lues par le serveur, pas seulement affichées.

Enfin, il peut lancer la génération des relevés pour un mois. Le traitement continue en arrière-plan. Un relevé est aussi produit automatiquement le premier jour du mois, pour le mois précédent. Le client consulte le relevé depuis la fiche de son compte.

---

## 9:20 — 10:00 · Conclusion

**À l’écran :** revenir à la page de connexion, ou à la diapositive de conclusion.

Pour résumer, NovaBank sépare l’interface et le serveur, range l’API par domaine, et donne à chaque rôle un parcours précis.

Le client agit sur ses comptes. Le conseiller ouvre la relation et opère les comptes. L’analyste retient ou libère un virement sensible. L’auditeur contrôle. L’administrateur paramètre.

Les règles restent sur le serveur : KYC avant le premier compte, plafond, revue, idempotence et journal. C’est ce qui rend le fonctionnement vérifiable.

Merci.

---

## Plan de tournage

| Temps | Écran |
|---|---|
| 0:00 | Connexion |
| 0:40 | Inscription, sans créer de compte |
| 2:00 | README ou schéma d’architecture |
| 3:30 | Matrice des privilèges |
| 4:40 | Client KYC en attente, puis conseiller, puis client validé |
| 6:20 | Formulaire de virement, confirmation, historique |
| 7:20 | Revue des virements |
| 8:00 | Journal d’audit |
| 8:30 | Utilisateurs, paramètres, relevés |
| 9:20 | Conclusion |
