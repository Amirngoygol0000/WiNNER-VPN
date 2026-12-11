# WiNNER VPN

Private Android client project for WiNNER VPN.

## Product direction
- Premium dark interface with dimensional neon-red visual language.
- WiNNER Smart Connect, WiNNER Country Select, and WiNNER Multi-Location.
- Native Android / Jetpack Compose foundation.
- No panel credentials or subscription tokens are stored in the repository or APK source.

## Build
GitHub Actions builds the Android release variant on pushes to main and on manual dispatch. The current workflow uploads an **unsigned** release APK artifact. A permanent, privately backed-up signing key must be configured before publishing production updates.

## Current implementation status
The first commit establishes the Android app shell and UI foundation. The VPN transport engine, verified panel-feed parsing, server health checks, and signed production packaging are not yet integrated. The UI intentionally does not claim a VPN connection is active until a real transport engine is wired and tested.
