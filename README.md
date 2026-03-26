# 📱 ListeSN

Application Android native de démonstration développée dans le cadre du webinaire **Développement Android natif avec Kotlin** — Force N, Dakar, Sénégal.

---

## Table des matières

- [Aperçu](#aperçu)
- [Stack technique](#stack-technique)
- [Architecture](#architecture)
- [Structure du projet](#structure-du-projet)
- [API](#api)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Lancer l'application](#lancer-lapplication)
- [Fonctionnalités](#fonctionnalités)
- [Flux de données](#flux-de-données)
- [Concepts illustrés](#concepts-illustrés)
- [Ressources](#ressources)

---

## Aperçu

**ListeSN** est une application de liste de contacts qui récupère des utilisateurs depuis une API REST publique, les met en cache localement avec Room, et les affiche dans une interface construite entièrement avec Jetpack Compose.

L'app suit une stratégie **offline-first** : les données sont toujours lues depuis la base de données locale, le réseau ne servant qu'à les rafraîchir. L'application reste fonctionnelle même sans connexion.

| Écran liste | Écran détail |
|---|---|
| Liste de tous les contacts chargés depuis l'API | Nom, email, téléphone, adresse, entreprise |

---

## Stack technique

| Couche | Technologie |
|---|---|
| Langage | Kotlin 2.1 |
| UI | Jetpack Compose + Material Design 3 |
| Navigation | Navigation Compose (routes type-safe) |
| Architecture | MVVM + Clean Architecture |
| Injection de dépendances | Hilt |
| Réseau | Retrofit 2 + OkHttp + kotlinx.serialization |
| Base de données locale | Room 2.7 |
| Async | Coroutines + StateFlow |
| Build | Gradle Kotlin DSL + Version Catalog |
| IDE | Android Studio Meerkat |

---

## Architecture

L'application suit une architecture **MVVM en 4 couches** recommandée par Google :

```
┌──────────────────────────────────────────┐
│               UI Layer                   │
│   ListeScreen · DetailScreen             │
│   ListeViewModel · DetailViewModel       │
└────────────────┬─────────────────────────┘
                 │ StateFlow / collectAsStateWithLifecycle
┌────────────────▼─────────────────────────┐
│            Domain Layer                  │
│   UsersRepository (source de vérité)     │
└─────────┬──────────────┬─────────────────┘
          │              │
┌─────────▼────┐  ┌──────▼──────────────────┐
│  Local       │  │  Remote                 │
│  Room        │  │  Retrofit               │
│  UserDao     │  │  UsersApi               │
│  UserDatabase│  │  jsonplaceholder.org    │
└──────────────┘  └─────────────────────────┘
```

**Principe clé** : l'UI ne parle **jamais** directement à l'API. Room est l'unique source de vérité. Retrofit sert uniquement à alimenter Room.

---

## Structure du projet

```
app/src/main/java/com/listesn/
├── ListeSNApp.kt                  ← @HiltAndroidApp
├── MainActivity.kt                ← @AndroidEntryPoint, point d'entrée
│
├── data/
│   ├── model/
│   │   └── User.kt               ← @Entity Room + @Serializable Retrofit
│   ├── local/
│   │   ├── UserDao.kt            ← Requêtes Room (Flow)
│   │   └── UserDatabase.kt       ← @Database Room
│   ├── remote/
│   │   └── UsersApi.kt           ← Interface Retrofit
│   └── repository/
│       └── UsersRepository.kt    ← Orchestration local + réseau
│
├── di/
│   ├── NetworkModule.kt          ← Retrofit, OkHttp, Json
│   └── DatabaseModule.kt         ← Room, UserDao
│
└── ui/
    ├── AppNavigation.kt           ← NavHost, routes type-safe
    ├── theme/
    │   └── Theme.kt              ← MaterialTheme, ColorScheme
    ├── liste/
    │   ├── ListeScreen.kt        ← Composable liste + UserItem
    │   └── ListeViewModel.kt     ← StateFlow<ListeUiState>
    └── detail/
        ├── DetailScreen.kt       ← Composable détail
        └── DetailViewModel.kt    ← SavedStateHandle + Flow<User?>
```

---

## API

L'application consomme l'API publique **[jsonplaceholder.org](https://jsonplaceholder.org)** — aucune clé d'API requise.

### Endpoints utilisés

| Méthode | Endpoint | Description |
|---|---|---|
| `GET` | `/users` | Récupère la liste de tous les utilisateurs |
| `GET` | `/users/{id}` | Récupère un utilisateur par son ID |

### Exemple de réponse `/users`

```json
[
  {
    "id": 1,
    "firstname": "John",
    "lastname": "Doe",
    "email": "johndoe@example.com",
    "phone": "(555) 555-1234",
    "website": "www.johndoe.com",
    "address": {
      "street": "123 Main Street",
      "suite": "Apt. 4",
      "city": "Anytown",
      "zipcode": "12345-6789"
    },
    "company": {
      "name": "ABC Company",
      "catchPhrase": "Innovative solutions for all your needs"
    }
  }
]
```

### Modèle Kotlin correspondant

```kotlin
@Serializable
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int,
    val firstname: String,
    val lastname: String,
    val email: String,
    val phone: String,
    val website: String,
    @Embedded val address: Address,
    @Embedded(prefix = "company_") val company: Company,
)
```

> `ignoreUnknownKeys = true` est configuré dans le module Json — l'API renvoie des champs supplémentaires (login, birthDate, geo...) que le modèle ignore intentionnellement pour rester simple.

---

## Prérequis

- **Android Studio Meerkat** ou supérieur — [télécharger](https://developer.android.com/studio)
- **JDK 17** (inclus dans Android Studio)
- **SDK Android API 26+** (Android 8.0 Oreo minimum)
- **Émulateur Android** ou appareil physique
- Connexion internet pour la première synchronisation

---

## Installation

### 1. Cloner le projet

```bash
git clone https://github.com/ton-username/listesn.git
cd listesn
```

### 2. Ouvrir dans Android Studio

```
File → Open → sélectionner le dossier listesn
```

Android Studio téléchargera automatiquement les dépendances Gradle.

### 3. Synchroniser Gradle

```
File → Sync Project with Gradle Files
```

Ou cliquer sur le bouton **Sync Now** dans la barre de notification.

---

## Lancer l'application

### Sur un émulateur

1. **Tools → Device Manager → Create Device**
2. Choisir un profil (ex. Pixel 7), API 34 (Android 14)
3. Cliquer **Run ▶** ou `Shift+F10`

### Sur un appareil physique

1. Activer **Options développeur** sur le téléphone (7 taps sur "Numéro de build")
2. Activer **Débogage USB**
3. Brancher le téléphone, autoriser la connexion
4. Cliquer **Run ▶**

---

## Fonctionnalités

- ✅ **Liste de contacts** — chargée depuis `jsonplaceholder.org/users`, mise en cache dans Room
- ✅ **Écran détail** — nom complet, email, téléphone, site web, adresse, entreprise
- ✅ **Offline-first** — l'app affiche les données locales même sans réseau
- ✅ **Synchronisation automatique** — rafraîchissement au démarrage
- ✅ **Gestion des états UI** — Loading / Success / Error avec sealed class
- ✅ **Navigation type-safe** — routes sérialisables avec `@Serializable`

---

## Flux de données

```
jsonplaceholder.org/users
         │
         │  suspend fun getUsers(): List<User>
         ▼
   UsersApi (Retrofit)
         │
         │  dao.deleteAll() + dao.insertAll(users)
         ▼
   UserDao (Room)              ← écriture unique au sync
         │
         │  dao.getAll(): Flow<List<User>>
         ▼
  UsersRepository.users        ← stream continu
         │
         │  .map { ... }.stateIn(viewModelScope)
         ▼
  ListeViewModel.uiState       ← StateFlow<ListeUiState>
         │
         │  collectAsStateWithLifecycle()
         ▼
    ListeScreen (Compose)      ← recomposition automatique
```

---

## Concepts illustrés

Ce projet a été conçu pour illustrer les concepts du webinaire dans l'ordre suivant :

### Kotlin
- `data class` avec `@Serializable` et `@Entity`
- `sealed class` pour les états UI (`Loading`, `Success`, `Error`)
- Coroutines (`suspend`, `viewModelScope.launch`, `Dispatchers.IO`)
- `StateFlow` et `Flow` pour la programmation réactive
- Scope functions (`let`, `apply`)

### Jetpack Compose
- Composables (`@Composable`, `LazyColumn`, `ListItem`, `Card`, `Scaffold`)
- Gestion d'état (`collectAsStateWithLifecycle`, `by` délégation)
- `when` expression sur un sealed class pour switcher les états
- Navigation type-safe avec `@Serializable` routes

### Architecture MVVM
- Séparation claire en 4 couches : UI → ViewModel → Repository → DataSource
- `SavedStateHandle` dans le `DetailViewModel` pour récupérer les arguments de navigation
- `SharingStarted.WhileSubscribed(5000)` pour gérer le cycle de vie du StateFlow

### Données
- `@Entity`, `@Dao`, `@Database`, `@Insert(onConflict = REPLACE)`
- `Flow<List<User>>` dans le DAO pour des mises à jour automatiques de l'UI
- `@Embedded` pour stocker des sous-objets en colonnes plates dans Room
- Interface Retrofit avec `@GET`, `@Path`, et `suspend fun`
- `ignoreUnknownKeys = true` dans kotlinx.serialization pour la robustesse

### Injection de dépendances (Hilt)
- `@HiltAndroidApp` sur l'Application
- `@AndroidEntryPoint` sur l'Activity
- `@HiltViewModel` + `@Inject constructor` sur les ViewModels
- `@Module @InstallIn(SingletonComponent::class)` pour les dépendances globales
- `hiltViewModel()` dans les Composables

---

## Ressources

| Ressource | Lien |
|---|---|
| Documentation Android officielle | [developer.android.com](https://developer.android.com) |
| Cours Android (codelabs) | [developer.android.com/courses](https://developer.android.com/courses) |
| Now in Android (app référence Google) | [github.com/android/nowinandroid](https://github.com/android/nowinandroid) |
| Kotlin documentation | [kotlinlang.org](https://kotlinlang.org/docs/home.html) |
| Jetpack Compose | [developer.android.com/compose](https://developer.android.com/compose) |
| API de démo | [jsonplaceholder.org](https://jsonplaceholder.org) |
| Android Weekly (newsletter) | [androidweekly.net](https://androidweekly.net) |

---

## Auteur

Développé comme support pédagogique pour le webinaire **Développement Android natif avec Kotlin**
Dakar, Sénégal · 2025

---

> **Note pédagogique** — Ce projet est intentionnellement simple. En production, on ajouterait : des tests unitaires (JUnit5 + Mockk + Turbine), un pull-to-refresh, une barre de recherche, des animations de transition, et un module `domain` avec des UseCases.
