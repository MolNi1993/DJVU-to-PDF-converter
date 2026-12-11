<p align="center">
  <img src="docs/icon.png" width="112" alt="DJVU → PDF app icon">
</p>

<h1 align="center">DJVU → PDF</h1>

<p align="center">
  <b>Convert DjVu documents into searchable PDF files on your Android phone – completely offline.</b><br>
  Batch conversion · Text layer &amp; bookmarks · Runs in the background · 11 languages
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: GPL-2.0-or-later" src="https://img.shields.io/badge/License-GPL--2.0--or--later-blue"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 3.0" src="https://img.shields.io/badge/Version-3.0-success"></a>
  <img alt="No internet permission" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <b>English</b> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

**DJVU → PDF** turns DjVu books and scans into standard PDF files directly on your Android device. It keeps the sharp black-and-white text layer at full resolution, carries an existing OCR text layer over as searchable text and turns the DjVu table of contents into PDF bookmarks. The app has no internet permission – your documents never leave the device.

**Download:** the APK is on the [Releases page](../../releases/latest). Requires Android 10 or later.

| First start | Converting | Finished | Settings |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/first-start.png" width="200" alt="Language selection on first start"> | <img src="docs/screenshots/en/1_converting.png" width="200" alt="Conversion in progress"> | <img src="docs/screenshots/en/2_done.png" width="200" alt="Conversion finished"> | <img src="docs/screenshots/en/3_settings.png" width="200" alt="Settings dialog"> |

## Features

