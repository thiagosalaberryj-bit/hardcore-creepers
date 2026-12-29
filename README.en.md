<h1 align="center">
  <a href="https://hardcore-creepers-wiki.vercel.app/en/"><img src="assets/curseforge/banner.png" width="100%" alt="Hardcore Creepers"></a>
</h1>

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

## [2.2.0 · The Last Omen](CHANGELOG.md)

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
3. For multiplayer, install the same version on the server and every client. The JAR includes the datapack functions. Improved Mobs is optional.

**When upgrading**, back up your world and replace the previous JAR. Keep your TOML files. The calendar is on by default in new configurations. A saved `worldEvents = false` under `[events]` keeps it off. If you still have the old standalone Hardcore Creepers datapack, remove it before opening the copy.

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

## <img src="assets/bestiary-512.png" width="32" align="absmiddle" alt=""> A personal field journal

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
- **Difficulty.** Use `/hc5_profile` to select Vanilla, Advanced, Hardcore or Custom. The first three profiles target players with 10, 20 and 30 hearts respectively.

The [interactive wiki](https://hardcore-creepers-wiki.vercel.app/en/) shows all eleven explosions, compares damage with and without Bulwark and previews achievements for your world. See the [changelog](CHANGELOG.md) for release notes and upgrade instructions.

## Building on Windows

With JDK 21, run the following commands from the repository root.

```powershell
.\gradlew.bat build
.\gradlew.bat runClient
```

The first command builds the JAR in `build/libs/`. The second starts a development client. Test pursuit tactics with `/hc5_ia` in a disposable world with commands enabled. The [lab](docs/IA.md) can change game rules and place permanent structures.

Read the [contribution guide](CONTRIBUTING.md) before submitting changes. The project's original code and assets are available under the [MIT license](LICENSE).

<p align="center">
  <a href="https://hardcore-creepers-wiki.vercel.app/en/"><img src="assets/curseforge/night.png" width="100%" alt="Hardcore Creepers"></a>
</p>

<p align="center">
  © 2026 Hardcore Creepers · Created by <strong>thiti_facts</strong> · <a href="LICENSE">MIT License</a><br>
  <a href="https://hardcore-creepers-wiki.vercel.app/en/">Official wiki</a> · <a href="https://github.com/thiagosalaberryj-bit/hardcore-creepers/issues">Report a bug</a>
</p>
