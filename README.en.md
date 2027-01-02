<h1 align="center">
  <a href="https://hardcore-creepers-wiki.vercel.app/en/"><img src="assets/curseforge/banner.png" width="100%" alt="Hardcore Creepers"></a>
</h1>

<p align="center">
  <a href="https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/workflows/build.yml"><img src="https://github.com/thiagosalaberryj-bit/hardcore-creepers/actions/workflows/build.yml/badge.svg?branch=main" alt="Build on main"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/thiagosalaberryj-bit/hardcore-creepers" alt="License MIT"></a>
  <a href="https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/latest"><img src="https://img.shields.io/github/v/release/thiagosalaberryj-bit/hardcore-creepers" alt="Latest release"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers"><img src="https://img.shields.io/curseforge/dt/1864734?label=CurseForge%20downloads&amp;color=f16436&amp;logo=curseforge" alt="Mod downloads on CurseForge"></a>
</p>

<p align="center">
  <a href="https://hardcore-creepers-wiki.vercel.app/en/"><img src="assets/curseforge/wiki-en.png" alt="Official wiki in English"></a>
  <a href="https://hardcore-creepers-wiki.vercel.app/"><img src="assets/curseforge/wiki-es.png" alt="Official wiki in Spanish"></a>
  <a href="https://github.com/thiagosalaberryj-bit/hardcore-creepers"><img src="assets/curseforge/github.png" alt="GitHub repository"></a>
  <a href="CHANGELOG.md"><img src="assets/curseforge/changelog.png" alt="Changelog"></a>
</p>

<p align="center">
  <strong>Minecraft Java 1.21.1 · NeoForge · Java 21</strong><br>
  Singleplayer and multiplayer<br>
  <a href="README.md">Español</a> · <strong>English</strong>
</p>

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers"><strong>CurseForge</strong></a> · <a href="https://hardcore-creepers-wiki.vercel.app/en/bestiario/">Bestiary</a> · <a href="https://hardcore-creepers-wiki.vercel.app/en/instalar/">Installation</a>
</p>

A Hunter searches the last place it saw you. A Kamikaze locks in its landing spot before it jumps. When a Singularity starts to grow, get an ender pearl ready.

**Hardcore Creepers** adds ten special variants to natural creeper spawns in Minecraft Java. Each has its own pursuit tactics, warning signs and explosion. New variants unlock as your world ages. The biome and weather affect which ones you encounter.

## [3.2.0 · Administration Commands and Event Settings](CHANGELOG.md#320--comandos-de-administración-y-ajustes-de-fenómenos)

Press **O** in game to adjust event music, sky motion and flashes. These settings affect only your client. You can rebind the shortcut under Controls.

