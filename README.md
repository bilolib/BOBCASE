<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/16730638632b3f4da8b6e5044077fcae4d79f01f.png" width="400" alt="BOBCASE" />
</p>



<p align="center">
  <a href="https://github.com/BiloliB/BOBCASE">
    <img src="https://img.shields.io/badge/GitHub-Source-black?logo=github" alt="GitHub Repository" />
  </a>
  <a href="https://github.com/BiloliB/BOBCASE/blob/main/LICENSE.md">
    <img src="https://img.shields.io/badge/License-MIT--NC-blue" alt="License" />
  </a>
  <a href="https://github.com/bilolib/BOBCASE/releases/tag/example-crates">
    <img src="https://img.shields.io/badge/Download-Example%20Crates-2ea44f?logo=github&logoColor=white" alt="Download Example Crates" />
  </a>
  <img src="https://img.shields.io/badge/Java-25-orange" alt="Java 25" />
  <a href="https://papermc.io/">
    <img src="https://img.shields.io/badge/Platform-Paper-blue" alt="Paper" />
  </a>
</p>
  
</p>
  <p align="center">
  <strong><em>Free • Fully Customizable • GUI-Based • Multi-Language</em></strong>
</p>

---

## 📌 Overview

**BOBCASE** is a free and highly customizable crate-opening plugin designed to bring exciting reward mechanics and immersive animations to your Minecraft server.

Create, customize, and manage your crates directly in-game through an intuitive graphical interface.

From animated crate openings and flexible reward probabilities to customizable themes, multi-language support, and advanced server settings, BOBCASE provides a comprehensive crate management experience.

**Less configuration. More creativity.**

---

## 🎰 Opening Animations

BOBCASE offers three unique crate-opening experiences:

- 🎡 **Roulette** — A smooth spinning reward animation.
- 🎰 **CS:GO Style** — A horizontal reward carousel inspired by classic case-opening systems.
- 🎯 **Scratch-to-Win** — An interactive scratch card with match-2 reward mechanics.

Each crate can be configured with its own opening animation and reward pool.

---

## ✨ Core Features

### 📦 Crate Management

- Create and manage multiple custom crates.
- Fully GUI-based crate editor.
- Add, remove, and customize rewards in-game.
- Configure individual reward probabilities.
- Support for extremely rare reward weights.
- CustomModelData and custom item support.
- Configurable crate opening cooldowns.
- Reward preview system.
- Custom mob and block drop settings.
- Persistent crate storage using SQLite.

### ⚙️ Advanced Options

Manage your plugin settings directly through the in-game Options menu.

- **Cooldown Settings** — Customize crate opening delays.
- **Theme Settings** — Choose from built-in themes or personalize menu colors.
- **Language Settings** — Switch between 10 supported languages.
- **Sound Settings** — Customize animation and reward sounds.
- **Announcement Settings** — Broadcast rare reward wins.
- **Security Settings** — Manage opening limits and access restrictions.
- **World Settings** — Control which worlds allow crate interactions.
- **Database Settings** — Create and restore database backups.
- **Message Settings** — Customize plugin messages and menu titles.
- **Reward Logs** — View recent crate reward records.
- **Advanced Settings** — Enable or disable individual mechanics.
- **Statistics** — Monitor crate opening activity.
- **Reload Settings** — Reload supported settings directly in-game.

---

## 🎨 Customizable Themes

Give your crate menus a unique appearance with built-in themes.

| Theme | Style |
|-------|-------|
| 🌑 Dark | Clean and minimal dark appearance |
| 🌊 Ocean | Blue aquatic colors |
| 🌳 Forest | Natural green colors |
| 💎 Royal | Elegant purple colors |
| ⚪ Classic | Traditional neutral colors |
| 🎨 Personal | Fully customizable personal colors |

Switch between themes directly from the Options menu.

---

## 🌍 Multi-Language Support

BOBCASE supports **10 languages**, selectable directly in-game.

| Language | Language Code |
|----------|---------------|
| 🇬🇧 English | `en` |
| 🇹🇷 Türkçe | `tr` |
| 🇩🇪 Deutsch | `de` |
| 🇫🇷 Français | `fr` |
| 🇪🇸 Español | `es` |
| 🇧🇷 Português (Brasil) | `pt_BR` |
| 🇷🇺 Русский | `ru` |
| 🇨🇳 简体中文 | `zh_CN` |
| 🇯🇵 日本語 | `ja` |
| 🇮🇹 Italiano | `it` |

- 170 localization entries per language.
- Change the server language directly in-game.
- Customize messages using YAML language files.
- No server restart required when switching languages.
- UTF-8 character support.

---

## 🎲 Advanced Reward System

Create balanced reward pools with a flexible weighted probability system.

- Individual reward weights.
- Support for decimal values.
- Zero-weight rewards are excluded from random selection.
- Persistent reward probability settings.
- Improved weighted reward selection.
- Support for custom and unique items.

### Example Reward Pool

| Reward | Weight | Selection Chance |
|--------|--------|------------------|
| Iron Ingot | 50 | 50% |
| Gold Ingot | 30 | 30% |
| Diamond | 15 | 15% |
| Netherite Ingot | 4.5 | 4.5% |
| Legendary Item | 0.5 | 0.5% |

