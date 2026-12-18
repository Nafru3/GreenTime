# GreenTime 🌱

**Mesurer, comprendre et réduire l'empreinte environnementale de nos usages mobiles**

> Projet réalisé dans le cadre du cours **8INF865 – Développement mobile**.

<p align="center">
  <img src="app/src/main/res/drawable/ours.png" alt="Mascotte de GreenTime : un ours polaire souriant portant un foulard vert" width="260">
</p>

## Sommaire

- [Concept de l'application](#concept-de-lapplication)
- [La mascotte et les animations Rive](#la-mascotte-et-les-animations-rive)
- [Fonctionnalités principales](#fonctionnalités-principales)
- [Architecture de l'application](#architecture-de-lapplication)
- [Calcul de l'impact environnemental](#calcul-de-limpact-environnemental)
- [Présentation des écrans](#présentation-des-écrans)
- [Confidentialité et permissions](#confidentialité-et-permissions)
- [Installation et lancement](#installation-et-lancement)
- [Tests](#tests)
- [Limites et perspectives](#limites-et-perspectives)

---

## Concept de l'application

**GreenTime** est une application Android native qui rend visible l'empreinte écologique de notre vie numérique quotidienne. Derrière chaque application ouverte, chaque vidéo regardée et chaque gigaoctet téléchargé se cachent une consommation d'électricité, des émissions de gaz à effet de serre et une consommation d'eau, sur le téléphone comme dans les réseaux et les centres de données.

L'application part d'un constat simple : notre impact numérique est **invisible** et donc difficile à réduire. GreenTime le rend concret à partir des données d'utilisation déjà collectées par Android, sans demander à l'utilisateur de saisir quoi que ce soit.

Le concept s'articule autour de trois questions :

| Question | Réponse apportée par GreenTime |
| --- | --- |
| **Combien ?** | Estimation quotidienne du CO₂e, de l'énergie, de l'eau et des jours d'absorption d'un arbre nécessaires pour compenser. |
| **Où ?** | Classement des applications les plus contributrices, graphiques sur 7 jours, 30 jours ou 6 mois, et fiche détaillée par application. |
| **Comment agir ?** | Limites par application (alerte ou blocage), défi quotidien avec série de jours réussis, et classement social optionnel pour se motiver entre amis. |

Le positionnement de GreenTime repose sur quatre principes :

- **Agir plutôt que culpabiliser** : les données sont présentées avec une mascotte bienveillante et des objectifs accessibles.
- **Local d'abord** : les statistiques d'utilisation, les limites et la progression des défis restent sur le téléphone.
- **Compte optionnel** : toutes les fonctions de suivi et de limite fonctionnent sans compte. La connexion Firebase n'est nécessaire que pour l'espace social.
- **Données compréhensibles** : chaque écran relie un chiffre à une action concrète (« Ajouter une limite », « Continuer sans compte », etc.).

---

## La mascotte et les animations Rive

<p align="center">
  <img src="app/src/main/res/drawable/ours.png" alt="Ours polaire GreenTime avec un foulard vert" width="220">
</p>

GreenTime est accompagné par une mascotte : **un ours polaire souriant portant un foulard vert**, qui salue l'utilisateur de la patte. Le fichier image se trouve dans [`app/src/main/res/drawable/ours.png`](app/src/main/res/drawable/ours.png).

### Une inspiration assumée de la chouette de Duolingo

Pour rendre un sujet sérieux plus accessible, nous nous sommes **inspirés de la chouette de Duolingo** : une mascotte expressive qui accompagne l'utilisateur au quotidien, réagit à ses progrès et transforme une mécanique de suivi en expérience ludique et bienveillante. Nous avons repris ce principe — et non le personnage — en l'adaptant à l'identité de GreenTime :

- **Un ours polaire** plutôt qu'un oiseau, pour faire écho à la banquise, au climat et à la protection de l'environnement.
- **Un foulard vert** pour rappeler la palette et la thématique écologique de l'application.
- **Des réactions émotionnelles** portées par des animations Rive : félicitation lorsque l'impact baisse, compassion lorsqu'il augmente, flamme pour la série de défis, lunettes de soleil pour le classement social.

### Intégration technique de Rive

Toutes les animations de la mascotte sont des fichiers **Rive** (`.riv`) stockés dans `app/src/main/res/raw/`. Le runtime Rive est initialisé au démarrage dans `GreenTimeApplication` (`Rive.init(this)`), puis utilisé dans les écrans via le composable réutilisable [`RiveAnimation.kt`](app/src/main/java/com/example/greentime/views/components/RiveAnimation.kt).

| Animation | Fichier | Écran | Intention |
| --- | --- | --- | --- |
| Salutation | `hi.riv` | Bienvenue | Accueillir l'utilisateur qui découvre GreenTime. |
| Très content | `veryhappy.riv` | Accueil | Réagir positivement à un impact en baisse, stable ou sans comparaison avec la veille. |
| Triste | `sad.riv` | Accueil | Montrer de l'empathie lorsque l'impact du jour dépasse celui de la veille. |
| Flamme | `firev2.riv` | Défis | Incarner la série de jours réussis (*streak*). |
| Cloche | `bell.riv` | Contrôle des applications | Rappeler le rôle des alertes et des limites. |
| Mascotte en bas d'écran | `fakebottom.riv` | Connexion / inscription | Occuper l'espace inférieur et accompagner le formulaire. |
| Lunettes de soleil | `sunglass.riv` | Social | Mascotte confiante pour l'espace amis et classement. |

D'autres variantes (`angry`, `bored`, `happy`, `impatient`, `right`, `sleep`, `fire`, `bottom`) sont également présentes dans `res/raw` et pourront enrichir les réactions de la mascotte dans les évolutions futures.

---

## Fonctionnalités principales

- **Tableau de bord quotidien** : impact du jour en CO₂e, comparaison avec la veille, eau, énergie, équivalent en jours d'absorption d'un arbre et top 20 des applications les plus contributrices.
- **Statistiques historiques** : graphique en colonnes sur 7 jours, 30 jours ou 6 mois, avec répartition du CO₂ par application.
- **Détail par application** : électricité, eau, CO₂e, temps d'utilisation, données réseau et équivalent arbre pour une application donnée.
- **Contrôle des applications** : limites quotidiennes par temps d'écran (heures/minutes) ou par empreinte CO₂ (grammes/jour), avec deux modes d'action : **notifier** ou **bloquer**.
- **Défi Streak** : objectif quotidien de 1,5 kg de CO₂e, série de jours réussis, vue hebdomadaire et paliers de récompense.
- **Espace social optionnel** : création de compte, connexion, ajout d'amis et classement du jour (contacts ou global), du plus faible au plus fort impact.
- **Mode invité** : accès à toutes les fonctions locales sans créer de compte.
- **Thème Material 3** : palette verte, prise en charge des modes clair et sombre.
- **Mascotte animée** : animations Rive intégrées aux moments clés du parcours.

---

## Architecture de l'application

### Vue d'ensemble

GreenTime est une application **Android native en Kotlin** développée avec **Jetpack Compose**. Son architecture s'inspire de **MVVM** et d'une organisation en couches de type *Clean Architecture* : les écrans ne communiquent jamais directement avec Android ou Firebase, ils passent par des ViewModels, des interfaces de dépôts et des sources de données. **Hilt** assure l'injection de dépendances et le câblage entre ces couches.

```mermaid
flowchart TB
    subgraph Presentation["Présentation — Jetpack Compose"]
        Nav["MainActivity / GreenTimeApp<br/>Navigation Compose"]
        Screens["Écrans et composants<br/>Welcome · Home · Stats · Challenges<br/>Limit · Social · AppDetails · Permission"]
        VM["ViewModels Hilt<br/>StateFlow / UiState"]
        Nav --> Screens
        Screens -->|"actions utilisateur"| VM
        VM -->|"état immuable"| Screens
    end

    subgraph Domain["Domaine"]
        Calculator["ImpactCalculator<br/>ImpactFactors"]
        Models["Modèles métier"]
        Contracts["Interfaces de dépôts"]
    end

    subgraph Data["Données"]
        Local["Sources locales<br/>UsageStatsManager · NetworkStatsManager<br/>PackageManager · SharedPreferences · Notifications"]
        Remote["Firebase<br/>Auth · Firestore"]
        Service["AppLimitAccessibilityService<br/>surveillance des limites"]
    end

    VM --> Calculator
    VM --> Contracts
    Calculator --> Models
    Contracts -.->|"implémentations"| Local
    Contracts -.->|"implémentations"| Remote
    Service --> Contracts

    DI["Hilt<br/>RepositoryModule · DispatcherModule"] -.->|"injecte"| VM
    DI -.->|"lie les interfaces"| Contracts
```

### Flux de données

Le flux est unidirectionnel :

1. L'utilisateur interagit avec un écran Compose (par exemple, l'onglet Accueil).
2. Le ViewModel lance une coroutine dans `viewModelScope` et appelle une interface de dépôt (`AppRepository`).
3. L'implémentation du dépôt lit les sources locales (`UsageStatsManager`, `NetworkStatsManager`, `PackageManager`) sur le dispatcher IO.
4. Le domaine combine ces données : `ImpactCalculator` transforme temps d'utilisation et octets réseau en impact environnemental.
5. Le ViewModel publie un état immuable (`HomeUiState`, `StatsUiState`, etc.) dans un `StateFlow`.
6. L'écran collecte l'état avec `collectAsStateWithLifecycle()` et se recompose.

Les écrans observent également le cycle de vie (`ON_RESUME`) pour recharger les données lorsque l'utilisateur revient dans l'application.

### Organisation des packages

```text
app/src/main/java/com/example/greentime/
├── GreenTimeApplication.kt        # @HiltAndroidApp + initialisation de Rive
├── MainActivity.kt                # Activité Compose, navigation, barre inférieure
├── data/
│   ├── local/                     # Capteurs Android, préférences, notifications, service d'accessibilité
│   └── remote/                    # FirebaseSocialRepository (Auth + Firestore)
├── di/                            # Modules Hilt (RepositoryModule, DispatcherModule)
├── domain/
│   ├── model/                     # Modèles métier et ImpactCalculator
│   └── repository/                # Interfaces et implémentations locales des dépôts
├── ui/
│   ├── icons/                     # Icônes vectorielles personnalisées de la barre de navigation
│   └── theme/                     # Thème Material 3, couleurs, typographie
└── views/
    ├── apps/                      # Détail d'une application
    ├── challenges/                # Défi Streak
    ├── components/                # Composants réutilisables (RiveAnimation, ThemedText, PeriodTabBar…)
    ├── home/                      # Tableau de bord quotidien
    ├── limit/                     # Contrôle des applications
    ├── permission/                # Demande d'accès aux statistiques d'utilisation
    ├── session/                   # État global de session Firebase
    ├── social/                    # Connexion et espace social
    ├── stats/                     # Statistiques et graphiques
    └── welcome/                   # Écran d'accueil / onboarding
```

Les ressources complémentaires se trouvent dans :

- `app/src/main/res/raw/` : animations Rive (`.riv`) ;
- `app/src/main/res/drawable/` : image de la mascotte (`ours.png`), fond de l'écran de bienvenue, icône de notification ;
- `app/src/main/res/xml/app_limit_accessibility_service.xml` : configuration du service d'accessibilité.

### Rôle des composants

| Composant | Responsabilité |
| --- | --- |
| `MainActivity` / `GreenTimeApp` | Point d'entrée Compose, thème, vérification de l'accès aux statistiques, état de session et `NavHost`. |
| `SessionViewModel` | Expose l'état d'authentification Firebase (`Boolean?`) pour choisir l'écran de départ. |
| ViewModels (`HomeViewModel`, `StatsViewModel`, etc.) | Orchestrent le chargement, les actions utilisateur et exposent un `StateFlow` d'état UI. |
| `ImpactCalculator` / `ImpactFactors` | Cœur métier : conversion temps + données réseau + catégorie d'application en impact environnemental. |
| `AppRepository` / `AppRepositoryImpl` | Agrège applications installées, temps d'utilisation, trafic réseau et icônes. |
| `AppLimitRepository` | Persiste les limites dans `SharedPreferences` (JSON). |
| `SocialRepository` / `FirebaseSocialRepository` | Authentification, publication des scores agrégés, classements et gestion des amis. |
| `LimitNotificationRepository` | Crée le canal et affiche les notifications d'alerte ou de blocage (avec anti-spam de 60 secondes). |
| `AppLimitAccessibilityService` | Détecte le changement d'application au premier plan, vérifie la limite et applique l'action choisie. |
| `RepositoryModule` / `DispatcherModule` | Lient les interfaces aux implémentations et fournissent le dispatcher IO via Hilt. |
| `RiveAnimation` / `ThemedText` | Composants d'affichage réutilisables pour les animations et la typographie. |

### Navigation

La navigation est déclarée dans `MainActivity.kt` avec **Navigation Compose** :

- `welcome` : écran de bienvenue (mode invité ou connexion) ;
- `login` : connexion et création de compte ;
- `home`, `stats`, `challenges`, `social` : les quatre onglets principaux, affichés dans la barre de navigation inférieure ;
- `limit` : contrôle des applications ;
- `app-details/{packageName}` : détail d'une application, avec le nom de package encodé dans l'URL.

La barre inférieure n'est visible que sur les quatre destinations principales. Au lancement, `GreenTimeApp` vérifie d'abord l'autorisation d'accès aux statistiques d'utilisation : sans elle, seul `PermissionView` est affiché. Une fois l'autorisation accordée, l'état de session Firebase détermine l'écran de départ (`home` si connecté, `welcome` sinon).

### Persistance et services

| Besoin | Mécanisme |
| --- | --- |
| Limites d'applications | `AppLimitDataSource` — `SharedPreferences` + JSON (`green_time_limits`). |
| Progression du défi | `ChallengeProgressStore` — ensemble de dates `yyyy-MM-dd` dans `SharedPreferences` (`challenge_progress`). |
| Anti-spam des notifications | `LimitNotificationRepositoryImpl` — horodatage par limite dans `SharedPreferences` (`green_time_notifications`). |
| Comptes et classements | Firebase Authentication (e-mail / mot de passe) et Cloud Firestore. |
| Blocage des applications | `AppLimitAccessibilityService`, service d'accessibilité Android. |

---

## Calcul de l'impact environnemental

Le calcul est centralisé dans `domain/model/ImpactFactors.kt`. Pour chaque application et une période donnée, GreenTime récupère :

- le **temps passé au premier plan** via `UsageStatsManager` ;
- les **octets réseau** (Wi-Fi + mobile, reçus + envoyés) via `NetworkStatsManager`, associés à l'UID de l'application ;
- la **catégorie** de l'application (jeu, vidéo, réseaux sociaux, audio, etc.).

### Étapes du calcul

Soit `h` le temps d'utilisation en heures et `Go` le trafic réseau en gigaoctets décimaux :

```text
h  = temps_au_premier_plan_ms / 3 600 000
Go = octets_totaux / 1 000 000 000

Énergie appareil  = h × puissance_catégorie / 1000            (kWh)
Énergie réseau    = Go × 0,1                                  (kWh)
Énergie totale    = Énergie appareil + Énergie réseau

CO₂e (kg) = (Énergie appareil × 2 + Énergie réseau × 450) / 1000

Eau (L)   = Énergie réseau × 1,8
          + (0,3 × Énergie réseau) × 1,8

Jours-arbre = CO₂e / (20 / 365)
```

### Facteurs utilisés

| Facteur | Valeur par défaut | Remarque |
| --- | --- | --- |
| Énergie réseau | 0,1 kWh/Go | Réseau mobile et fixe confondus. |
| Part datacenter de l'énergie réseau | 30 % | Utilisée pour le calcul de l'eau (WUE). |
| Intensité carbone de l'appareil | 2 g CO₂e/kWh | Hypothèse inspirée du mix hydroélectrique québécois. |
| Intensité carbone du réseau | 450 g CO₂e/kWh | Moyenne mondiale. |
| EWIF réseau | 1,8 L/kWh | Eau consommée pour produire l'électricité réseau. |
| EWIF appareil | 0 L/kWh | Hypothèse locale. |
| WUE datacenter | 1,8 L/kWh | Appliqué à la part datacenter. |
| Absorption d'un arbre | 20 kg CO₂e/an | Sert à exprimer l'impact en « jours d'absorption d'un arbre ». |

Puissance moyenne du téléphone selon la catégorie d'application :

| Catégorie | Puissance (W) |
| --- | --- |
| `GAME` | 2,5 |
| `VIDEO` | 2,0 |
| `SOCIAL` | 1,5 |
| `AUDIO` | 0,8 |
| `OTHER` (et catégories par défaut) | 1,2 |

> **Important :** ces facteurs sont des hypothèses de travail regroupées dans `ImpactFactors` et signalées par des `TODO` dans le code. GreenTime produit donc des **estimations indicatives** destinées à sensibiliser et à comparer les usages, et non une mesure certifiée de l'empreinte carbone. Les valeurs de fabrication allouée (`deviceManufacturingGCo2PerHour`, `deviceManufacturingWaterLPerHour`) sont déjà prévues dans le modèle mais ne sont pas encore intégrées au calcul.

---

## Présentation des écrans

### Vue d'ensemble

| Écran | Route / déclenchement | Rôle |
| --- | --- | --- |
| Autorisation requise | Affiché automatiquement tant que l'accès aux statistiques manque | Expliquer et ouvrir les paramètres Android. |
| Bienvenue | `welcome` | Présenter GreenTime et proposer connexion ou mode invité. |
| Connexion / inscription | `login` | S'authentifier via Firebase ou créer un compte. |
| Accueil | `home` (onglet) | Résumé de l'impact du jour et top des applications. |
| Statistiques | `stats` (onglet) | Graphique d'évolution et classement des applications. |
| Défis | `challenges` (onglet) | Défi Streak, objectif quotidien et récompenses. |
| Social | `social` (onglet) | Amis et classements du jour. |
| Contrôle des applications | `limit` | Configurer, activer, modifier ou supprimer des limites. |
| Détail d'une application | `app-details/{packageName}` | Impact détaillé d'une application pour aujourd'hui. |

La barre de navigation inférieure présente quatre onglets avec des icônes personnalisées : **Accueil**, **Stats**, **Défis** et **Social**. L'onglet actif utilise une icône pleine et la couleur primaire du thème.

### 1. Autorisation requise — `PermissionView`

- **Rôle** : GreenTime a besoin de l'accès aux statistiques d'utilisation (`PACKAGE_USAGE_STATS`) pour lire le temps passé dans les applications.
- **Contenu** : titre « Autorisation requise », explication en deux étapes et bouton « Ouvrir les paramètres ».
- **Comportement** : tant que l'autorisation n'est pas accordée, cet écran est affiché à la place de toute la navigation, sans barre inférieure. Au retour dans l'application (`ON_RESUME`), l'autorisation est revérifiée automatiquement ; si elle est accordée, GreenTime bascule vers l'écran de bienvenue ou l'accueil.
- **Complément** : l'écran Accueil contient aussi une carte de rappel avec un bouton « Autoriser l'accès » si la permission est retirée en cours d'utilisation.

### 2. Bienvenue — `WelcomeScreen`

- **Rôle** : premier écran de découverte et porte d'entrée vers la connexion ou le mode invité.
- **Contenu** :
  - image de fond `background_login.png` ;
  - logo GreenTime accompagné de la baseline « Chaque clic compte 🌱 » ;
  - animation Rive `hi.riv` montrant la mascotte qui salue ;
  - message « Ensemble pour une planète plus verte » et texte de présentation ;
  - bouton principal « Se connecter → » et lien secondaire « Continuer sans compte ».
- **Comportement** : « Se connecter » ouvre `login`. « Continuer sans compte » ouvre l'accueil en mode invité et retire l'écran de bienvenue de la pile de navigation.

### 3. Connexion / inscription — `SocialLoginView`

- **Rôle** : authentifier l'utilisateur auprès de Firebase Authentication, ou créer un compte avec un nom d'utilisateur unique.
- **Contenu** :
  - formulaire dans une carte, avec bascule entre « Se connecter » et « Créer un compte » ;
  - champs **Courriel**, **Mot de passe** et, en création de compte, **Nom d'utilisateur** ;
  - indicateur de chargement, messages d'erreur et de confirmation ;
  - animation Rive `fakebottom.riv` en bas de l'écran.
- **Validation** : le nom d'utilisateur est normalisé en minuscules et doit respecter `^[a-z0-9_]{3,20}$`. Lors de la création, une transaction Firestore vérifie l'unicité du pseudo dans la collection `usernames` et crée le profil dans `users/{uid}` ; en cas d'échec, le compte Firebase créé est supprimé.
- **Accès** : depuis le bouton « Se connecter » de l'écran de bienvenue, ou automatiquement si l'utilisateur ouvre l'onglet Social sans être connecté. Après authentification, l'application redirige vers l'accueil.

### 4. Accueil — `HomeScreen`

- **Rôle** : tableau de bord quotidien de l'utilisateur.
- **Contenu** :
  - **En-tête** : « Bonjour {nom} 👋 » (ou « Bonjour 👋 » en mode invité), sous-titre et bouton **« Limites »** vers l'écran de contrôle des applications ;
  - **Carte impact du jour** : dégradé vert, émissions en grammes de CO₂, variation en pourcentage par rapport à la veille et animation Rive (`veryhappy.riv` si l'impact baisse, est stable ou n'a pas de comparaison, `sad.riv` s'il augmente) ;
  - **Trois indicateurs** : eau (L), énergie (kWh) et jours d'absorption d'un arbre ;
  - **Utilisation des applications** : liste des 20 applications les plus contributrices en CO₂ du jour, triées par impact décroissant, avec icône, part en pourcentage, barre de progression et émissions en grammes.
- **Interactions** : un clic sur une application ouvre sa fiche détaillée (`app-details/{packageName}`). Les données sont rechargées à chaque retour sur l'écran (`ON_RESUME`) et le nom d'utilisateur est récupéré depuis le profil Firebase quand un compte est connecté.
- **États** : chargement, erreur, absence d'utilisation enregistrée et carte d'autorisation si la permission manque.

### 5. Statistiques — `StatsScreen`

- **Rôle** : visualiser l'évolution de l'empreinte et identifier les applications les plus lourdes sur une période.
- **Contenu** :
  - sélecteur de période **7 jours**, **30 jours** ou **6 mois** (`PeriodTabBar`) ;
  - carte principale avec le total de CO₂e de la période et un graphique en colonnes réalisé avec **Vico** ;
  - liste « Utilisation des Applications » : icône, nom, part en pourcentage et émissions, triée par impact décroissant.
- **Agrégation** : le graphique comporte 7 points quotidiens sur 7 jours, 10 points de 3 jours sur 30 jours et 6 points de 30 jours sur 6 mois. Les libellés s'adaptent (jours de la semaine, numéro de point, mois).
- **Interactions** : changer de période relance le calcul ; un clic sur une application ouvre sa fiche détaillée. Les statistiques sont également rechargées au retour sur l'écran.

### 6. Détail d'une application — `AppDetailsScreen`

- **Rôle** : comprendre précisément l'impact d'une application pour la journée en cours.
- **Contenu** :
  - barre supérieure avec retour et nom de l'application ;
  - carte résumé avec icône, nom et part du CO₂ quotidien ;
  - six cartes de détail : **Électricité estimée**, **Eau estimée**, **Émissions de CO₂e**, **Temps d'utilisation**, **Données réseau** et **Absorption par un arbre** ;
  - note rappelant que les valeurs sont des estimations basées sur le temps d'utilisation et les données réseau ;
  - bouton **« Ajouter une limite »** qui ouvre l'écran de contrôle des applications.
- **Comportement** : l'écran lit l'utilisation du jour pour le package reçu en argument. Il affiche un message si la permission manque ou si aucune donnée d'utilisation n'existe pour cette application aujourd'hui.

### 7. Défis — `ChallengeScreen`

- **Rôle** : motiver l'utilisateur à réduire sa consommation quotidienne grâce à une série de jours réussis.
- **Objectif** : rester sous **1,5 kg de CO₂e par jour** (soit 1 500 g). La journée est marquée comme réussie si l'impact total du jour est inférieur ou égal à cette limite.
- **Contenu** :
  - **Carte Streak** : nombre de jours consécutifs réussis, prochain palier, barre de progression et animation Rive `firev2.riv` ;
  - **Ta limite quotidienne** : limite en grammes, valeur du jour, barre de progression et message indiquant si la limite est respectée ou dépassée ;
  - **Cette semaine** : sept jours du lundi au dimanche ; les jours réussis affichent une coche, le jour courant est mis en évidence ;
  - **Prochaine récompense** : paliers à 7, 14, 30, 60 et 100 jours, associés aux badges **Graine**, **Pousse**, **Forêt**, **Gardien** et **Légende**.
- **Persistance** : les jours réussis sont enregistrés localement par `ChallengeProgressStore` (clés `yyyy-MM-dd`). La série est recalculée en remontant les jours consécutifs réussis ; si la journée en cours dépasse la limite, la série affichée retombe à 0.

### 8. Contrôle des applications — `LimitScreen`

- **Rôle** : définir des limites d'usage par application et les faire respecter automatiquement.
- **Contenu** :
  - en-tête avec l'animation `bell.riv` et un texte de présentation ;
  - encart d'activation du service d'accessibilité s'il n'est pas activé, avec bouton « Configurer le blocage » vers les paramètres Android ;
  - liste des limites configurées : icône, nom de l'application, résumé de la limite, interrupteur d'activation et état étendu ;
  - bouton fixe en bas **« Ajouter une limite »**.
- **Actions sur une limite** : un appui ouvre un panneau pour choisir entre **Notifier (recommandé)** et **Bloquer l'accès** ; un double-appui ou un appui long ouvre la modification. Le dialogue d'édition permet aussi de **supprimer** la limite.
- **Formulaire d'ajout / modification** :
  1. rechercher et sélectionner une application installée (l'application GreenTime elle-même est exclue) ;
  2. choisir l'action à la limite atteinte : **M'avertir** (notification) ou **Bloquer** (empêcher l'ouverture) ;
  3. choisir le critère : **Temps d'écran** (heures et minutes par jour, 0–59 minutes) ou **Empreinte CO₂** (grammes de CO₂ par jour) ;
  4. enregistrer. Sur Android 13 et plus, la permission `POST_NOTIFICATIONS` est demandée à ce moment-là.
- **Affichage** : si l'usage du jour dépasse une limite active, la carte correspondante signale « Tu as dépassé la limite aujourd'hui ! » à l'ouverture du panneau.
- **Application en arrière-plan** : `AppLimitAccessibilityService` écoute les changements de fenêtre (`typeWindowStateChanged`). Lorsqu'une application soumise à une limite active passe au premier plan, le service compare l'usage du jour au seuil. En mode **Notifier**, il envoie une notification ; en mode **Bloquer**, il envoie une notification de blocage, revient à l'écran d'accueil Android et ramène l'utilisateur dans GreenTime.

### 9. Social — `SocialView`

- **Rôle** : créer une émulation positive en comparant son impact quotidien avec celui de ses contacts ou de la communauté.
- **Accès** : l'onglet Social exige un compte Firebase ; sinon, l'application redirige vers l'écran de connexion.
- **Contenu** :
  - titre « Amis & classement » ;
  - deux filtres : **Mes contacts** et **Classement global** ;
  - dans « Mes contacts », un champ permet d'ajouter un ami par son nom d'utilisateur ;
  - classement du jour : rang, initiale, `@pseudo` (avec la mention « (toi) » pour l'utilisateur courant), impact en grammes de CO₂e aujourd'hui ; la ligne de l'utilisateur courant est surlignée ;
  - bouton **« Se déconnecter »** ;
  - animation Rive `sunglass.riv` en bas de l'écran.
- **Données partagées** : à chaque chargement de l'espace social, l'impact agrégé du jour (CO₂e, eau, énergie, jours-arbre) est publié dans Firestore sous `dailyImpacts/{date UTC}/scores/{uid}`. Le classement global affiche les 50 meilleurs scores ; les classements sont triés **du plus faible au plus élevé impact CO₂e**, car une empreinte plus basse est meilleure.
- **Ajout d'ami** : le pseudo est normalisé (suppression d'un éventuel `@`, minuscules), recherché dans `usernames`, puis ajouté dans la sous-collection `users/{uid}/friends`. Il est impossible de s'ajouter soi-même.
- **Vie privée** : seuls le pseudo et les impacts quotidiens agrégés sont envoyés. Les applications utilisées, le temps d'écran détaillé et les données réseau restent sur le téléphone.

---

## Confidentialité et permissions

### Données traitées

| Données | Où elles restent | Utilisation |
| --- | --- | --- |
| Temps d'utilisation par application | Téléphone | Estimation de l'impact, statistiques, limites, défi. |
| Trafic réseau par UID | Téléphone | Estimation de l'énergie réseau, du CO₂e et de l'eau. |
| Liste des applications installées et icônes | Téléphone | Sélection des applications à limiter et affichage des listes. |
| Limites configurées | Téléphone (`SharedPreferences`) | Application des limites. |
| Progression du défi | Téléphone (`SharedPreferences`) | Série et récompenses. |
| Pseudo, courriel et mot de passe | Firebase Authentication | Compte et connexion. |
| Pseudo + impacts quotidiens agrégés | Cloud Firestore | Classement social et liste d'amis. |

### Permissions Android déclarées

| Permission / service | Finalité |
| --- | --- |
| `PACKAGE_USAGE_STATS` | Accès spécial accordé manuellement dans les paramètres « Accès aux données d'utilisation » ; nécessaire au calcul de l'impact. |
| `QUERY_ALL_PACKAGES` | Lister les applications installées, leurs noms et leurs icônes. |
| `POST_NOTIFICATIONS` | Envoyer les alertes de limite et de blocage (demandée à l'exécution sur Android 13+). |
| `INTERNET` | Authentification et synchronisation Firebase. |
| `AppLimitAccessibilityService` (`BIND_ACCESSIBILITY_SERVICE`) | Détecter l'application au premier plan et appliquer les limites de type « Bloquer ». Le service déclare `canRetrieveWindowContent="false"` : il ne lit pas le contenu de l'écran. |

### Règles Firestore

Le fichier [`firestore.rules`](firestore.rules) limite les accès :

- un utilisateur connecté peut lire les profils et les scores, mais ne peut créer que son propre profil et son propre score ;
- les noms d'utilisateurs sont uniques et ne peuvent plus être modifiés ni supprimés ;
- chaque utilisateur ne peut gérer que sa propre liste d'amis ;
- les scores sont identifiés par la date UTC du jour et doivent contenir des valeurs numériques positives.

---

## Installation et lancement

### Prérequis

- **Android Studio** récent avec le SDK Android **37** installé (le module compile et cible l'API 37, avec `minSdk = 24`) ;
- un appareil physique ou un émulateur Android **API 24+** (un appareil physique est recommandé pour les statistiques d'utilisation, le trafic réseau et le service d'accessibilité) ;
- une connexion Internet pour les fonctions Firebase ;
- pour l'espace social : un projet Firebase configuré (voir [`FIREBASE_SETUP.md`](FIREBASE_SETUP.md)).

### Étapes

1. Cloner le dépôt ou ouvrir le dossier du projet dans Android Studio.
2. Laisser Gradle synchroniser le projet (`settings.gradle.kts`, `gradle/libs.versions.toml`).
3. **Pour activer les fonctions sociales**, suivre [`FIREBASE_SETUP.md`](FIREBASE_SETUP.md) :
   - créer un projet Firebase et ajouter l'application Android `com.example.greentime` ;
   - placer `google-services.json` dans `app/google-services.json` ;
   - activer le fournisseur **Adresse e-mail/Mot de passe** dans Firebase Authentication ;
   - créer une base Cloud Firestore et publier les règles de `firestore.rules`.
4. Lancer la configuration de lancement `app` sur un appareil ou un émulateur.

> Le plugin Google Services n'est appliqué que si `app/google-services.json` est présent. Sans ce fichier, l'application locale compile et fonctionne, mais les fonctions de compte et de classement affichent un message invitant à configurer Firebase.

### Ligne de commande

```bash
# Compiler l'APK de debug
./gradlew assembleDebug

# Lancer les tests unitaires
./gradlew testDebugUnitTest
```

Sous Windows, utiliser `gradlew.bat` à la place de `./gradlew`.

### Premier lancement

1. GreenTime demande l'accès aux statistiques d'utilisation : appuyer sur **« Ouvrir les paramètres »**, sélectionner GreenTime dans la liste et activer l'accès.
2. Revenir dans l'application : l'écran de bienvenue s'affiche.
3. Choisir **« Continuer sans compte »** pour utiliser GreenTime en mode invité, ou **« Se connecter »** pour créer un compte / se connecter.
4. Utiliser quelques applications, puis revenir sur l'accueil pour voir l'impact se mettre à jour.
5. Pour le blocage automatique, activer le service d'accessibilité depuis l'écran **Limites** (« Configurer le blocage »).

---

## Tests

Le projet contient un test unitaire JUnit du calcul d'impact dans [`ImpactCalculatorTest.kt`](app/src/test/java/com/example/greentime/ImpactCalculatorTest.kt) :

- **1 heure d'usage `SOCIAL` + 1 Go de données** donne `0,1015 kWh`, `0,045003 kg CO₂e`, `0,234 L` d'eau et l'équivalent en jours-arbre attendu ;
- **une utilisation nulle** produit un impact nul sur les quatre indicateurs.

Un test instrumenté d'exemple est également présent dans `app/src/androidTest/`. Les tests unitaires se lancent avec :

```bash
./gradlew testDebugUnitTest
```

---

## Limites et perspectives

- **Facteurs d'impact à calibrer** : les valeurs de `ImpactFactors` sont des hypothèses de travail à confronter à des sources scientifiques et à adapter au contexte (mix électrique, réseau, type d'appareil).
- **Fabrication non incluse** : l'empreinte liée à la fabrication du téléphone est prévue dans le modèle mais pas encore intégrée au calcul.
- **Service d'accessibilité** : le blocage dépend de l'activation du service par l'utilisateur et du comportement des surcouches constructeurs ; une solution alternative ou complémentaire pourrait être étudiée.
- **Richesse des interactions** : les animations Rive supplémentaires déjà présentes dans `res/raw` pourraient réagir à davantage de situations (limite atteinte, série perdue, félicitations, etc.).
- **Historique et export** : ajouter un stockage local plus riche (base de données), un historique consultable et un export des estimations.
- **Espace social** : envisager des demandes d'amis, des défis entre amis et une modération des noms d'utilisateurs.
- **Tests** : étoffer la couverture avec des tests de ViewModels, des tests d'interface Compose et des tests des règles Firestore.

---

<p align="center"><strong>GreenTime</strong> — Chaque clic compte 🌱<br>Projet académique réalisé dans le cadre du cours <strong>8INF865 – Développement mobile</strong>.</p>
