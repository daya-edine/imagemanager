# 🖼 Image Manager - POO Java L2 2025-2026
## Guide complet : Installation, Structure & Exécution dans IntelliJ

---

## 📋 TABLE DES MATIÈRES

1. [Prérequis](#prérequis)
2. [Ouvrir le projet dans IntelliJ](#ouvrir-dans-intellij)
3. [Structure du projet](#structure-du-projet)
4. [Architecture MVC](#architecture-mvc)
5. [Comment fonctionne chaque partie](#fonctionnement)
6. [Exécuter le projet](#exécuter)
7. [Ce que fait chaque fonctionnalité](#fonctionnalités)
8. [Points importants pour la notation](#notation)

---

## 1. Prérequis

Avant de commencer, vous devez avoir installé :

- **JDK 17 ou 21** (télécharger sur https://adoptium.net)
- **IntelliJ IDEA** (Community ou Ultimate — les deux fonctionnent)
- **Maven** (intégré dans IntelliJ, pas besoin d'installer séparément)

### Vérifier l'installation du JDK
Ouvrez un terminal et tapez :
```
java -version
```
Vous devriez voir : `openjdk 17.x.x` ou `openjdk 21.x.x`

---

## 2. Ouvrir le projet dans IntelliJ

### Étape par étape :

**Étape 1 — Ouvrir IntelliJ**
- Lancez IntelliJ IDEA
- Cliquez sur **"Open"** (ou "File > Open...")

**Étape 2 — Sélectionner le dossier**
- Naviguez jusqu'au dossier `ImageManager/`
- Sélectionnez le dossier (pas le pom.xml, le DOSSIER)
- Cliquez **"OK"**

**Étape 3 — Laisser Maven télécharger les dépendances**
- IntelliJ détecte automatiquement le `pom.xml` (Maven)
- Une barre de progression apparaît en bas → attendez qu'elle se termine
- Maven télécharge JavaFX et Jackson automatiquement depuis Internet
- ⏳ Cela peut prendre 2-5 minutes la première fois

**Étape 4 — Configurer le JDK du projet**
- Menu : `File > Project Structure` (ou Ctrl+Alt+Shift+S)
- Dans "Project" → "SDK" : sélectionnez **JDK 17** ou **JDK 21**
- Cliquez **OK**

**Étape 5 — Marquer les dossiers sources**
- Clic droit sur `src/main/java` → "Mark Directory as" → **"Sources Root"** (bleu)
- Clic droit sur `src/main/resources` → "Mark Directory as" → **"Resources Root"** (violet)

---

## 3. Exécuter le projet

### Méthode 1 : Via Maven (recommandée)

Dans IntelliJ, ouvrez le panneau **Maven** (à droite) :
```
ImageManager > Plugins > javafx > javafx:run
```
Double-cliquez sur `javafx:run` → l'application se lance !

### Méthode 2 : Créer une configuration d'exécution

1. Cliquez sur **"Add Configuration..."** (en haut à droite)
2. Cliquez **"+"** puis **"Maven"**
3. Dans "Command line" tapez : `javafx:run`
4. Cliquez **OK**
5. Appuyez sur le bouton ▶️ vert pour lancer

### Méthode 3 : Terminal IntelliJ

Ouvrez le terminal intégré (Alt+F12) et tapez :
```bash
mvn javafx:run
```

---

## 4. Structure du projet

```
ImageManager/
│
├── pom.xml                          ← Configuration Maven (dépendances)
│
└── src/main/
    ├── java/
    │   ├── module-info.java         ← Déclaration du module Java
    │   └── com/imagemanager/
    │       │
    │       ├── MainApp.java         ← Point d'entrée (lance JavaFX)
    │       │
    │       ├── model/               ← 📦 MODÈLE (données)
    │       │   ├── ImageModel.java      Image + tags + filtres
    │       │   └── ImageLibrary.java    Collection d'images
    │       │
    │       ├── filter/              ← 🎨 FILTRES
    │       │   ├── ImageFilter.java     Interface (contrat)
    │       │   ├── AbstractFilter.java  Classe abstraite (utilitaires)
    │       │   ├── GreyscaleFilter.java Noir & blanc
    │       │   ├── SepiaFilter.java     Sépia
    │       │   ├── RGBSwapFilter.java   Échange RGB → GBR
    │       │   ├── PrewittFilter.java   Détection de contours
    │       │   └── EncryptionFilter.java Chiffrement pixels
    │       │
    │       ├── transform/           ← 🔄 TRANSFORMATIONS GÉOMÉTRIQUES
    │       │   ├── ImageTransform.java  Interface
    │       │   ├── RotationTransform.java    Rotation 90°
    │       │   ├── HorizontalSymmetryTransform.java
    │       │   └── VerticalSymmetryTransform.java
    │       │
    │       ├── service/             ← ⚙️ LOGIQUE MÉTIER
    │       │   └── ImageService.java    Coordination modèle + DAO
    │       │
    │       ├── dao/                 ← 💾 ACCÈS AUX DONNÉES
    │       │   ├── LibraryMetadata.java DTOs pour Jackson
    │       │   └── MetadataDAO.java     Lecture/écriture JSON
    │       │
    │       └── controller/          ← 🖱 CONTRÔLEUR (MVC)
    │           └── MainController.java  Gère les événements UI
    │
    └── resources/
        └── com/imagemanager/fxml/
            ├── MainView.fxml        ← 🖼 VUE (interface en XML)
            └── style.css            ← 🎨 Style de l'interface
```

---

## 5. Architecture MVC

```
┌─────────────────────────────────────────────────────────┐
│                    ARCHITECTURE MVC                      │
├──────────────┬──────────────────┬───────────────────────┤
│   VUE (V)    │  CONTRÔLEUR (C)  │     MODÈLE (M)        │
│              │                  │                        │
│ MainView.fxml│ MainController   │  ImageModel            │
│ style.css    │     ↕            │  ImageLibrary          │
│              │  ImageService    │  MetadataDAO           │
│              │  (délégation)    │  LibraryMetadata       │
└──────────────┴──────────────────┴───────────────────────┘

Flux d'une action utilisateur (exemple : clic sur "Sépia") :
1. Utilisateur clique le bouton "Sépia" dans MainView.fxml
2. JavaFX appelle handleSepia() dans MainController
3. Le contrôleur crée new SepiaFilter() et appelle service.applyFilter()
4. Le service appelle filter.apply(image) → retourne une nouvelle Image
5. Le service enregistre "Sepia" dans le modèle (ImageModel.addAppliedFilter)
6. Le contrôleur affiche la nouvelle image dans l'ImageView
```

---

## 6. Hiérarchie des classes (Héritage & Interfaces)

```
ImageFilter (interface)
    └── AbstractFilter (classe abstraite)
            ├── GreyscaleFilter    → filtre noir & blanc
            ├── SepiaFilter        → filtre sépia
            ├── RGBSwapFilter      → échange RGB
            ├── PrewittFilter      → détection de contours
            └── EncryptionFilter   → chiffrement pixels

ImageTransform (interface)
    ├── RotationTransform          → rotation 90°
    ├── HorizontalSymmetryTransform → miroir gauche-droite
    └── VerticalSymmetryTransform  → miroir haut-bas
```

### Pourquoi utiliser des interfaces ?

```java
// Sans interface → code dupliqué et rigide :
public Image applySepia(SepiaFilter f) { ... }
public Image applyGrey(GreyscaleFilter f) { ... }

// Avec interface → une seule méthode, polymorphisme :
public Image applyFilter(ImageFilter filter) {
    return filter.apply(image); // Fonctionne pour TOUS les filtres !
}
```

---

## 7. Ce que fait chaque fonctionnalité

### 📂 Ouvrir une image
- FileChooser ouvre la boîte de dialogue native
- `ImageModel` charge l'image et la stocke
- `ImageLibrary` l'ajoute à la bibliothèque

### 🎨 Filtres
| Filtre | Algorithme |
|--------|-----------|
| Noir & blanc | gray = (R + G + B) / 3 |
| Sépia | Matrice de coefficients warmth |
| RGB Swap | (R,G,B) → (G,B,R) |
| Prewitt | Convolution avec noyaux Gx et Gy |

### 🔄 Transformations
| Transformation | Formule |
|---------------|---------|
| Rotation 90° | (x,y) → (H-1-y, x) |
| Symétrie H | (x,y) → (W-1-x, y) |
| Symétrie V | (x,y) → (x, H-1-y) |

### 🏷 Tags
- Ajout/suppression de tags visuels (chips cliquables)
- Recherche par tag dans la bibliothèque
- Affichage de tous les tags disponibles

### 🔒 Chiffrement
1. SHA-256(mot de passe) → seed de 32 octets
2. SecureRandom(seed) → générateur déterministe
3. Collections.shuffle(pixels, rng) → mélange reproductible
4. Même mot de passe = même mélange = déchiffrement possible

### 💾 Persistance JSON
```json
{
  "images": [
    {
      "filename": "photo.jpg",
      "tags": ["nature", "forêt"],
      "filters": ["Greyscale", "Sepia"]
    }
  ]
}
```
Jackson sérialise automatiquement les objets Java ↔ JSON.

---

## 8. Points importants pour la notation

### ✅ Ce qui est bien fait :

| Critère du sujet | Implémentation |
|-----------------|----------------|
| Paradigme MVC | MainView.fxml (V) + MainController (C) + ImageModel (M) |
| Interface FXML | MainView.fxml complet avec tous les composants |
| Contrôleurs légers | Le contrôleur délègue à ImageService |
| Héritage + Interfaces | ImageFilter → AbstractFilter → SepiaFilter, etc. |
| Filtres (4 minimum) | Greyscale, Sépia, RGB Swap, Prewitt |
| Rotation/Symétrie | RotationTransform, H/VSymmetryTransform |
| Tags + Recherche | ImageLibrary.searchByTag() avec Streams |
| Chiffrement | EncryptionFilter avec SHA-256 + SecureRandom |
| Persistance JSON | MetadataDAO + Jackson ObjectMapper |
| Plusieurs classes | 15+ classes organisées en packages |

### 💡 Amélioration possible (bonus) :

Pour la base de données H2, ajoutez dans le `pom.xml` :
```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <version>2.2.224</version>
</dependency>
```
Puis créez une classe `H2MetadataDAO` qui implémente la même interface
que `MetadataDAO`. Le patron DAO permet de switcher sans modifier le Service.

---

## 9. Dépannage courant

### ❌ "Error: JavaFX runtime components are missing"
→ Assurez-vous d'utiliser `mvn javafx:run` et non le bouton Run classique.

### ❌ "Module not found: javafx.controls"
→ Vérifiez que le `pom.xml` est bien reconnu par IntelliJ (icône Maven).
→ Clic droit sur `pom.xml` → "Add as Maven Project".

### ❌ Le FXML ne charge pas
→ Vérifiez que `src/main/resources` est marqué comme "Resources Root".

### ❌ Maven ne télécharge pas les dépendances
→ Vérifiez votre connexion Internet.
→ Ouvrez le panneau Maven → cliquez sur 🔄 "Reload All Maven Projects".
