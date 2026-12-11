<p align="center">
  <img src="docs/icon.png" width="112" alt="DJVU → PDF 应用图标">
</p>

<h1 align="center">DJVU → PDF</h1>

<p align="center">
  <b>在 Android 手机上将 DjVu 文档转换为可搜索的 PDF 文件——完全离线。</b><br>
  批量转换 · 文字层和书签 · 后台运行 · 11 种语言
</p>

<p align="center">
  <a href="LICENSE"><img alt="许可证：GPL-2.0-or-later" src="https://img.shields.io/badge/License-GPL--2.0--or--later-blue"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84">
  <a href="../../releases/latest"><img alt="版本 3.0" src="https://img.shields.io/badge/Version-3.0-success"></a>
  <img alt="无网络权限" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <a href="README.de.md">Deutsch</a> ·
  <a href="README.ru.md">Русский</a> ·
  <b>中文</b> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

**DJVU → PDF** 直接在 Android 设备上把 DjVu 图书和扫描件转换为标准 PDF 文件。清晰的黑白文字层以完整分辨率保留，已有的 OCR 文字层会作为可搜索文本保留，DjVu 目录会转换为 PDF 书签。应用没有网络权限——您的文档不会离开设备。

**下载：** APK 位于[发布页面](../../releases/latest)。需要 Android 10 或更高版本。

| 首次启动 | 正在转换 | 已完成 | 设置 |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/first-start.png" width="200" alt="首次启动时选择语言"> | <img src="docs/screenshots/zh/1_converting.png" width="200" alt="正在转换"> | <img src="docs/screenshots/zh/2_done.png" width="200" alt="转换完成"> | <img src="docs/screenshots/zh/3_settings.png" width="200" alt="设置对话框"> |

## 功能

- **灵活选择文件：** 单个文件、多个文件、整个文件夹（其中所有 `.djvu` 和 `.djv` 文件）或包含相对路径的 Markdown 列表。
- **忠实还原页面：** 保留页面尺寸（根据像素和 dpi 计算）、页面顺序和旋转。黑白文字蒙版以完整分辨率无损保存（CCITT G4）；背景和颜色以 DjVu 分辨率保存为 JPEG（最高 300 dpi）。
- **可搜索文本和书签：** 已有的 OCR 文字层成为不可见、可选择的 PDF 文本；DjVu 目录成为 PDF 书签。
- **间接文档：** 支持由多个文件组成的 DjVu 文档；应用只复制所需的组件文件。
- **损坏的文件：** 无法读取的页面会被提示页替换，因此页码保持正确。队列中会显示受影响的页面。
- **安全保存：** 每个 PDF 保存在源文件旁边或您选择的文件夹中。绝不覆盖已有文件（`名称 (2).pdf`）。
- **进度一目了然：** 百分比、已用时间和预计剩余时间；百分比也会显示在通知中。
- **后台运行：** 屏幕关闭或切换到其他应用时，转换会作为前台服务继续进行（在 Android 对此类服务的 6 小时限制内）。
- **完成通知：** 转换结束时如果应用在后台，会通过通知显示已生成的 PDF 数量和失败的文件数量。
- **重置和退出按钮**、**11 种界面语言**（英语、德语、中文、印地语、西班牙语、法语、阿拉伯语、孟加拉语、葡萄牙语、俄语、乌尔都语）以及用于排查问题的**调试日志**。

## 使用方法

1. 首次启动时选择语言。之后可在 ⋮ → **设置** 中更改。
2. 通过 **单个文件**、**多选文件**、**整个文件夹** 或 **Markdown 列表** 添加 DjVu 文件。
3. 可选：在 **输出文件夹 → 选择文件夹** 中为所有 PDF 设置固定文件夹。默认情况下，每个 PDF 保存在其源文件所在的文件夹中；Android 可能会请求一次该文件夹的访问权限。
4. 点按 **转换为 PDF**。点按队列中已完成的文件即可打开其 PDF；**显示全部** 会列出整个队列。
5. **停止转换** 会保留已完成的 PDF；下次启动时会处理剩余和失败的文件。**重置输入** 会先确认，然后清空队列、输出文件夹和所有已授予的文件夹权限；**退出** 关闭应用。

## Markdown 列表

每行粘贴一个文件名或相对链接（或打开一个 `.md` 文件），然后选择基础文件夹。对于链接，以链接目标为准；未勾选的任务项会被跳过。

```markdown
- Report.djvu
- [Atlas](Scans/Atlas%202024.djvu)
- [x] Appendix.djv
- [ ] Already done.djvu
```

