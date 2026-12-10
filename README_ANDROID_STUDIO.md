# 📱 PROJET ANDROID NATIVE — GESTION DE STOCK & CAISSE PRO
### Développé par Arsène KAPEND A KALEND • Édition Lubumbashi

---

## 1. TECHNOLOGIES UTILISÉES
- **Langage :** 100% Kotlin
- **Interface Utilisateur :** Jetpack Compose & Material Design 3
- **Base de Données Locale :** Room Database / SQLite (100% Offline)
- **Persistance du Taux :** Android DataStore Preferences
- **Architecture :** MVVM (Model - View - ViewModel) + StateFlow & Coroutines
- **Export PDF :** Android native `PdfDocument` API
- **Partage WhatsApp :** Android native `Intent(ACTION_SEND)`

---

## 2. STRUCTURE DU CODE SOURCE NATIVE (`android/`)
```
android/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/arsene/stockcaisse/
│       │   ├── MainActivity.kt
│       │   ├── StockCaisseApp.kt
│       │   ├── data/
│       │   │   ├── model/ (Article.kt, Sale.kt)
│       │   │   ├── local/ (AppDatabase.kt, StockDao.kt)
│       │   │   ├── repository/ (StockRepository.kt)
│       │   │   └── preferences/ (SettingsDataStore.kt)
│       │   ├── ui/
│       │   │   ├── theme/ (Color.kt, Theme.kt)
│       │   │   ├── navigation/ (Navigation.kt - 4 onglets)
│       │   │   ├── screens/
│       │   │   │   ├── DashboardScreen.kt
│       │   │   │   ├── AddEntryScreen.kt
│       │   │   │   ├── ClotureScreen.kt
│       │   │   │   └── AboutScreen.kt
│       │   │   └── viewmodel/ (StockViewModel.kt)
│       │   └── utils/
│       │       ├── PdfGenerator.kt (Génération PDF A4)
│       │       └── WhatsAppSharer.kt (Partage Intent WhatsApp)
│       └── res/ (strings.xml, themes.xml, file_paths.xml)
├── build.gradle.kts
└── settings.gradle.kts
```

---

## 3. COMMENT OUVRIR ET COMPILER DANS ANDROID STUDIO

1. Téléchargez le projet via **« Download as files Zip »** sur Google AI Studio.
2. Décompressez l'archive ZIP sur votre ordinateur.
3. Lancez **Android Studio**.
4. Cliquez sur **Open** et sélectionnez le dossier **`android/`**.
5. Android Studio synchronise automatiquement Gradle et télécharge les dépendances Room, Compose et Material 3.
6. Connectez votre téléphone Android via câble USB (avec débogage USB activé) ou lancez un émulateur.
7. Cliquez sur le bouton vert **Run (▶)** pour installer directement l'application sur votre téléphone.
8. Pour générer le fichier APK final : Allez dans le menu **Build > Build Bundle(s) / APK(s) > Build APK(s)**. Le fichier APK sera disponible dans `android/app/build/outputs/apk/debug/app-debug.apk`.