- **Choose files your way:** a single file, several files, a whole folder (all `.djvu` and `.djv` files in it) or a Markdown list of relative paths.
- **Faithful pages:** page size (from pixel size and dpi), page order and rotation are kept. The black-and-white text mask is stored losslessly at full resolution (CCITT G4); backgrounds and colours are stored as JPEG at the DjVu resolution (up to 300 dpi).
- **Searchable text and bookmarks:** an existing OCR text layer becomes invisible, selectable PDF text; the DjVu outline becomes PDF bookmarks.
- **Indirect documents:** multi-file DjVu documents are supported; the app copies only the component files it needs.
- **Damaged files:** unreadable pages are replaced by notice pages, so the page numbers stay correct. The queue shows which pages were affected.
- **Safe output:** each PDF is saved next to its source file or in a folder of your choice. Existing files are never overwritten (`name (2).pdf`).
- **Progress at a glance:** percentage, elapsed time and estimated remaining time; the percentage is also shown in the notification.
- **Background work:** the conversion continues as a foreground service when the screen is off or you switch apps (within Android's 6-hour limit for this kind of service).
- **Result notification:** if the app is in the background when a conversion ends, a notification shows how many PDFs were created and how many files failed.
- **Reset and Exit buttons**, **11 interface languages** (English, German, Chinese, Hindi, Spanish, French, Arabic, Bengali, Portuguese, Russian, Urdu) and a **debug log** for troubleshooting.

## How to use

1. On first start, choose your language. You can change it later under ⋮ → **Settings**.
2. Add DjVu files with **Single file**, **Select multiple**, **Entire folder** or **Markdown list**.
3. Optional: under **Output folder → Choose folder**, set a fixed folder for all PDFs. By default each PDF is saved in its source folder; Android may ask you once to grant access to that folder.
4. Tap **Convert to PDF**. Tap a finished file in the queue to open its PDF; **Show all** lists the whole queue.
5. **Stop conversion** keeps the finished PDFs; the next start processes the remaining and failed files. **Reset inputs** asks first and then clears the queue, the output folder and all granted folder access; **Exit** closes the app.

## Markdown list

Paste one file name or relative link per line (or open a `.md` file), then choose the base folder. For links, the link target counts; unchecked task items are skipped.

```markdown
- Report.djvu
- [Atlas](Scans/Atlas%202024.djvu)
- [x] Appendix.djv
- [ ] Already done.djvu
```

This adds `Report.djvu`, `Scans/Atlas 2024.djvu` and `Appendix.djv`. Files that cannot be found are listed.

## Debug log

Each session writes its own text file. Logging is active for the first 24 hours after installation, afterwards only during the first minute after each app start. Under ⋮ → **Settings** you can enable it immediately for the current session, set the duration in minutes or log permanently. Under ⋮ → **Debug logs** you can view the files and save them with **Export TXT**. A log contains file names, document URIs, page sizes, timings and error details and stays on the device unless you export it. Logs older than 30 days are deleted automatically, and **Delete all** removes them at any time.

## Privacy

The app requests no internet permission and contains no ads, analytics or tracking. It reads and writes only the files and folders you select in Android's file picker.

## Limitations

- Forms, hyperlinks and annotations are not transferred.
- A PDF is usually 2–4 times as large as the DjVu file.
- Each source file or component may be at most 2,147,483,647 bytes (limit of the DjVuLibre file interface).
- Android's own file dialogs follow the system language.

## Building from source

Requirements: JDK 17 or newer, Android SDK 35 (Build Tools 35.0.0), NDK 27.2.12479018 and CMake 3.22.1. The Gradle wrapper (8.11.1) is included. Set `ANDROID_HOME` or write `sdk.dir=…` into `local.properties`.

```sh
./gradlew assembleGithubDebug                                  # debug APK
./gradlew assembleGithubRelease                                # release APK (signed if a key is configured)
./gradlew testGithubReleaseUnitTest                            # unit tests (Robolectric)
./gradlew testGithubReleaseUnitTest -PreadmeScreenshots=true   # renders the README screenshots into build/screenshots
```

To sign release builds, create `signing/github.properties` with `storeFile`, `storePassword`, `keyAlias` and `keyPassword`, or set the environment variables `FOLIO_KEYSTORE`, `FOLIO_STORE_PASS` and `FOLIO_KEY_ALIAS`. If Maven Central answers “429 Too Many Requests” during the tests, set `ROBOLECTRIC_REPO=https://maven-central.storage-download.googleapis.com/maven2/`.

The conversion core can also be built as a command-line program for Linux and macOS (needs a C++17 compiler, CMake and zlib):

```sh
cmake -S tools/desktop -B build-desktop -G Ninja -DCMAKE_BUILD_TYPE=Release
ninja -C build-desktop
./build-desktop/folio-cli input.djvu output.pdf
```

## Verifying the APK

Release APKs are signed with a certificate with this SHA-256 fingerprint:

`15:B7:99:F7:73:CF:18:E8:69:12:C9:7A:58:76:B1:0C:71:0E:02:B4:2E:9B:5E:68:B7:79:1E:25:96:86:A2:A4`

You can check it with:

```sh
apksigner verify --print-certs DJVU-to-PDF-converter-v3.0.apk
```

## Project structure

- `app/src/main/java/de/folio/djvupdf/` – user interface, background service, file access, debug log
- `app/src/main/cpp/` – conversion core: `converter.cpp` (DjVu layers → PDF), `g4.cpp` (CCITT G4 encoder), `jpegenc.cpp`, `pdfwriter.cpp`, `bridge.cpp` (JNI)
- `app/src/main/cpp/libdjvu/` – DjVuLibre 3.5.30.1 (unmodified); `app/src/main/cpp/jpeg/` – IJG libjpeg 9f
- `tools/` – generators for `g4tables.h` and `glyphless_font.h`; `tools/desktop/` – command-line build of the converter
- `app/src/test/` – Robolectric tests and the screenshot renderer; `app/src/androidTest/` – conversion probe with small synthetic DjVu samples

## License

This app is free software under the **GNU General Public License, version 2 or (at your option) any later version** – see [LICENSE](LICENSE). It includes:

- [DjVuLibre](https://djvu.sourceforge.net/) 3.5.30.1, unmodified, GPL-2.0-or-later (notices in `app/src/main/assets/licenses/COPYRIGHT`).
- The JPEG library of the [Independent JPEG Group](https://www.ijg.org/), version 9f. This software is based in part on the work of the Independent JPEG Group.

The licence texts are also included in the app (`assets/licenses`).
