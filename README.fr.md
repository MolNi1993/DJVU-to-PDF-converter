<p align="center">
  <img src="docs/icon.png" width="112" alt="Icône de l’application DJVU → PDF">
</p>

<h1 align="center">DJVU → PDF</h1>

<p align="center">
  <b>Convertissez des documents DjVu en PDF consultables sur votre téléphone Android – entièrement hors ligne.</b><br>
  Conversion par lots · Couche texte et signets · Travail en arrière-plan · 11 langues
</p>

<p align="center">
  <a href="LICENSE"><img alt="Licence : GPL-2.0-or-later" src="https://img.shields.io/badge/License-GPL--2.0--or--later-blue"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 3.0" src="https://img.shields.io/badge/Version-3.0-success"></a>
  <img alt="Aucune autorisation Internet" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <b>Français</b> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

**DJVU → PDF** transforme livres et numérisations DjVu en fichiers PDF standard, directement sur votre appareil Android. L’application conserve la couche de texte noir et blanc en pleine résolution, reprend une couche OCR existante sous forme de texte consultable et convertit la table des matières DjVu en signets PDF. Elle ne demande aucune autorisation Internet : vos documents ne quittent jamais l’appareil.

**Téléchargement :** l’APK se trouve sur la [page des versions](../../releases/latest). Android 10 ou plus récent est requis.

| Premier démarrage | Conversion | Terminé | Réglages |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/first-start.png" width="200" alt="Choix de la langue au premier démarrage"> | <img src="docs/screenshots/fr/1_converting.png" width="200" alt="Conversion en cours"> | <img src="docs/screenshots/fr/2_done.png" width="200" alt="Conversion terminée"> | <img src="docs/screenshots/fr/3_settings.png" width="200" alt="Fenêtre des réglages"> |

## Fonctionnalités

- **Sélection au choix :** un fichier, plusieurs fichiers, un dossier entier (tous les fichiers `.djvu` et `.djv` qu’il contient) ou une liste Markdown de chemins relatifs.
- **Pages fidèles :** le format (calculé à partir des pixels et des dpi), l’ordre et la rotation des pages sont conservés. Le masque de texte noir et blanc est enregistré sans perte en pleine résolution (CCITT G4) ; les arrière-plans et les couleurs sont enregistrés en JPEG à la résolution du DjVu (300 dpi au maximum).
- **Texte consultable et signets :** une couche OCR existante devient du texte PDF invisible et sélectionnable ; la table des matières DjVu devient des signets PDF.
- **Documents indirects :** les documents DjVu en plusieurs fichiers sont pris en charge ; seuls les fichiers nécessaires sont copiés.
- **Fichiers endommagés :** les pages illisibles sont remplacées par des pages d’avertissement, si bien que la numérotation reste correcte. La file d’attente indique les pages concernées.
- **Enregistrement sûr :** chaque PDF est enregistré à côté de son fichier source ou dans un dossier de votre choix. Aucun fichier existant n’est écrasé (`nom (2).pdf`).
- **Progression en un coup d’œil :** pourcentage, temps écoulé et temps restant estimé ; le pourcentage s’affiche aussi dans la notification.
- **Travail en arrière-plan :** la conversion se poursuit en tant que service de premier plan, écran éteint ou dans une autre application (dans la limite de 6 heures fixée par Android pour ce type de service).
- **Notification de fin :** si l’application est en arrière-plan à la fin d’une conversion, une notification indique le nombre de PDF créés et de fichiers en échec.
- **Boutons Réinitialiser et Quitter**, **11 langues d’interface** (anglais, allemand, chinois, hindi, espagnol, français, arabe, bengali, portugais, russe, ourdou) et un **journal de débogage** pour le diagnostic.

## Utilisation

1. Au premier démarrage, choisissez votre langue. Vous pourrez la modifier plus tard via ⋮ → **Réglages**.
2. Ajoutez des fichiers DjVu avec **Un fichier**, **Sélection multiple**, **Dossier entier** ou **Liste Markdown**.
3. Facultatif : sous **Dossier de sortie → Choisir un dossier**, définissez un dossier fixe pour tous les PDF. Par défaut, chaque PDF est enregistré dans le dossier de son fichier source ; Android peut vous demander une fois l’accès à ce dossier.
4. Touchez **Convertir en PDF**. Touchez un fichier terminé dans la file d’attente pour ouvrir son PDF ; **Tout afficher** montre la file complète.
5. **Arrêter la conversion** conserve les PDF terminés ; le démarrage suivant traite les fichiers restants et ceux en échec. **Réinitialiser** demande confirmation, puis vide la file d’attente, le dossier de sortie et toutes les autorisations de dossiers ; **Quitter** ferme l’application.

## Liste Markdown

Collez un nom de fichier ou un lien relatif par ligne (ou ouvrez un fichier `.md`), puis choisissez le dossier de base. Pour un lien, c’est la cible qui compte ; les tâches non cochées sont ignorées.

```markdown
- Rapport.djvu
- [Atlas](Scans/Atlas%202024.djvu)
- [x] Annexe.djv
- [ ] Déjà fait.djvu
```

