# Notices

Goon Client is a modified version of open-source projects originally published by
Polyfrost Inc. and other authors. It has been renamed throughout and is **not affiliated
with, endorsed by, or supported by Polyfrost Inc.** "Polyfrost", "OneConfig" and their
logos are trademarks of Polyfrost Inc.; they appear in this repository only where the
licenses require the original copyright and license notices to be kept.

## What was changed

- Every project, package (`org.polyfrost` → `org.goonclient`), mod ID, class, asset path
  and user-facing string was renamed from the OneConfig / OneClient / OneLauncher / Poly*
  names to Goon names (e.g. OneConfig → GoonConfig, PolyZoom → GoonZoom).
- GoonConfig, GoonCompose and the other modules contain further feature changes made for
  Goon Client.

## What was intentionally kept

- **Copyright and license headers** at the top of source files, and every `LICENSE` file.
  The GPL/LGPL require these to stay intact, so they still name the original authors.
- **Authorship credits** (`authors` fields, `@author` tags).
- **References to code owned by others** that must keep their exact names to work:
  the legacy `cc.polyfrost.oneconfig` API in `ForgeCompat` (binary compatibility with old
  mods), the external PolyUI library, Polyfrost's Gradle plugins, and third-party mods
  such as PolySprint, Polytone, PolyPatcher and PolyMC.
- **URLs** to the original upstream services and Maven repositories.

GoonConfig is an adaptation of OneConfig and is conveyed under the GNU GPL v3, as
permitted by section 5 of the "Additional Terms Applicable to OneConfig" in
`GoonConfig/LICENSE`.

## Licenses by folder

Each folder keeps its own license. The repository root is GPL-3.0 (see `LICENSE`).

| License | Folders |
| --- | --- |
| GPL-3.0 | BehindYouV3, BetterScreens, ChatBlock, Chatting, ColorSaturation, CrashPatch, DataStorageV2, EvergreenHUD, flashback-legacy, ForgeCompat, FOVChanger, FPSLimiter, GlintColorizer, GoonBlur, GoonClient, GoonCrosshair, GoonDebug, GoonFullBright, GoonHitbox, GoonLauncher, GoonNametag, GoonPlus, GoonReflex, GoonTime, GoonWeather, GoonZoom, Legacy-Starlight, LegacySkinLayers, LegacyTweaks, LegacyWaveyCapes, NumericalEnchantments, OverflowAnimationsV2, OverflowParticles, PackManager, plusrenderer, REDACTION, ShakeTweaks, SmartSearch, SoundTweaks, Spice, TNTCountdown, VanillaHUD |
| LGPL-3.0 + OneConfig Additional Terms | GoonConfig, GoonCompose |
| LGPL-3.0 | DamageTint, DroppedItemTweaks, DroppedItemTweaks-Modern, Freelook, GoonConfigLoader, GoonIO, ItemPhysicLiteConfig, MountOpacity, OverlayTweaks-Modern, RenderTweaks, RenderTweaks-Modern, ScrollTweaks |
| LGPL-2.1 | JTokens |
| AGPL-3.0 | AutoText, PolySprint, Screencapper |
| Apache-2.0 | MediaSession |
| ISC | isolated-lwjgl3-loader |
| Unlicense (public domain) | ColoredBedsDataModV1, GoonConfigExampleMod |
| **CC BY-NC-SA 4.0 (non-commercial only)** | ChatTweaks, ConfirmDisconnect, OverlayTweaks, WindowedFullscreen |

The four CC BY-NC-SA folders may not be used commercially and require attribution to
their original authors.
