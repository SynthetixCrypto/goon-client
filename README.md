# Goon Client

A Minecraft client built from a config library, a UI toolkit, a launcher, and a set of mods.

## Layout

| Folder | What it is |
| --- | --- |
| `GoonConfig/` | Config library and the ClickGUI (Modules page, Mod Manager, HUD editor) |
| `GoonCompose/` | Compose-based UI toolkit that GoonConfig renders with |
| `GoonClient/` | Main menu and loading screen |
| `GoonLauncher/` | Desktop launcher (Rust + TypeScript) |
| `GoonConfigLoader/`, `GoonIO/`, `isolated-lwjgl3-loader/` | Loading and bootstrap libraries |
| `GoonPlus/`, `plusrenderer/` | Cosmetics and their renderer |
| `DataStorageV2/` | Static data the launcher downloads |
| Everything else | Individual mods (GoonZoom, GoonHitbox, Chatting, VanillaHUD, …) |

## Building

Each folder is its own Gradle (or Cargo/pnpm) project. The mods are built with JDK 25.

Goon artifacts are not on any public Maven repository, so publish them locally in this order:

```sh
cd GoonCompose && ./gradlew publishToMavenLocal
cd ../GoonConfig && ./gradlew publishToMavenLocal
```

After that, `GoonClient` and any mod build normally, e.g. `cd GoonZoom && ./gradlew build`.

## License

GPL-3.0 (see [LICENSE](LICENSE)). Some folders use a different license; see
[NOTICE.md](NOTICE.md) for the full list and for where this code comes from.
