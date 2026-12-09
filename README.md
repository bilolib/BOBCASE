<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/16730638632b3f4da8b6e5044077fcae4d79f01f.png" width="400" alt="BOBCASE" />
</p>

<h1 align="center">BOBCASE — Advanced Crate Opening Plugin</h1>
<p align="center"><em>Free • Fully Customizable • GUI-Based • Multi-Language</em></p>

<p align="center">
  <a href="https://github.com/BiloliB/BOBCASE/releases"><img src="https://img.shields.io/github/v/release/BiloliB/BOBCASE?include_prereleases&amp;label=Release" alt="GitHub release" /></a>
  <a href="https://papermc.io/"><img src="https://img.shields.io/badge/Paper-1.21.6-blue" alt="Paper 1.21.6" /></a>
  <img src="https://img.shields.io/badge/Java-21-orange" alt="Java 21" />
  <img src="https://img.shields.io/badge/Kotlin-2.2.20-7F52FF?logo=kotlin" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Languages-10-brightgreen" alt="10 languages" />
  <a href="LICENSE.md"><img src="https://img.shields.io/badge/License-MIT--NC-blue" alt="Non-commercial license" /></a>
</p>

<p align="center">
  <a href="https://github.com/BiloliB/BOBCASE/releases">Downloads</a> •
  <a href="https://github.com/BiloliB/BOBCASE/issues">Report a Bug</a> •
  <a href="https://modrinth.com/plugin/bobshop">More Projects</a>
</p>

---

## 📌 Overview

**BOBCASE** is a free, customizable crate-opening plugin for Minecraft servers. It combines interactive reward animations, flexible reward probabilities, and an in-game administration interface.

Version **2 — Options & Language Update** introduces a comprehensive Options menu, ten bundled languages, customizable themes, reward logs, and improved stability.

BOBCASE is under active development. Test new versions before deploying them on production servers.

## 🎰 Opening Animations

| Animation | Description |
| --- | --- |
| CS:GO Style | Horizontal reward carousel inspired by classic case openings. |
| Roulette | Animated spinning reward selection. |
| Scratch-to-Win | Reveal items and match two identical rewards to win. |

<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/5fdf5a53367b9eb0e6fab74f1af6cfe757b40186.gif" width="45%" alt="Crate animation preview 1" />
  <img src="https://cdn.modrinth.com/data/cached_images/200f87bf5317843bcfa5dcdb5f2e7a9bc7dd2c38.gif" width="45%" alt="Crate animation preview 2" />
</p>
<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/7533f3aecc33412546949e2583af6db6a881b4cb.gif" width="45%" alt="Crate animation preview 3" />
  <img src="https://cdn.modrinth.com/data/cached_images/241cdee0594af8b6e1bf2214a83d2753dd8d8e79.gif" width="45%" alt="Crate animation preview 4" />
</p>

## ✨ Features

- Create and manage crates through in-game GUI menus.
- Configure individual reward weights, including decimal values and zero-weight rewards.
- Support for custom items, CustomModelData, and item metadata.
- Reward previews and configurable mob/block crate drops.
- Persistent SQLite storage for crates and reward settings.
- Inventory interaction safeguards, opening restrictions, and improved interruption handling.

### ⚙️ Advanced Options

Open `/bobcase` and select **Options** to manage server-wide settings.

| Setting | Description |
| --- | --- |
| Cooldown | Set opening delays from 0 to 60 seconds. |
| Themes | Select a preset or personalize menu colors. |
| Language | Switch between ten bundled languages. |
| Sounds | Configure animation and reward sounds and volume. |
| Announcements | Broadcast rare rewards using a configurable probability threshold. |
| Security | Set daily opening limits, Creative mode and off-hand restrictions. |
| Worlds | Restrict opening, previews, and crate drops by world. |
| Database | Create backups and schedule restoration on a full server restart. |
| Messages | Edit supported messages and menu titles with color codes and placeholders. |
| Logs | Enable or disable logging and view up to 1,000 recent successful reward records. |
| Advanced | Toggle previews and mob/block crate drops. |
| Statistics | View registered crates, recorded total and daily openings, and reward log counts. |
| Reload | Reload supported configuration, language, and cooldown settings. |

### 🎨 Themes

Choose from **Dark**, **Ocean**, **Forest**, **Royal**, **Classic**, or **Personal**. Theme selection uses distinct item icons instead of background glass panes.

### 🌍 Multi-Language Support

Ten bundled languages with 170 localization entries per language:

| Language | Code | Language | Code |
| --- | --- | --- | --- |
| 🇬🇧 English | `en` | 🇧🇷 Português (Brasil) | `pt_BR` |
| 🇹🇷 Türkçe | `tr` | 🇷🇺 Русский | `ru` |
| 🇩🇪 Deutsch | `de` | 🇨🇳 简体中文 | `zh_CN` |
| 🇫🇷 Français | `fr` | 🇯🇵 日本語 | `ja` |
| 🇪🇸 Español | `es` | 🇮🇹 Italiano | `it` |

Switch the server-wide language through the GUI without restarting the server. Existing custom language files are preserved. Localization files are available in [`src/main/resources/lang/`](src/main/resources/lang/).

User-defined names, existing item lore, and Bukkit command metadata are not automatically translated. Translation corrections are welcome.

## 🎲 Reward Probabilities

BOBCASE uses weighted random selection. Each eligible reward's selection probability is calculated as its weight divided by the sum of eligible weights.

