# 100 Kill — Google Play Store ASO Listing (v8.0)

> All copy complies with Google Play Developer Program policies: title ≤ 30 characters, no emojis, no ALL-CAPS promotional buzzwords, no unverified claims, and accurate Data Safety / offline disclosures.

---

## Core Store Metadata

- **Package Name (`applicationId`)**: `com.aistudio.hundredkill.vxqrmk`
- **Version**: `8.0` (`versionCode = 8`)
- **App Title** *(29 / 30 chars)*:
  `100 Kill: Boxing Championship`
- **Launcher Name**: `100 Kill`
- **Category**: Games → Sports → Boxing / Arcade Fighting
- **Support Email**: `sakthivelarumugam1995@gmail.com`
- **Content Rating**: Everyone 10+ / PEGI 7 (stylized cartoon arcade boxing, no gore)
- **Permissions**: None (100% offline, zero runtime permissions)

### Short Description *(79 / 80 chars)*
`Arcade boxing through 100 stages with 2D/3D 1080p graphics and 3-hit KO combos.`

### Full Description *(Play Store optimized, ~2,100 chars)*

Step under the arena lights and climb all 100 championship bouts in **100 Kill**, a fast-paced offline arcade boxing game engineered for smooth 60 FPS action on modern Android phones and tablets.

**Master the 3-Hit = -20% HP Combo**
Every fight runs on a sharp 100-second clock. Land 3 consecutive knocks inside the combo window to deal a guaranteed 20% burst against your opponent's max HP (5% + 5% + 10%). Chain slips, guards, and parries to break open rival defenses and finish the bout before the bell.

**100 Championship Stages**
Battle rising contenders across 100 escalating stages with tiered opponent strength scaling (+100%, +200%, +300%, and +500% boss tiers). Earn coins after every victory to upgrade your strength in the Gym and unlock distinct fighting styles to switch mid-ring.

**2D / 3D Rendering & Up to 1080p+ Quality**
Choose between crisp classic **2D Mode** and dynamic **3D Mode** with perspective arena walls, glossy floor reflections, volumetric spotlights, and full 1080p bokeh depth. Scale visual fidelity across LOW, 720p, 1080p, and 1080p+ presets to match your device battery and refresh rate.

**Built-In Ring Tutorials**
Learn combos, slips, parries, Beast Mode, Life Shield, and graphics settings anytime through 4 looping offline animated canvas lessons with play/pause controls.

**Accessibility, Controls & Performance Monitor**
- **High Contrast UI** for sharper card borders and HUD clarity
- **Reduce Motion** to disable camera shake, KO flashes, and 3D sway
- **Haptic Feedback** toggle for tactile hits, slips, and parries
- **Live Performance Monitor** showing real-time FPS, frame time (ms), heap MB, and active render mode
- **Safe Exit Confirmation** so progress stays protected on device

**Key Highlights**
- 100 offline boxing stages with local auto-save
- 100-second match clock with intro walk-ins and victory celebrations
- In-ring Skill Picker & Gym strength upgrades
- Zero ads, zero tracking, zero account required
- Edge-to-edge display support for Android 15 (SDK 35–37)

---

## High-Intent ASO Keywords (Natural Placement)
- arcade boxing game
- offline boxing game
- 100 stages fighting game
- 3D boxing 1080p
- boxing combo game
- knockout championship
- fast boxing arcade
- lightweight boxing game no ads

---

## What's New — Version 8.0
- Added **4 Interactive Ring Tutorials** (offline 60 FPS animated lessons)
- Added **Accessibility Controls**: High Contrast UI, Reduce Motion, and Haptic Feedback toggle
- Added **Live Performance Monitor** HUD (FPS, frame ms, heap RAM, render mode)
- Added **Rate App**, **Share**, and **In-App Feedback** loop with optional diagnostics
- Added **Exit Confirmation Dialog** and **Quick Navigation** shortcuts inside Settings
- Optimized impact camera shake to zero-RNG deterministic math for steadier frame pacing
- Full **2D / 3D** rendering with **1080p / 1080p+** quality tiers and Android edge-to-edge polish

---

## Play Store Screenshots Plan (7 / 8 slots, 1080×1920 PNG24)

| # | Filename | Caption Focus |
|---|----------|---------------|
| 1 | `screenshot-1-home.png` | Home Ring — Next Rival & Strength Preview |
| 2 | `screenshot-2-combos.png` | 100-Sec Bouts — 3-Hit = -20% HP Combos |
| 3 | `screenshot-3-skills.png` | 24 Fighting Skills & Gym Upgrades |
| 4 | `screenshot-4-beast-mode.png` | Beast Mode, Life Shield & Tier Scaling |
| 5 | `screenshot-5-victory.png` | King of Boxing Victory — Version 8.0 |
| 6 | `screenshot-6-3d-1080p.png` | 2D / 3D Mode, 1080p Quality & Live FPS Monitor |
| 7 | `screenshot-7-tutorials-a11y.png` | Animated Tutorials, Accessibility & Safe Exit |

---

## Data Safety Declaration Summary
- **Data Collected**: None
- **Data Shared with Third Parties**: None
- **Local Storage**: Stage progress, coins, skills, graphics, accessibility, and rating flags are stored exclusively on-device via Jetpack DataStore (included in Android auto-backup).
- **External Intents**: Rate opens Google Play; Share opens Android Sharesheet; Feedback opens the user's chosen email app addressed to `sakthivelarumugam1995@gmail.com`. No background network calls are made by the app.

---

## Release Checklist
- [x] `versionCode = 8`, `versionName = "8.0"`
- [x] R8 minification + resource shrinking enabled
- [x] Edge-to-edge enabled by default (`targetSdk = 37`, SDK 35+ ready)
- [x] Zero dangerous or broad storage permissions
- [x] Adaptive launcher icon & 512×512 Play icon verified
- [x] 1024×500 Feature Graphic verified
- [x] 7 × 1080×1920 PNG24 (no alpha) Play Store screenshots verified
- [x] Privacy Policy & Terms updated for Version 8.0
