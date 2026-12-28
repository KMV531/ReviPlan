# ReviPlan

ReviPlan est une application Android, écrite en Java, qui aide à planifier ses révisions. Les données sont enregistrées sur le téléphone : l'application fonctionne sans compte ni connexion Internet.

**Auteur :** Koladja Momo Vinny Brayan<br>
**Cours :** Programmation Mobile

## Captures d'écran

|                                                 Liste des révisions                                                 |                                             Détail d'une révision                                              |                                         Nouvelle tâche                                          |
| :-----------------------------------------------------------------------------------------------------------------: | :------------------------------------------------------------------------------------------------------------: | :---------------------------------------------------------------------------------------------: |
| <img src="docs/screenshots/liste.png" alt="Écran principal avec la matière favorite et cinq révisions" width="240"> | <img src="docs/screenshots/detail.png" alt="Détail d'une révision avec ses points clés numérotés" width="240"> | <img src="docs/screenshots/formulaire.png" alt="Formulaire d'ajout d'une révision" width="240"> |

## Fonctionnalités

- Voir ses révisions à venir, triées par date limite.
- Consulter le détail d'une révision : matière, date limite, durée estimée et points clés.
- Ajouter une révision avec un formulaire. Tous les champs sont requis.
- Supprimer une révision, après confirmation.
- Choisir sa matière favorite, affichée sur l'écran principal.

Au premier lancement, l'application contient cinq révisions d'exemple. Il n'est pas encore possible de modifier une révision ni de la marquer comme terminée.

## Lancer le projet

**Prérequis :** une version récente d'Android Studio et un émulateur ou un téléphone sous Android 7.0 (API 24) ou plus.

1. Cloner le dépôt : `git clone https://github.com/KMV531/ReviPlan.git`
2. Ouvrir le dossier dans Android Studio et attendre la fin de la synchronisation Gradle.
3. Choisir un appareil, puis cliquer sur **Run**.

## Fonctionnement

```
MainActivity (liste)
 ├── appui sur une carte ──> DetailPage (détail)
 └── bouton « + » ─────────> NewRevision (formulaire)
```

Les trois écrans lisent et enregistrent leurs données avec `RevisionStore`. L'écran principal recharge la liste et la matière favorite chaque fois qu'il redevient visible.

## Design

L'application utilise la bibliothèque [Material 3](https://m3.material.io/) de Google comme base, avec un thème sombre personnalisé.

- **Material 3 :** le thème de base et les boutons, dont le bouton « + ».
- **Personnalisé :** les couleurs, les cartes, les étiquettes, les champs de saisie et les icônes.

## Cahier des charges

Le [cahier des charges](docs/Cahier_des_charges_ReviPlan_XTI305.docx) (document Word) présente le problème résolu, le public visé, les fonctionnalités, les écrans et les données de l'application.

## Organisation des fichiers

### Code Java

Dossier `app/src/main/java/com/example/reviplan/`

| Fichier                | Rôle                                                                                                                                   |
| ---------------------- | -------------------------------------------------------------------------------------------------------------------------------------- |
| `MainActivity.java`    | Écran principal : affiche la matière favorite et la liste des révisions, et ouvre les deux autres écrans.                              |
| `DetailPage.java`      | Écran de détail : affiche la révision choisie, permet de définir sa matière comme favorite et de supprimer la révision.                                          |
| `NewRevision.java`     | Formulaire d'ajout : ouvre le calendrier, vérifie les champs et enregistre la révision. Chaque ligne des notes devient un point clé.   |
| `Revision.java`        | Représente une révision. Met en forme les dates et transforme les notes en points clés.                                                |
| `RevisionStore.java`   | Lit, enregistre et supprime les révisions (en JSON) et la matière favorite dans les `SharedPreferences`. Crée aussi les révisions d'exemple. |
| `RevisionAdapter.java` | Crée et remplit les cartes de la liste (`RecyclerView`) de l'écran principal.                                                          |

### Mises en page

Dossier `app/src/main/res/layout/`

| Fichier                     | Rôle                                         |
| --------------------------- | -------------------------------------------- |
| `activity_main.xml`         | Écran principal                              |
| `activity_detail_page.xml`  | Écran de détail                              |
| `activity_new_revision.xml` | Formulaire d'ajout                           |
| `item_revision.xml`         | Une carte de la liste des révisions          |
| `item_point.xml`            | Un point clé numéroté dans l'écran de détail |

### Apparence et textes

Dossier `app/src/main/res/`

| Fichier                                          | Rôle                                                    |
| ------------------------------------------------ | ------------------------------------------------------- |
| `values/colors.xml`                              | Couleurs de l'application                               |
| `values/strings.xml`                             | Tous les textes, y compris les révisions d'exemple |
| `values/styles.xml`                              | Styles partagés : titres, champs, étiquettes et boutons |
| `values/themes.xml` et `values-night/themes.xml` | Thème de l'application, toujours sombre                 |
| `drawable/bg_*.xml`                              | Fonds arrondis des cartes, champs et boutons            |
| `drawable/ic_*.xml`                              | Icônes                                                  |
| `drawable/separateur.xml`                        | Ligne entre deux points clés                            |

### Configuration

| Fichier                            | Rôle                                                           |
| ---------------------------------- | -------------------------------------------------------------- |
| `app/src/main/AndroidManifest.xml` | Déclare les trois écrans et celui qui s'ouvre au lancement     |
| `app/build.gradle.kts`             | Versions d'Android prises en charge et bibliothèques utilisées |
| `gradle/libs.versions.toml`        | Numéros de version des bibliothèques                           |

### Tests

| Fichier                                          | Rôle                                                                                                    |
| ------------------------------------------------ | ------------------------------------------------------------------------------------------------------- |
| `app/src/test/.../RevisionTest.java`             | Vérifie le format des dates et le découpage des notes. S'exécute sur l'ordinateur.                      |
| `app/src/androidTest/.../RevisionStoreTest.java` | Vérifie l'enregistrement, la relecture, le tri et la suppression des révisions. Nécessite un émulateur ou un téléphone. |

Pour lancer les tests dans Android Studio : clic droit sur le fichier, puis **Run**.
