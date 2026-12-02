# Contributing to Goon Client

Thanks for helping out.

1. Open an issue first for anything larger than a small fix, so we can agree on the approach.
2. Build and run with `cargo run -p goonclient_app` (Rust 1.97 or later).
3. Run `cargo test --workspace` before opening a pull request.
4. For user-facing changes, add a change file with `knope document-change` (`cargo install knope`). It becomes the release notes.

Names, URLs and keys live in `packages/goonclient_common/src/branding.rs`. Do not commit API keys or secrets.