Cet exemple ajoute `Rapport.djvu`, `Scans/Atlas 2024.djvu` et `Annexe.djv`. Les fichiers introuvables sont affichés.

## Journal de débogage

Chaque session écrit son propre fichier texte. La journalisation est active pendant les 24 premières heures après l’installation, puis seulement pendant la première minute après chaque démarrage. Via ⋮ → **Réglages**, vous pouvez l’activer immédiatement pour la session en cours, fixer la durée en minutes ou journaliser en permanence. Via ⋮ → **Journaux de débogage**, vous pouvez consulter les fichiers et les enregistrer avec **Exporter en TXT**. Un journal contient des noms de fichiers, des URI de documents, des formats de page, des durées et des détails d’erreur ; il reste sur l’appareil tant que vous ne l’exportez pas. Les journaux de plus de 30 jours sont supprimés automatiquement ; **Tout supprimer** les efface à tout moment.

## Confidentialité

L’application ne demande aucune autorisation Internet et ne contient ni publicité, ni statistiques, ni pistage. Elle ne lit et n’écrit que les fichiers et dossiers que vous sélectionnez dans le sélecteur de fichiers d’Android.

## Limites

- Les formulaires, liens hypertexte et annotations ne sont pas repris.
- Un PDF est en général 2 à 4 fois plus volumineux que le fichier DjVu.
- Chaque fichier source ou composant peut faire au maximum 2 147 483 647 octets (limite de l’interface de fichiers de DjVuLibre).
- Les boîtes de dialogue de fichiers d’Android suivent la langue du système.

## Compiler depuis les sources

Prérequis : JDK 17 ou plus récent, Android SDK 35 (Build Tools 35.0.0), NDK 27.2.12479018 et CMake 3.22.1. Le wrapper Gradle (8.11.1) est fourni. Définissez `ANDROID_HOME` ou écrivez `sdk.dir=…` dans `local.properties`.

```sh
./gradlew assembleGithubDebug                                  # APK de débogage
./gradlew assembleGithubRelease                                # APK de version (signé si une clé est configurée)
./gradlew testGithubReleaseUnitTest                            # tests unitaires (Robolectric)
./gradlew testGithubReleaseUnitTest -PreadmeScreenshots=true   # génère les captures d’écran du README dans build/screenshots
```

Pour signer les versions, créez `signing/github.properties` avec `storeFile`, `storePassword`, `keyAlias` et `keyPassword`, ou définissez les variables d’environnement `FOLIO_KEYSTORE`, `FOLIO_STORE_PASS` et `FOLIO_KEY_ALIAS`. Si Maven Central répond « 429 Too Many Requests » pendant les tests, définissez `ROBOLECTRIC_REPO=https://maven-central.storage-download.googleapis.com/maven2/`.

Le moteur de conversion peut aussi être compilé en programme en ligne de commande pour Linux et macOS (compilateur C++17, CMake et zlib nécessaires) :

```sh
cmake -S tools/desktop -B build-desktop -G Ninja -DCMAKE_BUILD_TYPE=Release
ninja -C build-desktop
./build-desktop/folio-cli input.djvu output.pdf
```

## Vérifier l’APK

Les APK de version sont signés avec un certificat dont l’empreinte SHA-256 est :

`15:B7:99:F7:73:CF:18:E8:69:12:C9:7A:58:76:B1:0C:71:0E:02:B4:2E:9B:5E:68:B7:79:1E:25:96:86:A2:A4`

Vous pouvez le vérifier avec :

```sh
apksigner verify --print-certs DJVU-to-PDF-converter-v3.0.apk
```

## Structure du projet

- `app/src/main/java/de/folio/djvupdf/` – interface, service d’arrière-plan, accès aux fichiers, journal de débogage
- `app/src/main/cpp/` – moteur de conversion : `converter.cpp` (calques DjVu → PDF), `g4.cpp` (encodeur CCITT G4), `jpegenc.cpp`, `pdfwriter.cpp`, `bridge.cpp` (JNI)
- `app/src/main/cpp/libdjvu/` – DjVuLibre 3.5.30.1 (non modifié) ; `app/src/main/cpp/jpeg/` – IJG libjpeg 9f
- `tools/` – générateurs de `g4tables.h` et `glyphless_font.h` ; `tools/desktop/` – version en ligne de commande du convertisseur
- `app/src/test/` – tests Robolectric et générateur de captures ; `app/src/androidTest/` – test de conversion avec de petits fichiers DjVu synthétiques

## Licence

Cette application est un logiciel libre sous **GNU General Public License, version 2 ou (à votre choix) toute version ultérieure** – voir [LICENSE](LICENSE). Elle inclut :

- [DjVuLibre](https://djvu.sourceforge.net/) 3.5.30.1, non modifié, GPL-2.0-or-later (mentions dans `app/src/main/assets/licenses/COPYRIGHT`).
- La bibliothèque JPEG de l’[Independent JPEG Group](https://www.ijg.org/), version 9f. Ce logiciel est basé en partie sur les travaux de l’Independent JPEG Group.

Les textes de licence sont également inclus dans l’application (`assets/licenses`).