Reward probabilities are calculated relative to the total weight of eligible rewards.

Scratch-to-win rewards also depend on the matching mechanic.

---

## 🔊 Sounds & Announcements

Enhance the crate-opening experience with customizable sounds and server-wide announcements.

- Enable or disable opening sounds.
- Adjust sound volume.
- Select different animation sounds.
- Customize reward announcements.
- Configure rare reward announcement thresholds.
- Edit messages with supported color codes and placeholders.

Make every rare reward feel special!

---

## 🛡️ Security & Protection

BOBCASE includes protection mechanisms designed to reduce common crate and inventory exploits.

- Inventory interaction safeguards.
- Duplicate reward protection mechanisms.
- Crate opening cooldowns.
- Daily opening limits.
- Creative mode restrictions.
- Off-hand opening restrictions.
- World-based restrictions.
- Animation interruption handling.
- Improved crate and reward validation.

---

## 💾 Database & Statistics

BOBCASE uses SQLite to store crate data and reward records.

### Database Management

- Persistent crate and reward storage.
- In-game database backup creation.
- Backup management and restoration.
- Persistent reward probability values.

### Statistics & Logs

- Total registered crates.
- Total crate openings.
- Daily crate openings.
- Recent reward history.
- Player names and rewarded items.
- Opening animation and reward selection probability.

Database restoration is applied during a full server restart.

---

## 🎮 Commands & Permissions

| Command | Description | Permission |
|---------|-------------|------------|
| `/bobcase` | Open the main administration GUI | `bobcase.admin` |
| `/bobcase reload` | Reload plugin configuration | `bobcase.admin` |

Most configuration tasks can be completed directly through the graphical interface.

---

## 📥 Installation

1. Download the latest BOBCASE `.jar` file.
2. Place it inside your server's `plugins` folder.
3. Start or restart your server.
4. Use `/bobcase` to open the administration menu.
5. Create your first crate and customize its rewards.

You're ready to go!

## 📦 Example Crates

Don't want to create your crates from scratch?

Download our ready-to-use collection of 42 example crates
with 713 rewards and customize them to suit your server.

<p align="center">
  <a href="https://github.com/bilolib/BOBCASE/releases/tag/example-crates">
    <img src="https://img.shields.io/badge/Download-Example%20Crates-2ea44f?style=for-the-badge&logo=github&logoColor=white" alt="Download Example Crates from GitHub" />
  </a>
</p>

<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/aa3d47ed4f430379d019da244276729ef5ae3add.png" width="50%" alt="Example Crates" />
</p>


**Compatibility:** BOBCASE v1.1.1

**Warning:** Back up your existing database before replacing it.

---

## 📸 Screenshots & GIFs

<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/5fdf5a53367b9eb0e6fab74f1af6cfe757b40186.gif" width="45%" />
  <img src="https://cdn.modrinth.com/data/cached_images/200f87bf5317843bcfa5dcdb5f2e7a9bc7dd2c38.gif" width="45%" />
</p>

<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/7533f3aecc33412546949e2583af6db6a881b4cb.gif" width="45%" />
  <img src="https://cdn.modrinth.com/data/cached_images/241cdee0594af8b6e1bf2214a83d2753dd8d8e79.gif" width="45%" />
</p>

<details>
<summary>📦 Crate Management & Interface Preview</summary>

<p align="center">
  <img src="https://cdn.modrinth.com/data/cached_images/e383228117c3902a74c43b8040bd5234a052e33d.png" width="90%" />
  <img src="https://cdn.modrinth.com/data/cached_images/044fafef0d3bb42954a2c3c9a08a0dc895c259f3.png" width="90%" />
  <img src="https://cdn.modrinth.com/data/cached_images/5fb3430580db729ebcef43f39aebd1985d98c39f.png" width="90%" />
  <img src="https://cdn.modrinth.com/data/cached_images/14b7d22353c842497fb55011433e5537c483152c.png" width="90%" />
  <img src="https://cdn.modrinth.com/data/cached_images/b6115cff87c876827c81ba417b5c6c7c558d10df.png" width="90%" />
  <img src="https://cdn.modrinth.com/data/cached_images/422f7401dfd98ce8d1ab97ef44c4163b7cd772c3.png" width="90%" />
  <img src="https://cdn.modrinth.com/data/cached_images/1b8f67a28c6679d0bf4e3366faeff2dad440feeb.png" width="90%" />
</p>

</details>

---

## 🚀 Future Plans

BOBCASE is continuously evolving.

Planned features include:

- Physical crates and holograms.
- Physical and virtual crate keys.
- Command-based rewards.
- Crate fragment system.
- Guaranteed reward system.
- Additional opening animations.
- Custom animation editor.
- Advanced crate simulator.
- Crate import and export.
- Developer API.

These features are planned and are not currently available.

---

## ⚠️ Development Status

BOBCASE is under active development.

New features, improvements, and bug fixes are regularly being developed. Some issues may still occur.

Always back up your configuration and database before updating, and test new versions before using them on a production server.

---


<h2 align="center">BOBCASE</h2>
<p align="center"><strong>Create. Customize. Reward.</strong></p>
<p align="center"><em>More Than Just Crates.</em></p>
<p align="center">Developed by BiloliB</p>
