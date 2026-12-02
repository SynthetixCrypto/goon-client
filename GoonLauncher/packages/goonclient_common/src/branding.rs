//! Identity of this build of the launcher: names, IDs, hosted URLs and keys.
//!
//! Everything a fork needs to change lives here. Keys that belong to an
//! account (Microsoft, CurseForge, Discord, Sentry) are read from environment
//! variables at build time so they never have to be committed.

/// Shown in window titles, dialogs and the installer.
pub const APP_NAME: &str = "Goon Client";
/// Used for folder names and file stems, so no spaces.
pub const APP_DIR_NAME: &str = "GoonClient";
/// Window class / Wayland app id and desktop entry name.
pub const APP_ID: &str = "goonclient";
pub const ORGANIZATION: &str = "Goon";
/// Main website.
pub const WEBSITE_URL: &str = "https://goonnation.xyz";
/// Reverse-DNS qualifier used by OS data directories.
pub const QUALIFIER: &str = "org";
/// URL scheme for deep links such as `goonclient://launch/...`.
pub const URL_SCHEME: &str = "goonclient";

/// GitHub repository the launcher's releases are published to.
pub const GITHUB_REPO: &str = "SynthetixCrypto/goon-client";
pub const REPO_URL: &str = "https://github.com/SynthetixCrypto/goon-client";
pub const ISSUES_URL: &str = "https://github.com/SynthetixCrypto/goon-client/issues";
pub const RELEASES_URL: &str = "https://github.com/SynthetixCrypto/goon-client/releases/latest";
pub const UPDATER_ENDPOINT: &str =
    "https://github.com/SynthetixCrypto/goon-client/releases/latest/download/latest.json";

/// Static site (GitHub Pages) holding bundles, terms, crash data and status.
/// Built from the `goon-data` repository. Never has a trailing slash.
pub const DATA_URL: &str = "https://synthetixcrypto.github.io/goon-data";
/// Host of [`DATA_URL`], exempt from the terms-of-service gate.
pub const DATA_HOST: &str = "synthetixcrypto.github.io";
/// Mirrored Minecraft / Fabric / Forge version manifests and library jars.
/// Still GoonClient's public mirror: `interfrost-workers` also mirrors several
/// GB of loader jars, which is past GitHub Pages' 1 GB limit. Point this at
/// your own copy once it is hosted (for example on Cloudflare R2).
pub const METADATA_URL: &str = "https://meta.polyfrost.org";
pub const TOS_URL: &str = "https://synthetixcrypto.github.io/goon-data/legal/terms";
pub const PRIVACY_URL: &str = "https://synthetixcrypto.github.io/goon-data/legal/privacy";
pub const CRASH_DATA_URL: &str = "https://synthetixcrypto.github.io/goon-data/crashes.json";
pub const STATUS_URL: &str = "https://synthetixcrypto.github.io/goon-data/status.json";
pub const TRANSLATIONS_URL: &str = "https://synthetixcrypto.github.io/goon-data/translations/v1";

/// Accounts, friends, chat, cosmetics and share links. These need a live
/// server, so they are off unless `GOON_PLUS_URL` is set at build time or a
/// custom endpoint is entered in Settings > APIs.
pub const PLUS_URL: &str = match option_env!("GOON_PLUS_URL") {
    Some(url) => url,
    None => "",
};
/// Public page that share links point to. Only used when Plus is on.
pub const SHARE_LINK_BASE: &str = match option_env!("GOON_SHARE_URL") {
    Some(url) => url,
    None => "https://synthetixcrypto.github.io/goon-data/share/",
};

/// Azure app registration used for Microsoft / Minecraft sign-in (public ID,
/// not a secret). This is the Goon Client app Mojang approved on 2026-10-05.
/// Device-code sign-in needs public client flows allowed.
pub const MICROSOFT_CLIENT_ID: &str = match option_env!("GOON_MSA_CLIENT_ID") {
    Some(id) => id,
    None => "a48c6225-4c33-494d-bf76-51de3f3f46eb",
};
/// Browser sign-in redirect, without the port. It must match the redirect URI
/// registered on the Azure app under "Mobile and desktop applications"
/// (`http://localhost/oauth/callback`). Microsoft ignores the port for
/// localhost, so the launcher adds whichever port it is listening on.
pub const MICROSOFT_REDIRECT_HOST: &str = "localhost";
pub const MICROSOFT_REDIRECT_PATH: &str = "/oauth/callback";

/// From https://console.curseforge.com. CurseForge browsing is off without it;
/// users can also paste their own key in Settings > APIs.
pub const CURSEFORGE_API_KEY: &str = match option_env!("GOON_CURSEFORGE_API_KEY") {
    Some(key) => key,
    None => "",
};
/// Discord application for Rich Presence (public ID, not a token).
pub const DISCORD_CLIENT_ID: &str = match option_env!("GOON_DISCORD_CLIENT_ID") {
    Some(id) => id,
    None => "1556053885729243229",
};
/// Sentry project for crash reports. Crash reporting is off without it.
pub const SENTRY_DSN: Option<&str> = option_env!("GOON_SENTRY_DSN");
/// Minisign public key matching the key the release workflow signs with.
/// Auto-update is off without it.
pub const UPDATER_PUBKEY: &str = match option_env!("GOON_UPDATER_PUBKEY") {
    Some(key) => key,
    None => "",
};

#[must_use]
pub const fn plus_configured() -> bool {
    !PLUS_URL.is_empty()
}