Use `/hc5 perfil` to choose a profile or see the [command guide](https://hardcore-creepers-wiki.vercel.app/en/config/) to manage events, spawns and damage. The lab is available separately in the development build.

## [3.1.0 · Event Music and Sandstorm](CHANGELOG.md#310--música-de-eventos-y-tormenta-de-arena)

[GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases/tag/v3.1.0) · [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers/files/10819431)

You hear the sky crack. In *The Event Horizon*, the first notes of *El peso del cielo* begin when the rift opens fully.

### Event music

- **The Event Horizon** — The score follows each phase and gravity pulse.
- **Sandstorm** — A faint wind runs beneath *Mar de arena*.
- **Forest of Shadows** — Leaves rustle softly behind *Entre raíces*.

If you use **AmbientSounds**, biome sounds drop to **20% of your chosen volume** while event music plays. Combat sounds and danger cues keep their usual volume.

### Avoiding the sand

- **Kamikaze** — Stay clear of its takeoff point. The whirlwind lasts **4 seconds** and launches each player only once.
- **Demolisher** — Take cover when you see the mushroom cloud. The wave travels **36 blocks in 2.25 seconds**. If it catches you, sand sweeps across your view for **10 seconds** without dealing extra damage.

## [3.0.3 · Creeper compatibility](CHANGELOG.md#303--compatibilidad-de-los-creepers)

Normal and special creepers no longer receive backpacks from Sophisticated Backpacks or seek mounts from Improved Mobs. This prevents the Slow Falling effect they could get when trying to mount a phantom. Kamikazes retain their leap.

## [3.0.2 · Event skies and music](CHANGELOG.md#302--cielos-y-música-de-los-eventos)

Event skies follow camera bobbing as you walk. In The Event Horizon, clouds clear and the rift opens more smoothly. Music pauses with the world and plays at a consistent volume across all eight events.

## The Last Omen

When the sky opens to the south, keep an eye on the ground. Pulses lift islands of terrain, and a Tempest’s lightning can charge a Singularity. If its core turns from violet to cyan, find cover.

The calendar adds **five regional and three global events**. The world waits 5 to 10 in-game days between opportunities. Time of day, your activity and enabled variants determine what can happen. From day 50, The Collapse can occur if one player present has survived both The Eternal Storm and The Event Horizon.

- **The purple bookmark** lets you collect a painting for each event you witness. Your first victory in each global event unlocks a relic with your name and the date on a gold plaque.
- **Each victory** adds a free level I use of that event’s power. Free uses stack. Spend levels and lapis lazuli to upgrade your gear.
- **End Chronicler** rewards you for surviving every event possible in your world. Your certificate records the dates of your first wins.

<p align="center">
  <img src="assets/bestiario/colapso-en.png" width="49%" alt="The Collapse under the bestiary’s purple bookmark">
  <img src="assets/bestiario/cronista-en.png" width="49%" alt="End Chronicler certificate with all eight first victories">
</p>

[Explore all eight phenomena and their powers](https://hardcore-creepers-wiki.vercel.app/en/fenomenos/) · [Achievement and reward guide](https://hardcore-creepers-wiki.vercel.app/en/logros/)

## Installation

1. Set up **Minecraft Java 1.21.1** with **NeoForge 21.1.265** and **Java 21**.
2. Download the published JAR from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hardcore-creepers) or [GitHub Releases](https://github.com/thiagosalaberryj-bit/hardcore-creepers/releases) and put it in `mods/`.
3. For multiplayer, install the same version on the server and every client. The JAR includes the datapack functions. AmbientSounds and Improved Mobs are optional.

**When upgrading**, back up your world and replace the previous JAR. New worlds start with the calendar enabled. If you switched it off, it stays off. If you still have the old standalone Hardcore Creepers datapack, remove it before opening the copy.

## Your first nights

Only normal creepers spawn on the first two days. On the default schedule, the Stalker can appear on day 3. Watch how each variant moves to learn when to dodge or take cover.

| Day | Variant | What to watch for |
| ---: | --- | --- |
| 3 | Stalker | Golden sparks give away its diagonal approach. Turn to keep it in front of you. |
| 10 | Kamikaze | Once it commits to a jump, sprint sideways to clear the landing spot. |
| 12 | Hunter | Round a corner and sneak away to stop leaving tracks. |
| 15 | Corruptor | Leave the cloud and find water to wash off the scent. |
| 21 | Tempest | Find cover. Within 5 blocks and in sight, the final strike adds 3 hearts of base damage to the blast. |
| 24 | Singularity | Gravity pulls through walls. Throw an ender pearl to escape the field before the blast. |

## A personal field journal

<img src="assets/bestiary-512.png" align="right" width="64" alt="Hardcore Creepers bestiary">

Combine **one book and one gunpowder** in any two crafting slots. Right-click to open the bestiary. Look at a creeper to identify it, defeat it once to reveal its abilities and defeat it three times in total to complete your study.

<p align="center">
  <img src="assets/bestiario/fenomenos-en.png" width="49%" alt="Index of all eight phenomena with unclaimed rewards">
  <img src="assets/bestiario/trofeos.png" width="49%" alt="Kamikaze, Tempest and Normal trophies with kill counters">
</p>

The bestiary estimates damage with your current gear. Your records survive even if you lose the book. With all eleven variants and eight events enabled, you can earn **59 achievements** and display **11 trophies**. Each plaque tracks your kills.

Lost a trophy, diploma, certificate or disc? Open its achievement to replace it every seven in-game days. Use the purple bookmark for event paintings.

Disabling a variant hides its entry and exclusive achievements. Shared goals adjust to the enabled roster. Re-enabling a variant restores its history and pending rewards. Claimed rewards stay claimed.

## Settings and accessibility

Open **Esc → Mods → Hardcore Creepers → Config**. In multiplayer, each player controls local effects and the administrator manages world settings.

- **Local visuals and audio.** In Flashbang, switch to a dark overlay with reduced particles and adjust or mute the ringing.
- Under **Events → Visuals and sound**, reduce flashes, stop sky drift and set separate volumes for music, ambience and warning cues.
- **World settings.** Choose which variants spawn, when they unlock and which ones can break blocks. Protect builds during specific events while keeping damage to players intact.
- **Difficulty.** Use `/hc5 perfil` to select Vanilla, Advanced, Hardcore or Custom. The first three profiles target players with 10, 20 and 30 hearts respectively.

The [interactive wiki](https://hardcore-creepers-wiki.vercel.app/en/) lets you watch all eleven explosions, compare damage across armor sets, enchantments and shields, and explore achievements for your world. Pick an event in [Progression](https://hardcore-creepers-wiki.vercel.app/en/dias/) to see which creepers appear during combat.

## Build and contribute

Use JDK 21 and the checked-in Gradle Wrapper. Run `.\gradlew.bat build` in PowerShell or `./gradlew build` on Linux. Find the JAR in `build/libs/`. Run `python tools/verify.py` with Python 3.11+ to validate the packaged resources and write `SHA256SUMS.txt`.

**[Testing Tools](docs/TESTING.md#testing-tools)** lets developers compare events by day, profile and kit, measure damage and test blasts and AI. Run `./gradlew biomasLocal` and install only the private JAR from `build/biomas-local/` in a test profile. Press **J** in a single-player survival world and **K** to repeat. Open the [screenshot simulator](tools/monitor.html) locally in a browser. These tools stay out of the 3.2.0 distribution.

[Development](docs/DEVELOPMENT.md) · [Contributing](CONTRIBUTING.md) · [Architecture](docs/ARCHITECTURE.md) · [Tests](docs/TESTING.md) · [Benchmarks](docs/BENCHMARKS.md) · [Compatibility](docs/COMPATIBILITY.md) · [Roadmap](docs/ROADMAP.md) · [Security](SECURITY.md)

<p align="center">
  <a href="https://hardcore-creepers-wiki.vercel.app/en/"><img src="assets/curseforge/night.png" width="100%" alt="Hardcore Creepers"></a>
</p>

<p align="center">
  © 2026 Hardcore Creepers · Created by <strong>thiti_facts</strong> · <a href="LICENSE">MIT License</a><br>
  <a href="https://hardcore-creepers-wiki.vercel.app/en/">Official wiki</a> · <a href="https://github.com/thiagosalaberryj-bit/hardcore-creepers/issues">Report a bug</a>
</p>
