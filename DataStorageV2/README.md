# goon-data

Static data for the Goon Client launcher, published to GitHub Pages at
https://synthetixcrypto.github.io/goon-data.

- `data/goonclient/bundles/.mrpacks/` holds the packwiz sources for every modpack bundle.
  The Deploy workflow exports them to `.mrpack` files and publishes the site.
- `data/goonclient/tos.json` holds the terms and privacy policy shown in the launcher.
- `data/status.json` controls the "services are having issues" banner. Set
  `aggregate_state` to anything other than `operational` to show it.
- `data/crashes.json` holds the crash signatures the launcher matches against.

Bundles are checked with `pnpm check` and updated daily by the Update Bundles workflow.
See [TEMPLATING.md](TEMPLATING.md) for the `${...}` templates in the JSON files.
