<p align="center">
  <img src="docs/icon.png" width="112" alt="App-Symbol von DJVU → PDF">
</p>

<h1 align="center">DJVU → PDF</h1>

<p align="center">
  <b>Wandelt DjVu-Dokumente auf dem Android-Handy in durchsuchbare PDF-Dateien um – komplett offline.</b><br>
  Stapelumwandlung · Textebene und Lesezeichen · Arbeitet im Hintergrund · 11 Sprachen
</p>

<p align="center">
  <a href="LICENSE"><img alt="Lizenz: GPL-2.0-or-later" src="https://img.shields.io/badge/License-GPL--2.0--or--later-blue"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 3.0" src="https://img.shields.io/badge/Version-3.0-success"></a>
  <img alt="Keine Internetberechtigung" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <b>Deutsch</b> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

**DJVU → PDF** wandelt DjVu-Bücher und -Scans direkt auf dem Android-Gerät in normale PDF-Dateien um. Die scharfe Schwarzweiß-Textebene bleibt in voller Auflösung erhalten, eine vorhandene OCR-Textebene wird als durchsuchbarer Text übernommen und das DjVu-Inhaltsverzeichnis wird zu PDF-Lesezeichen. Die App hat keine Internetberechtigung – deine Dokumente verlassen das Gerät nicht.

**Download:** Die APK liegt auf der [Releases-Seite](../../releases/latest). Benötigt Android 10 oder neuer.

| Erster Start | Umwandlung | Fertig | Einstellungen |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/first-start.png" width="200" alt="Sprachwahl beim ersten Start"> | <img src="docs/screenshots/de/1_converting.png" width="200" alt="Umwandlung läuft"> | <img src="docs/screenshots/de/2_done.png" width="200" alt="Umwandlung abgeschlossen"> | <img src="docs/screenshots/de/3_settings.png" width="200" alt="Einstellungsfenster"> |

## Funktionen

- **Dateien nach Wahl:** eine Datei, mehrere Dateien, ein ganzer Ordner (alle `.djvu`- und `.djv`-Dateien darin) oder eine Markdown-Liste mit relativen Pfaden.
- **Originalgetreue Seiten:** Seitengröße (aus Pixelmaß und dpi), Reihenfolge und Drehung bleiben erhalten. Die Schwarzweiß-Textmaske wird verlustfrei in voller Auflösung gespeichert (CCITT G4); Hintergründe und Farben werden als JPEG in DjVu-Auflösung gespeichert (höchstens 300 dpi).
- **Durchsuchbarer Text und Lesezeichen:** Eine vorhandene OCR-Textebene wird zu unsichtbarem, markierbarem PDF-Text; das DjVu-Inhaltsverzeichnis wird zu PDF-Lesezeichen.
- **Indirekte Dokumente:** DjVu-Dokumente aus mehreren Dateien werden unterstützt; die App kopiert nur die benötigten Begleitdateien.
- **Beschädigte Dateien:** Unlesbare Seiten werden durch Hinweisseiten ersetzt, sodass die Seitennummern stimmen. Die Warteschlange zeigt die betroffenen Seiten an.
- **Sicheres Speichern:** Jede PDF landet neben ihrer Quelldatei oder in einem Ordner deiner Wahl. Vorhandene Dateien werden nie überschrieben (`Name (2).pdf`).
- **Fortschritt auf einen Blick:** Prozent, vergangene Zeit und geschätzte Restzeit; der Prozentwert erscheint auch in der Benachrichtigung.
- **Hintergrundarbeit:** Die Umwandlung läuft als Vordergrunddienst weiter, auch bei ausgeschaltetem Bildschirm oder in einer anderen App (innerhalb der 6-Stunden-Grenze von Android für diese Art Dienst).
- **Abschlussmeldung:** Läuft die App beim Ende einer Umwandlung im Hintergrund, zeigt eine Benachrichtigung, wie viele PDFs erstellt wurden und wie viele Dateien fehlgeschlagen sind.
- **Knöpfe zum Zurücksetzen und Beenden**, **11 Oberflächensprachen** (Englisch, Deutsch, Chinesisch, Hindi, Spanisch, Französisch, Arabisch, Bengali, Portugiesisch, Russisch, Urdu) und ein **Debug-Protokoll** zur Fehlersuche.

## Bedienung

1. Beim ersten Start die Sprache wählen. Sie lässt sich später unter ⋮ → **Einstellungen** ändern.
2. DjVu-Dateien über **Einzeldatei**, **Mehrere markieren**, **Ganzer Ordner** oder **Markdown-Liste** hinzufügen.
3. Optional: Unter **Ausgabeordner → Ordner wählen** einen festen Ordner für alle PDFs festlegen. Standardmäßig landet jede PDF im Ordner ihrer Quelldatei; Android fragt dafür eventuell einmal nach dem Zugriff auf diesen Ordner.
4. **In PDF konvertieren** antippen. Eine fertige Datei in der Warteschlange antippen, um die PDF zu öffnen; **Alle anzeigen** zeigt die ganze Warteschlange.
5. **Auftrag stoppen** behält fertige PDFs; der nächste Start bearbeitet die übrigen und fehlgeschlagenen Dateien. **Zurücksetzen** fragt nach und leert dann Warteschlange, Ausgabeordner und alle erteilten Ordnerfreigaben; **Beenden** schließt die App.

## Markdown-Liste

Einen Dateinamen oder relativen Link pro Zeile einfügen (oder eine `.md`-Datei öffnen) und danach den Basisordner wählen. Bei Links zählt das Linkziel; nicht abgehakte Aufgaben werden übersprungen.

