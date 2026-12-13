# ApiJeuRole

API REST d'un jeu de rôle au tour libre, en **Java 21** avec **Jersey** (Jakarta REST) et **Grizzly**. Les joueurs créent un compte, construisent des héros, se rassemblent dans un lobby, lancent une partie « chacun pour soi » et s'attaquent jusqu'à ce qu'il ne reste qu'un héros debout.

Projet de session — cours 420-310-MV, Cégep Marie-Victorin (équipe de 5).

> Le code se trouve dans le dossier **`untitled/`**, qui contient le `pom.xml`.

## Sommaire

1. [Prérequis](#prérequis)
2. [Lancer le serveur](#lancer-le-serveur)
3. [Lancer les tests](#lancer-les-tests)
4. [Utiliser l'API](#utiliser-lapi)
5. [Routes](#routes)
6. [Règles du jeu](#règles-du-jeu)
7. [Format des erreurs](#format-des-erreurs)
8. [Architecture](#architecture)
9. [Problèmes fréquents](#problèmes-fréquents)
10. [Contribuer](#contribuer)

## Prérequis

- **Java 21** ou plus récent
- **Maven** : celui d'IntelliJ suffit, il n'est pas nécessaire de l'installer séparément

## Lancer le serveur

### Avec IntelliJ (recommandé)

1. **File → Open**, puis choisir le dossier **`untitled`**. Ne pas ouvrir le dossier `ApiJeuRole` au complet : IntelliJ ne trouverait pas les dépendances.
2. Attendre la fin du chargement du projet Maven (barre de progression en bas).
3. **Une seule fois** : `Ctrl + Alt + S`, puis **Build, Execution, Deployment → Build Tools → Maven → Runner**, cocher **Delegate IDE build/run actions to Maven**, puis **OK**.
4. Ouvrir `src/main/java/apijeurole/Main.java` et cliquer sur le ▶ vert.

Le serveur démarre sur **http://localhost:8080**.

### En ligne de commande

```bash
cd untitled
mvn compile exec:java
```

Arrêt : `Ctrl + C`. Pour changer de port, définir la variable d'environnement `PORT` (ex. `PORT=9090`).

> Toutes les données sont gardées **en mémoire** : elles disparaissent à l'arrêt du serveur.

## Lancer les tests

```bash
cd untitled
mvn test
```

Résultat attendu : `Tests run: …, Failures: 0, Errors: 0` puis `BUILD SUCCESS`.
Dans IntelliJ : panneau **Maven → api-jeu-role → Lifecycle → test**, ou le ▶ vert à côté d'une classe de test.

Les tests utilisent JUnit 5, Truth et Mockito, et un **dé truqué** (`LanceurDes`) pour rendre les combats déterministes. Des tests ArchUnit vérifient le respect des couches de l'architecture.

## Utiliser l'API

Le fichier **`untitled/requests.http`** contient une requête d'exemple pour chaque story ; dans IntelliJ, le ▶ à côté d'une requête l'envoie.

Scénario de base :

1. `POST /players` : créer un compte.
2. `POST /sessions` : se connecter ; copier le `token` et le `playerId` reçus dans les variables `@token` et `@playerId`.
3. `POST /heroes` : créer un héros.
4. `POST /lobbies`, puis `PUT /lobbies/{id}/players/{playerId}/hero` : créer un lobby et y choisir son héros.
5. Quand au moins 2 joueurs ont chacun choisi un héros : `POST /lobbies/{id}/game` (l'hôte lance la partie).
6. `POST /heroes/{heroId}/attacks` : attaquer un héros adverse jusqu'à la fin de la partie (ou `retreats`, `guards`, `precise-shots` pour fuir, se mettre en garde ou tirer avec précision).

Toutes les routes, sauf `POST /players` et `POST /sessions`, exigent l'en-tête :

```
Authorization: Bearer <token>
```

Sans jeton valide, la réponse est `401 NOT_AUTHENTICATED`. Le corps et les réponses sont en JSON.

## Routes

### Joueurs et sessions

| Méthode | Route | Description | Succès |
|---|---|---|---|
| POST | `/players` | Créer un compte (`pseudonym`, `email`, `password`) | 201 |
| POST | `/sessions` | Se connecter (`email`, `password`) → `token`, `playerId` | 201 |
| GET | `/players/{playerId}` | Consulter son profil | 200 |

### Équipement

| Méthode | Route | Description | Succès |
|---|---|---|---|
| GET | `/equipment` | Catalogue des 9 équipements | 200 |
| GET | `/equipment/{equipmentId}` | Détail d'un équipement | 200 |

### Héros

| Méthode | Route | Description | Succès |
|---|---|---|---|
| POST | `/heroes` | Créer un héros | 201 |
| GET | `/heroes` | Lister ses héros | 200 |
| GET | `/heroes/{heroId}` | Fiche complète d'un héros | 200 |
| POST | `/heroes/{heroId}/inventory` | Ajouter un équipement à l'inventaire | 201 |
| PUT | `/heroes/{heroId}/weapon` | Équiper une arme | 200 |
| PUT | `/heroes/{heroId}/armor` | Équiper une armure | 200 |
| DELETE | `/heroes/{heroId}/weapon` | Retirer l'arme | 200 |
| DELETE | `/heroes/{heroId}/armor` | Retirer l'armure | 200 |
| POST | `/heroes/{heroId}/item-uses` | Boire une potion de soin | 200 |
| POST | `/heroes/{heroId}/attacks` | Attaquer un autre héros de sa partie | 200 |
| POST | `/heroes/{heroId}/retreats` | Fuir le combat | 200 |
| POST | `/heroes/{heroId}/guards` | Se mettre en garde | 200 |
| POST | `/heroes/{heroId}/precise-shots` | Tir précis du Rôdeur | 200 |

### Lobbies et parties

| Méthode | Route | Description | Succès |
|---|---|---|---|
| POST | `/lobbies` | Créer un lobby (le créateur en est l'hôte) | 201 |
| GET | `/lobbies` | Lister les lobbies | 200 |
| GET | `/lobbies/{lobbyId}` | Détail d'un lobby | 200 |
| POST | `/lobbies/{lobbyId}/players` | Rejoindre un lobby | 201 |
| DELETE | `/lobbies/{lobbyId}/players/{playerId}` | Quitter un lobby | 204 |
| PUT | `/lobbies/{lobbyId}/players/{playerId}/hero` | Sélectionner son héros (`heroId`) | 200 |
| POST | `/lobbies/{lobbyId}/game` | Lancer la partie (hôte seulement) | 201 |
| GET | `/games/{gameId}` | Consulter l'état d'une partie | 200 |

Exemple de création de héros :

```http
POST /heroes
Authorization: Bearer <token>
Content-Type: application/json

{ "name": "Thorin", "species": "DWARF", "heroClass": "WARRIOR",
  "abilities": { "strength": 15, "dexterity": 12, "constitution": 14,
                 "intelligence": 8, "wisdom": 10, "charisma": 10 } }
```

## Règles du jeu

### Compte

- Pseudonyme : 3 à 20 caractères (lettres, chiffres, `_`), unique.
- Courriel valide, unique. Mot de passe : 8 caractères minimum (haché avec Argon2).

### Héros

- **Espèces** : `HUMAN`, `ELF`, `DWARF`, `ORC`. **Classes** : `WARRIOR` (12 PV de base) et `RANGER` (10 PV de base).
- **Nom** : 2 à 30 caractères, lettres (accents permis) séparées au besoin par un seul espace ; unique dans tout le jeu, sans tenir compte des majuscules.
- **Caractéristiques** : `strength`, `dexterity`, `constitution`, `intelligence`, `wisdom`, `charisma`, chacune de 3 à 18 au choix. Les bonus d'espèce s'ajoutent ensuite (plafond 20, plancher 2).
- **Modificateur** = (score − 10) / 2, arrondi vers le bas.
- **PV max** = PV de base de la classe + modificateur de Constitution (minimum 1). Niveau 1, expérience 0.
- **Équipement de départ**, rangé dans l'inventaire et équipé : Guerrier = épée longue + armure de mailles ; Rôdeur = arc + armure de cuir.

### Équipement

Le catalogue est fixe : `longsword`, `axe`, `mace`, `dagger`, `bow`, `staff`, `leather-armor`, `chain-mail`, `healing-potion`.

- **Inventaire** : 10 objets au maximum (l'équipement porté compte). On peut avoir plusieurs exemplaires d'un même objet.
- **Équipements permis** : Guerrier = épée longue, hache, masse, dague, bâton, cuir, mailles ; Rôdeur = arc, dague, épée longue, cuir.
- **Classe d'armure (CA)** = 10 + modificateur de Dextérité sans armure ; cuir = 11 + Dextérité ; mailles = 16.
- Sans arme, le héros se bat avec ses poings (1d4 + Force).
- **Potion de soin** : 2d4 + 2 PV, plafonné aux PV max ; elle est consommée même si une partie du soin est perdue.

### Lobby et partie

- Un lobby accepte **2 à 4 joueurs**. Un joueur ne peut être que dans un seul lobby à la fois.
- Pour lancer la partie : être l'hôte, avoir au moins 2 joueurs, et que chaque joueur ait choisi un héros.
- La partie est de type **chacun pour soi** (`FREE_FOR_ALL`) : état `IN_PROGRESS` puis `FINISHED`, avec un gagnant (`winnerHeroId`). Seuls les joueurs ayant un héros dans la partie peuvent la consulter.

### Combat

- Il n'y a pas de tours : un héros peut attaquer à tout moment tant que la partie est en cours et qu'il a des PV.
- **Jet d'attaque** : 1d20 + modificateur de la caractéristique de l'arme + 2 ; touche si le total est ≥ à la CA de la cible. Un 1 rate toujours (`CRITICAL_MISS`), un 20 touche toujours (`CRITICAL_HIT`, nombre de dés doublé).
- **Dégâts** : dé de l'arme + modificateur, jamais négatifs. Les PV de la cible ne descendent pas sous 0 (le héros est alors éliminé).
- **Expérience** : un héros éliminé rapporte 300 XP à l'attaquant, qui reçoit aussi une potion de soin s'il reste de la place dans son inventaire.
- **Niveaux** 1 à 5 aux seuils 300, 900, 2700 et 6500 XP. À chaque niveau : PV max et PV actuels augmentent de (PV de base / 2 + modificateur de Constitution), minimum 1.
- **Fin de partie** dès qu'un seul héros reste debout : la partie passe à `FINISHED` et tous les héros regagnent leurs PV.

#### Fuir le combat (`POST /heroes/{heroId}/retreats`)

- Un héros qui fuit garde ses PV et son XP, mais ne peut plus attaquer (`HERO_OUT_OF_COMBAT`) ni être attaqué (`TARGET_OUT_OF_COMBAT`).
- S'il ne reste qu'un héros actif, la partie passe à `FINISHED` et ce héros gagne. La réponse contient `heroId`, `gameId`, `gameState` et `winnerHeroId`.

#### Se mettre en garde (`POST /heroes/{heroId}/guards`)

- La garde donne **+2 de classe d'armure** contre la prochaine attaque reçue, touchée ou ratée ; elle est ensuite consommée. Un 20 touche toujours.
- Un héros qui attaque ou qui fuit perd sa garde. Se mettre en garde quand on l'est déjà renvoie `ALREADY_GUARDING`.

#### Tir précis du Rôdeur (`POST /heroes/{heroId}/precise-shots`)

- Corps : `{ "targetHeroId": "…" }`. Réservé au Rôdeur (`CLASS_NOT_ALLOWED`) ; utilisable **une fois par partie** (`ABILITY_ALREADY_USED`).
- **+5** au jet d'attaque. Un 1 rate toujours, un 20 touche toujours. Dégâts, XP, potion et fin de partie sont les mêmes que pour une attaque normale ; la réponse a le même format.
- La garde et la capacité sont réinitialisées à la fin de la partie.

## Format des erreurs

Toute erreur métier renvoie un JSON `{ "error": "CODE", "description": "message" }` :

```json
{ "error": "HERO_NAME_TAKEN", "description": "…" }
```

| Statut | Signification | Exemples de codes |
|---|---|---|
| 400 | Requête invalide | `INVALID_REQUEST` |
| 401 | Non authentifié | `NOT_AUTHENTICATED`, `INVALID_CREDENTIALS` |
| 403 | Interdit | `FORBIDDEN`, `NOT_HOST` |
| 404 | Introuvable | `HERO_NOT_FOUND`, `LOBBY_NOT_FOUND`, `GAME_NOT_FOUND`, `EQUIPMENT_NOT_FOUND`, `TARGET_NOT_FOUND`, `PLAYER_NOT_FOUND` |
| 409 | Conflit avec l'état actuel | `HERO_NAME_TAKEN`, `INVENTORY_FULL`, `ITEM_NOT_IN_INVENTORY`, `LOBBY_FULL`, `NOT_ENOUGH_PLAYERS`, `PLAYERS_NOT_READY`, `GAME_ALREADY_STARTED`, `ALREADY_GUARDING`, `ABILITY_ALREADY_USED`, `HERO_OUT_OF_COMBAT`, `TARGET_OUT_OF_COMBAT`, `HERO_NOT_IN_GAME`, `TARGET_NOT_IN_SAME_GAME`, `EMAIL_TAKEN`, `PSEUDONYM_TAKEN` |
| 422 | Règle de jeu refusée | `INVALID_HERO_NAME`, `INVALID_ABILITY_SCORE`, `EQUIPMENT_NOT_ALLOWED`, `ITEM_NOT_USABLE`, `INVALID_TARGET`, `CLASS_NOT_ALLOWED`, `PASSWORD_TOO_SHORT` |

## Architecture

Le projet est découpé en **modules métier**, chacun organisé en couches :

```
untitled/src/main/java/apijeurole/
├── Main.java        démarre le serveur Grizzly
├── config/          assemblage de l'application : installers des modules et injection des dépendances
├── commun/          erreurs métier, mapping HTTP, authentification, dés
├── joueur/          comptes, sessions et jetons
├── heros/           héros, équipement, inventaire, expérience
├── lobby/           salles d'attente et lancement de la partie
├── partie/          état d'une partie « chacun pour soi »
└── combat/          attaques, fuite, garde et tir précis
```

Chaque module suit la même structure :

| Couche | Rôle |
|---|---|
| `api` | Ressources REST (Jersey) : reçoivent la requête HTTP, valident sa forme, appellent l'application et renvoient la réponse |
| `api/dto` | Requêtes et réponses JSON (la structure exacte échangée avec l'extérieur) |
| `application` | Services et cas d'utilisation : orchestrent le dépôt et le domaine, et renvoient des vues (jamais les entités) |
| `domain` | Entités, objets de valeur, règles métier et ports (interfaces des dépôts), sans aucune dépendance technique |
| `domain/exception` | Erreurs métier du module |
| `infrastructure` | Implémentations techniques : dépôts en mémoire, hachage Argon2, générateur de dés |

Règles de dépendance : `api` → `application` → `domain`, et `infrastructure` → `domain`. Le domaine n'importe ni Jersey, ni l'API, ni l'infrastructure. Seul `config` connaît toutes les couches pour les relier.

Choix de conception :

- **Un `Installer` par module** (dans `config/`) enregistre ses ressources dans Jersey ; `ConfigurationApplication` les assemble.
- **Erreurs métier** : toute règle refusée lève une `ErreurMetier` avec une `CategorieErreur`, convertie en statut HTTP par `ErreurMetierMapper`.
- **Dés injectables** : le port `LanceurDes` (domaine) est implémenté par `DesAleatoires` (infrastructure) ; les tests y branchent un dé truqué.
- **Ports et adaptateurs** : les modules `lobby` et `partie` accèdent aux héros par une interface `HerosGateway`, implémentée dans leur couche `infrastructure`.
- **Stockage en mémoire** (`InMemory…Repository`) : aucune base de données.
- **Code sans commentaires** : les noms de classes et de méthodes doivent suffire à comprendre le code ; les méthodes restent courtes.

Technologies : Jersey 3.1.5, Grizzly, JSON-B, Argon2 (`argon2-jvm`), JUnit 5, Truth, Mockito, ArchUnit.

## Problèmes fréquents

| Erreur | Cause | Solution |
|---|---|---|
| `package org.junit.jupiter.api does not exist` | IntelliJ compile sans passer par Maven | Ouvrir le dossier `untitled` et cocher **Delegate IDE build/run actions to Maven** |
| `Address already in use: bind` | Un serveur roule déjà sur le port 8080 | Arrêter l'ancien avec ⏹ dans l'onglet **Run**, ou changer de port avec `PORT` |
| `401 NOT_AUTHENTICATED` | Jeton absent, faux ou perdu après un redémarrage | Se reconnecter avec `POST /sessions` et mettre à jour `@token` |
| Des `WARNING` au démarrage (`Unsafe`, `JNA`, `WADL`…) | Avertissements des librairies | Rien à faire, le serveur fonctionne |

## Contribuer

1. Partir de `develop` à jour :
   ```bash
   git switch develop
   git pull
   git switch -c feat/<code-story>-<description>   # ex. feat/l3-rejoindre-lobby
   ```
2. Coder, puis vérifier que `mvn test` passe.
3. Respecter les couches (voir Architecture), ne pas écrire de commentaires et garder les méthodes courtes.
   Ne pas committer les fichiers de configuration d'IntelliJ (`.idea/`, `*.iml`).
4. Committer avec un message du genre `feat(lobby): rejoindre un lobby (L3)`, puis pousser.
5. Ouvrir une pull request **vers `develop`** (pas `main`), avec `Closes #<numéro de l'issue>` dans la description.

## Équipe

Ce projet a été réalisé en équipe de cinq personnes dans le cadre du cours 420-310-MV au Cégep Marie-Victorin.

| Membre | Profil GitHub |
|---|---|
| Davide Cipolla | [@dav-cip](https://github.com/dav-cip) |
| Cyberb101 | [@cyberb101](https://github.com/cyberb101) |
| Anes Mohamed Mahgoun | [@dzlakaza](https://github.com/dzlakaza) |
| Mohammad Nasr Hasmi | [@mohammadnasrhasmi-beep](https://github.com/mohammadnasrhasmi-beep) |
| Danley Philippe | [@danley2332](https://github.com/danley2332) |

## Outils d'intelligence artificielle

- **Claude (Anthropic)** — Assistant IA ayant contribué au développement, à la refactorisation, à la rédaction et à l'amélioration du code. [Profil GitHub](https://github.com/claude).