此示例会添加 `Report.djvu`、`Scans/Atlas 2024.djvu` 和 `Appendix.djv`。找不到的文件会列出显示。

## 调试日志

每次会话都会写入单独的文本文件。安装后的前 24 小时内会记录日志，之后仅在每次启动后的第一分钟内记录。在 ⋮ → **设置** 中可以立即为当前会话启用、以分钟为单位设置时长或始终记录。在 ⋮ → **调试日志** 中可以查看这些文件，并通过 **导出 TXT** 保存。日志包含文件名、文档 URI、页面尺寸、耗时和错误详情；除非您导出，否则日志只保存在设备上。超过 30 天的日志会自动删除，也可以随时用 **全部删除** 清除。

## 隐私

应用不申请网络权限，不含广告、统计或跟踪。它只读取和写入您在 Android 文件选择器中选定的文件和文件夹。

## 限制

- 表单、超链接和批注不会被转换。
- PDF 通常是 DjVu 文件大小的 2–4 倍。
- 每个源文件或组件最大为 2,147,483,647 字节（DjVuLibre 文件接口的限制）。
- Android 自带的文件对话框使用系统语言。

## 从源代码构建

需要：JDK 17 或更高版本、Android SDK 35（Build Tools 35.0.0）、NDK 27.2.12479018 和 CMake 3.22.1。项目已包含 Gradle Wrapper（8.11.1）。请设置 `ANDROID_HOME`，或在 `local.properties` 中写入 `sdk.dir=…`。

```sh
./gradlew assembleGithubDebug                                  # 调试版 APK
./gradlew assembleGithubRelease                                # 发布版 APK（已配置密钥时会签名）
./gradlew testGithubReleaseUnitTest                            # 单元测试（Robolectric）
./gradlew testGithubReleaseUnitTest -PreadmeScreenshots=true   # 将 README 截图生成到 build/screenshots
```

要为发布版签名，请创建包含 `storeFile`、`storePassword`、`keyAlias` 和 `keyPassword` 的 `signing/github.properties`，或设置环境变量 `FOLIO_KEYSTORE`、`FOLIO_STORE_PASS` 和 `FOLIO_KEY_ALIAS`。如果测试时 Maven Central 返回“429 Too Many Requests”，请设置 `ROBOLECTRIC_REPO=https://maven-central.storage-download.googleapis.com/maven2/`。

转换核心也可以构建为 Linux 和 macOS 上的命令行程序（需要 C++17 编译器、CMake 和 zlib）：

```sh
cmake -S tools/desktop -B build-desktop -G Ninja -DCMAKE_BUILD_TYPE=Release
ninja -C build-desktop
./build-desktop/folio-cli input.djvu output.pdf
```

## 验证 APK

发布版 APK 使用以下 SHA-256 指纹的证书签名：

`15:B7:99:F7:73:CF:18:E8:69:12:C9:7A:58:76:B1:0C:71:0E:02:B4:2E:9B:5E:68:B7:79:1E:25:96:86:A2:A4`

可以这样验证：

```sh
apksigner verify --print-certs DJVU-to-PDF-converter-v3.0.apk
```

## 项目结构

- `app/src/main/java/de/folio/djvupdf/` – 界面、后台服务、文件访问、调试日志
- `app/src/main/cpp/` – 转换核心：`converter.cpp`（DjVu 图层 → PDF）、`g4.cpp`（CCITT G4 编码器）、`jpegenc.cpp`、`pdfwriter.cpp`、`bridge.cpp`（JNI）
- `app/src/main/cpp/libdjvu/` – DjVuLibre 3.5.30.1（未修改）；`app/src/main/cpp/jpeg/` – IJG libjpeg 9f
- `tools/` – `g4tables.h` 和 `glyphless_font.h` 的生成脚本；`tools/desktop/` – 转换器的命令行版本
- `app/src/test/` – Robolectric 测试和截图生成器；`app/src/androidTest/` – 使用小型合成 DjVu 示例的转换测试

## 许可证

本应用是自由软件，采用 **GNU 通用公共许可证第 2 版或（由您选择）任何更高版本** —— 参见 [LICENSE](LICENSE)。其中包含：

- [DjVuLibre](https://djvu.sourceforge.net/) 3.5.30.1，未修改，GPL-2.0-or-later（声明见 `app/src/main/assets/licenses/COPYRIGHT`）。
- [Independent JPEG Group](https://www.ijg.org/) 的 JPEG 库，版本 9f。本软件部分基于 Independent JPEG Group 的工作。

许可证文本也包含在应用中（`assets/licenses`）。
