# Goon Client

The launcher for Goon Client: a Minecraft launcher that installs ready-made, pre-configured mod bundles in one click.

Goon Client is a fork of [OneClient](https://github.com/Polyfrost/OneLauncher) by Polyfrost and Contributors, licensed under the GNU General Public License v3.0. It is not affiliated with or endorsed by Polyfrost, Mojang or Microsoft.

Website: [goonnation.xyz](https://goonnation.xyz)


## How it is hosted

There are no servers to keep running. Everything the launcher downloads is either a static file on GitHub or comes from a public service.

| What | Where |
|---|---|
| Launcher releases and updates | GitHub Releases on this repository |
| Modpack bundles, terms, crash data, status | GitHub Pages, built from the `goon-data` repository |
| Mods | Modrinth (and CurseForge, if an API key is set) |
| Minecraft and loader version metadata | GoonClient's public metadata mirror, for now (`METADATA_URL`) |
| Accounts, friends, chat, cosmetics ("Goon+") | Off. These need a live server; see below. |

To show a "services are having issues" banner in every launcher, set `aggregate_state` in `goon-data/data/status.json` to anything other than `operational`.


## Configuration

Every name, URL and key lives in [`packages/goonclient_common/src/branding.rs`](./packages/goonclient_common/src/branding.rs). Keys tied to an account can also be passed as environment variables at build time, so they never have to be committed:

| Variable | What it does | Without it |
|---|---|---|
| `GOON_MSA_CLIENT_ID` | Azure app used for Microsoft sign-in | Uses the Goon Client app in `branding.rs` |
| `GOON_DISCORD_CLIENT_ID` | Discord app for Rich Presence | Uses the Goon Client app in `branding.rs` |
| `GOON_CURSEFORGE_API_KEY` | CurseForge search and downloads | CurseForge is off; users can paste their own key in Settings > APIs |
| `GOON_UPDATER_PUBKEY` | Public key the auto-updater trusts | Auto-update is off |
| `GOON_SENTRY_DSN` | Crash reporting | Crash reporting is off |
| `GOON_PLUS_URL` | Server for Goon+ (accounts, friends, chat, cosmetics) | Goon+ is off |


## Building

The project targets **Rust 1.97** or later. Install Rust with [rustup](https://rustup.rs/).

```sh
# Run the app
cargo run -p goonclient_app

# Build a release binary
cargo build -p goonclient_app --release
```

Internal crate names keep the `goonclient_` prefix so upstream fixes can still be merged.


### Packaging

Installers are produced with [cargo-packager](https://github.com/crabnebula-dev/cargo-packager). Its config is in [`packages/goonclient_app/Cargo.toml`](./packages/goonclient_app/Cargo.toml) under `[package.metadata.packager]`.

```sh
cargo install cargo-packager --locked

cargo build --release -p goonclient_app
cargo packager --release -p goonclient_app --formats <targets>
#   Windows: nsis      macOS: app,dmg      Linux: deb,appimage
```


## License

GPL-3.0-only. See [LICENSE](./LICENSE) and [ATTRIBUTION.md](./ATTRIBUTION.md).