```markdown
- Bericht.djvu
- [Atlas](Scans/Atlas%202024.djvu)
- [x] Anhang.djv
- [ ] Bereits erledigt.djvu
```

Dieses Beispiel fügt `Bericht.djvu`, `Scans/Atlas 2024.djvu` und `Anhang.djv` hinzu. Nicht gefundene Dateien zeigt die App an.

## Debug-Protokoll

Jede Sitzung schreibt eine eigene Textdatei. Das Protokoll ist in den ersten 24 Stunden nach der Installation aktiv, danach nur in der ersten Minute nach jedem App-Start. Unter ⋮ → **Einstellungen** lässt es sich sofort für die laufende Sitzung einschalten, die Dauer in Minuten festlegen oder dauerhaft aktivieren. Unter ⋮ → **Debug-Protokolle** lassen sich die Dateien ansehen und mit **TXT exportieren** speichern. Ein Protokoll enthält Dateinamen, Dokument-URIs, Seitengrößen, Laufzeiten und Fehlerdetails und bleibt auf dem Gerät, solange du es nicht exportierst. Protokolle, die älter als 30 Tage sind, werden automatisch gelöscht; **Alle löschen** entfernt sie jederzeit.

## Datenschutz

Die App verlangt keine Internetberechtigung und enthält weder Werbung noch Statistik oder Tracking. Sie liest und schreibt nur die Dateien und Ordner, die du in der Android-Dateiauswahl auswählst.

## Einschränkungen

- Formulare, Hyperlinks und Anmerkungen werden nicht übernommen.
- Eine PDF ist meist 2- bis 4-mal so groß wie die DjVu-Datei.
- Jede Quelldatei bzw. Komponente darf höchstens 2.147.483.647 Byte groß sein (Grenze der Dateischnittstelle von DjVuLibre).
- Die Dateidialoge von Android folgen der Systemsprache.

## Aus dem Quellcode bauen

Voraussetzungen: JDK 17 oder neuer, Android SDK 35 (Build Tools 35.0.0), NDK 27.2.12479018 und CMake 3.22.1. Der Gradle-Wrapper (8.11.1) ist enthalten. `ANDROID_HOME` setzen oder `sdk.dir=…` in `local.properties` eintragen.

```sh
./gradlew assembleGithubDebug                                  # Debug-APK
./gradlew assembleGithubRelease                                # Release-APK (signiert, wenn ein Schlüssel eingerichtet ist)
./gradlew testGithubReleaseUnitTest                            # Unit-Tests (Robolectric)
./gradlew testGithubReleaseUnitTest -PreadmeScreenshots=true   # erzeugt die README-Bildschirmfotos in build/screenshots
```

Zum Signieren von Release-Builds `signing/github.properties` mit `storeFile`, `storePassword`, `keyAlias` und `keyPassword` anlegen oder die Umgebungsvariablen `FOLIO_KEYSTORE`, `FOLIO_STORE_PASS` und `FOLIO_KEY_ALIAS` setzen. Antwortet Maven Central bei den Tests mit „429 Too Many Requests“, hilft `ROBOLECTRIC_REPO=https://maven-central.storage-download.googleapis.com/maven2/`.

Der Konverter lässt sich auch als Kommandozeilenprogramm für Linux und macOS bauen (C++17-Compiler, CMake und zlib nötig):

```sh
cmake -S tools/desktop -B build-desktop -G Ninja -DCMAKE_BUILD_TYPE=Release
ninja -C build-desktop
./build-desktop/folio-cli input.djvu output.pdf
```

## APK prüfen

Release-APKs sind mit einem Zertifikat mit diesem SHA-256-Fingerabdruck signiert:

`15:B7:99:F7:73:CF:18:E8:69:12:C9:7A:58:76:B1:0C:71:0E:02:B4:2E:9B:5E:68:B7:79:1E:25:96:86:A2:A4`

Prüfen lässt sich das mit:

```sh
apksigner verify --print-certs DJVU-to-PDF-converter-v3.0.apk
```

## Projektaufbau

- `app/src/main/java/de/folio/djvupdf/` – Oberfläche, Hintergrunddienst, Dateizugriff, Debug-Protokoll
- `app/src/main/cpp/` – Konverter: `converter.cpp` (DjVu-Ebenen → PDF), `g4.cpp` (CCITT-G4-Encoder), `jpegenc.cpp`, `pdfwriter.cpp`, `bridge.cpp` (JNI)
- `app/src/main/cpp/libdjvu/` – DjVuLibre 3.5.30.1 (unverändert); `app/src/main/cpp/jpeg/` – IJG libjpeg 9f
- `tools/` – Generatoren für `g4tables.h` und `glyphless_font.h`; `tools/desktop/` – Kommandozeilenfassung des Konverters
- `app/src/test/` – Robolectric-Tests und Bildschirmfoto-Erzeugung; `app/src/androidTest/` – Umwandlungstest mit kleinen synthetischen DjVu-Dateien

## Lizenz

Die App ist freie Software unter der **GNU General Public License, Version 2 oder (nach deiner Wahl) jeder späteren Version** – siehe [LICENSE](LICENSE). Enthalten sind:

- [DjVuLibre](https://djvu.sourceforge.net/) 3.5.30.1, unverändert, GPL-2.0-or-later (Hinweise in `app/src/main/assets/licenses/COPYRIGHT`).
- Die JPEG-Bibliothek der [Independent JPEG Group](https://www.ijg.org/), Version 9f. Diese Software basiert teilweise auf der Arbeit der Independent JPEG Group.

Die Lizenztexte liegen auch in der App (`assets/licenses`).
