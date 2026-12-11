# WiNNER VPN

Native Android VPN client foundation with a premium dimensional UI.

## Implemented
- Animated neon-red core and layered depth effects.
- Home, WiNNER Country Select, Activity and Settings screens.
- WiNNER Smart Connect, WiNNER Country Select and WiNNER Multi-Location UI modes.
- Generic VLESS URI parsing and base64 subscription decoding.
- Unit tests for VLESS WebSocket/TLS parsing and base64 feed decoding.

## Build
GitHub Actions runs Android release compilation and unit tests on pushes to `main`.

## Remaining release requirements
- Integrate a maintained Xray-based transport core and Android VpnService/TUN lifecycle.
- Validate feed ownership and rotate any previously exposed subscription credentials before adding new feed URLs.
- Replace sample location labels with live, verified server inventory.
- Configure a permanent signing key through GitHub Actions secrets and produce a signed APK.
- Test real traffic routing, reconnect, DNS, IPv4/IPv6 behavior, and failure recovery.

No provider passwords, UUIDs, subscription tokens, or signing secrets belong in source control or in the APK source.
