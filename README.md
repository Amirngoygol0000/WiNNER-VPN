# WiNNER VPN

A native Android VPN client with a premium dark, dimensional interface.

## UI foundation
- Animated neon-red core, layered glow and depth effects.
- WiNNER Smart Connect, WiNNER Country Select and WiNNER Multi-Location modes.
- Dedicated Home, Locations, Activity and Settings screens.
- UI clearly distinguishes visual scaffolding from a live VPN connection.

## Build
GitHub Actions runs `:app:assembleRelease` on pushes to `main` and manual dispatch. The current workflow produces an **unsigned** APK artifact.

## Release blockers
- Integrate and validate the VLESS transport engine and panel-feed parser.
- Replace placeholder location entries with verified, live server inventory.
- Add the Android VpnService permission/foreground-service lifecycle and test real traffic routing.
- Configure a permanent signing key through GitHub Actions secrets and produce a signed APK.
- Test connection, reconnect, DNS, IPv4/IPv6 behavior, and failure recovery.

No provider passwords, UUIDs, subscription tokens, or signing secrets belong in source control or in the APK source.
