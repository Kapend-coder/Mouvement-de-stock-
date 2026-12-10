# GUIDE OFFICIEL D'INSTALLATION — APK ANDROID & EXE WINDOWS
### MOUVEMENT DE STOCK BOUTIQUE PRO — Édition Lubumbashi
**Concepteur : KAPEND A KALEND Arsène**

---

## 1. EXPLICATION DE L'ERREUR « PROBLÈME D'ANALYSE » SUR ANDROID

Si Android affiche le message **« Problème lors de l'analyse du package »** :
- **Cause :** Le système d'exploitation Android exige qu'un fichier `.apk` contienne du bytecode Dalvik binaire (`classes.dex`), un manifeste XML binaire et une **signature cryptographique officielle (v2/v3 signing)**. Un simple fichier renommé ou empaqueté sans le SDK Android officiel est automatiquement rejeté par la sécurité d'Android.
- **Solution garantie ci-dessous :** Deux méthodes officielles pour installer l'application sur votre téléphone sans la moindre erreur.

---

## 2. MÉTHODE 1 (LA PLUS SIMPLE & RECOMMANDÉE) : INSTALLATION EN 1 CLIC SUR TÉLÉPHONE (WebAPK)

Cette méthode utilise le service officiel **Google WebAPK** intégré à Android :

1. Ouvrez l'application sur votre téléphone Android dans **Google Chrome**, **Edge** ou **Samsung Internet**.
2. Cliquez sur les **3 petits points** du menu (en haut à droite de l'écran).
3. Cliquez sur **« Installer l'application »** (ou *« Ajouter à l'écran d'accueil »*).
4. Cliquez sur **« Installer »**.
5. **Résultat :** Android et Google créent et installent automatiquement le **vrai APK natif** sur votre téléphone. L'icône bleue et orange de la boutique apparaît dans votre liste d'applications et fonctionne **100% hors-ligne**.

---

## 3. MÉTHODE 2 : COMPILER UN FICHIER APK NATIF AVEC CAPACITOR / ANDROID STUDIO

Si vous avez téléchargé le code source via le bouton **« Download as files Zip »** de Google AI Studio :

1. Décompressez le fichier ZIP sur votre ordinateur.
2. Ouvrez un terminal dans le dossier et tapez :
   ```bash
   npm install
   npm run build
   ```
3. Installez Capacitor pour générer le projet Android natif :
   ```bash
   npm install @capacitor/core @capacitor/cli @capacitor/android
   npx cap init "Stock Pro Lubumbashi" "com.arsene.stockboutiquepro" --web-dir=dist
   npx cap add android
   npx cap copy android
   ```
4. Ouvrez le projet dans Android Studio :
   ```bash
   npx cap open android
   ```
5. Dans Android Studio, cliquez sur **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Vous obtenez votre fichier **`app-debug.apk`** ou **`app-release.apk`** 100% compilé et installable sur n'importe quel smartphone Android !

---

## 4. INSTALLATION & UTILISATION SUR ORDINATEUR WINDOWS (.EXE)

### Option A : Lancer directement sans installation
1. Après avoir extrait le ZIP, ouvrez le fichier `dist/index.html` avec **Google Chrome** ou **Microsoft Edge**.
2. L'application tourne immédiatement à 100% en local et hors-ligne.

### Option B : Lancer avec Electron (Fenêtre native de bureau)
1. Dans le dossier décompressé :
   ```bash
   npm install
   npm run electron
   ```

### Option C : Générer l'installeur exécutable Windows (.exe)
1. Pour créer l'installeur officiel Windows avec Electron Builder :
   ```bash
   npm install --save-dev electron-builder electron
   npm run dist:win
   ```
2. Le fichier d'installation exécutable sera généré dans le dossier `release/`.

---

## 5. CARACTÉRISTIQUES DE L'APPLICATION
- **100% Hors-ligne :** Aucune connexion Internet requise, zéro dépendance cloud.
- **Stockage Local :** Données sauvegardées en toute sécurité dans le LocalStorage de l'appareil.
- **Base vierge au départ :** Démarrage avec 0 CODE, 0 FC, 0 $.
- **Taux du jour modifiable :** 1$ = 2270 FC par défaut.
- **Export PDF clair et net :** Génération de clôtures hebdomadaires imprimables avec fond blanc contrasté.
