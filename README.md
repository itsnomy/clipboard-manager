# Advanced Clipboard Manager

A powerful, modern clipboard and notes manager for Android — built with Kotlin and Jetpack Compose.

Save system clipboard clips, write rich notes with images, lock sensitive items with a PIN, auto-collect links, and keep everything searchable, organized, and backed up.

![Platform](https://img.shields.io/badge/platform-Android-blue) ![Language](https://img.shields.io/badge/language-Kotlin-orange) ![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)

## Features

### 📋 Clips & Notes
- **Save system clipboard** with one tap, or optionally auto-capture every time the app opens
- **Create notes** in a full editor with a title, body, and folder/category assignment
- **Insert pictures** into notes and add a text description to each image
- Every clip/note is stamped with its **created / updated date & time**
- **Search bar** across titles, content, folders, URLs, and image descriptions, with sort options (newest, oldest, A–Z)

### 🔒 Security & Privacy
- **PIN lock per clip/note** — locked items mask their content, links, and images until unlocked with a salted SHA-256 PIN
- **Hidden items** — toggle any clip/note between hidden and unhidden; hidden items live in their own drawer section
- All data stays on your device in a local SQLite database

### 🔗 Link Saver
- **Automatic URL detection** in clipboard clips and notes
- Detected links are collected in a dedicated **Link Saver** category with open/copy actions

### ✂️ Merge & Split
- **Merge** multiple clips/notes into one, with a custom or preset separator
- **Split** any clip/note by lines, paragraphs, sentences, or a custom delimiter, with a per-part selection preview
- **Multi-select** with both batch merge and batch delete

### 📄 PDF Export
- Turn **one or more selected clips/notes into a single PDF document**
- Select any number of items in multi-select mode and tap the PDF action, or export a single item from its card menu
- Choose what to include: **full text, attached images (with captions), detected links, date & time**
- Clean A4 layout with automatic word wrap, page numbering, and RTL-aware text
- **Save** the PDF anywhere via the system file picker, or **share** it straight to another app

### 🗑️ Recycle Bin
- Deleted clips/notes go to the **Recycle Bin** instead of disappearing
- **Restore** items or **delete forever**, plus empty the whole bin
- Live badge counts in the navigation drawer

### 💾 Backup & Restore
- Export **all app data** (clips, notes, hidden items, recycle bin, images, fonts, preferences) to a single `.zip` archive
- Restore with **Merge** or **Replace All** modes

### 🎨 Appearance
- **Theme changer**: Light / Dark / System mode plus 6 color themes (Indigo Classic, Emerald Forest, Ocean Blue, Sunset Amber, Crimson Rose, Midnight OLED)
- **Adjustable clip font size** (12–26sp) with live preview
- **Custom font import** — import your own `.ttf` / `.otf` files, or pick from built-in families (System, Sans Serif, Serif, Monospace)

### 🌍 Multi-language
- **English, اردو (Urdu), हिन्दी (Hindi), 中文 (Chinese)**
- Language is selected on first launch and switchable anytime in Settings
- Full right-to-left (RTL) layout support for Urdu

### 📤 Share
- Copy / paste any clip or note
- **Share** text and attached images to any other app

## Tech Stack

- **Kotlin** + **Jetpack Compose** (Material 3)
- **SQLite** local storage (no external dependencies)
- **PDF** generation with the platform `android.graphics.pdf.PdfDocument` renderer
- Adaptive launcher icon, R8-minified release build (~2 MB APK)

## Building

```bash
git clone https://github.com/itsnomy/clipboard-manager.git
cd clipboard-manager
gradle assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

Requirements: JDK 17, Android SDK 36.

## Project

- **Developer:** itsnomy
- **Repository:** https://github.com/itsnomy/clipboard-manager

## License

MIT