| Reward | Weight | Selection probability |
| --- | ---: | ---: |
| Iron Ingot | 70 | 70% |
| Diamond | 25 | 25% |
| Netherite Ingot | 5 | 5% |

Weights do not need to add up to 100. Zero-weight rewards are excluded from random selection. Scratch-to-win payout probabilities also depend on the matching mechanic. Mob and block drop chances are configured separately as direct percentages.

## 📥 Installation

### Requirements

| Component | Target |
| --- | --- |
| Server | Paper 1.21.6 |
| Java | 21 or newer, as supported by your server |
| Installation | Server-side plugin |

Other server implementations and Minecraft versions are not listed as verified compatible.

1. Download the plugin JAR from the [Releases page](https://github.com/BiloliB/BOBCASE/releases) when available.
2. Stop your server. If upgrading, back up the existing JAR and the complete plugin data folder.
3. Place the new JAR into the server's `plugins/` folder, replacing the old JAR if present.
4. Start the server and run `/bobcase` as an authorized administrator.
5. Create a crate and configure its rewards, animation, and drop settings.

Do not delete `kasalar.db` or your existing configuration when upgrading. Use a full server restart for installation and database restoration rather than the global `/reload` command.

## 🎮 Commands & Permissions

| Command | Description | Permission |
| --- | --- | --- |
| `/bobcase` | Open the main crate administration GUI. | `bobcase.admin` |
| `/bobcase reload` | Reload supported plugin settings. | `bobcase.admin` |

The `bobcase.admin` permission defaults to server operators.

## 🛠️ Building from Source

BOBCASE is written in Kotlin and built with Maven. Install JDK 21 (or a compatible newer JDK), Maven, and Git.

```bash
git clone https://github.com/BiloliB/BOBCASE.git
cd BOBCASE
mvn clean package
```

Alternatively, open `pom.xml` in IntelliJ IDEA and run **Maven → Lifecycle → clean → package**.

The expected build output is `target/BOBcase.jar`.

```text
BOBCASE/
├── src/main/kotlin/        # Kotlin plugin source
├── src/main/resources/     # Plugin configuration and localization
│   └── lang/               # Bundled language files
├── tests/                  # Standalone checks
├── pom.xml                 # Maven build configuration
├── LICENSE.md
└── README.md
```

## 📸 Screenshots

<details>
<summary>Expand crate management and interface previews</summary>

<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/e383228117c3902a74c43b8040bd5234a052e33d.png" width="90%" alt="Interface preview 1" />
  <img src="https://cdn.modrinth.com/data/cached_images/044fafef0d3bb42954a2c3c9a08a0dc895c259f3.png" width="90%" alt="Interface preview 2" />
  <img src="https://cdn.modrinth.com/data/cached_images/5fb3430580db729ebcef43f39aebd1985d98c39f.png" width="90%" alt="Interface preview 3" />
  <img src="https://cdn.modrinth.com/data/cached_images/14b7d22353c842497fb55011433e5537c483152c.png" width="90%" alt="Interface preview 4" />
  <img src="https://cdn.modrinth.com/data/cached_images/b6115cff87c876827c81ba417b5c6c7c558d10df.png" width="90%" alt="Interface preview 5" />
  <img src="https://cdn.modrinth.com/data/cached_images/422f7401dfd98ce8d1ab97ef44c4163b7cd772c3.png" width="90%" alt="Interface preview 6" />
  <img src="https://cdn.modrinth.com/data/cached_images/1b8f67a28c6679d0bf4e3366faeff2dad440feeb.png" width="90%" alt="Interface preview 7" />
</p>

</details>

## 🚀 Roadmap

Potential future features (not included in v2):

- Physical crates and holograms.
- Physical and virtual keys.
- Command-based rewards and crate fragments.
- Guaranteed rewards and crate simulation.
- More animations and a custom animation editor.
- Import/export tools and a developer API.

## ⚠️ Development Status

A complete Maven build and live server testing are recommended before production use. Full server compatibility, exploit resistance, and crash recovery are not guaranteed. Statistics cover openings recorded by the new statistics system rather than historical openings from older releases.

Database restoration requires a full server restart and replaces the stored data with the selected backup. Database backups do not include configuration or localization files. Large database backups may briefly delay the server; use a maintenance window when appropriate.

## 🤝 Contributing & Support

Feedback, bug reports, translation corrections, and pull requests are welcome!

- [Report a bug or suggest a feature](https://github.com/BiloliB/BOBCASE/issues)
- [Open a pull request](https://github.com/BiloliB/BOBCASE/pulls)
- Contact: [knbilolib01@gmail.com](mailto:knbilolib01@gmail.com)

When reporting a bug, include the BOBCASE version, server version, reproduction steps, and relevant console errors.

## 📄 License

BOBCASE is distributed under a **modified MIT license with a non-commercial restriction**. The software may not be sold or used for commercial purposes under the included license. Retain the copyright and permission notices when distributing copies or substantial portions of the software. Contact the author for separate commercial permission.

See [LICENSE.md](LICENSE.md) for the full terms. This README does not replace or modify the license.

© 2025 BiloliB — BOBCASE

## ❤️ More Projects

- [BOBSHOP on Modrinth](https://modrinth.com/plugin/bobshop)

---

<h2 align="center">Create. Customize. Reward.</h2>
<p align="center"><em>More Than Just Crates.</em></p>
<p align="center">Developed by <a href="https://github.com/BiloliB">BiloliB</a></p>
