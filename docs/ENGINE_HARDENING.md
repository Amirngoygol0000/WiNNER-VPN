# WiNNER VPN engine hardening review

This review and patch were prepared against the original `WiNNER-VPN-work-in-progress.zip` source tree, not the reduced source currently present on this branch.

## Confirmed existing engine components

- Android `VpnService` implementation: `WinnerVpnService.kt`
- Xray process launcher: `XrayLauncher.kt`
- VLESS-to-Xray JSON composer: `XrayConfigComposer.kt`
- Connection orchestration and SOCKS/HTTP verification: `ConnectionManager.kt`, `TunnelVerifier.kt`
- hev TUN-to-SOCKS JNI bridge: `hev/htproxy/TProxyService.java`
- Bundled native Xray executables for arm64-v8a and x86_64; hev shared libraries for arm64-v8a, armeabi-v7a, x86 and x86_64.

The Xray files were inspected as Android PIE ELF executables, not ordinary shared libraries. The current launcher uses `ProcessBuilder` to execute them.

## Hardening changes prepared

1. VPN mode no longer reports CONNECTED after only the local Xray SOCKS check. It waits up to eight seconds for the VPN service to confirm both TUN and hev startup, otherwise it stops the service and fails closed.
2. VPN service startup now handles exceptions and a null TUN interface, does not silently swallow failure to exclude the app UID from its own VPN, closes an unclaimed detached file descriptor, handles user revocation, and removes the temporary hev config on stop.
3. Fixed ALPN serialization: each comma-separated protocol is now emitted as a separate JSON string. Added a regression test for `h2,http/1.1`.

## Verification status

- ZIP integrity: passed.
- Android manifest XML parse: passed.
- Standalone Kotlin compile and execution of the VLESS parser + Xray composer ALPN regression check: passed.
- Full Gradle Android build and unit test suite: not run; this execution environment could not resolve `services.gradle.org` (DNS/network unavailable).
- Device-level TUN/hev and external VLESS connection: not yet tested on a physical Android device.

## Integration warning

The current GitHub branch is a reduced starter project and does not contain the full engine source tree listed above. This patch is therefore stored as a review artifact; it must be applied to the full source archive before claiming the engine fixes are integrated into the GitHub app build. No credentials or VLESS links are included.
