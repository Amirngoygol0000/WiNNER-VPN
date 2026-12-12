# WiNNER VPN

Android VPN client project. The repository is being rebuilt around a small, auditable
application layer and the upstream Xray engine.

## Engineering principles

- Use Android's `VpnService` permission and lifecycle correctly; never present a UI
  connection state as proof that a tunnel is active.
- Keep VLESS share links and subscription contents out of source control, build logs,
  crash reports, analytics, and public CI artifacts.
- Store imported configuration collections encrypted with an Android Keystore-backed
  AES-256-GCM key. The key is non-exportable and ciphertext is stored locally.
- Pin and review native engine versions; do not silently download executable code at
  runtime.
- Make connection, disconnection, revocation, and network-change paths explicit and
  testable.

## Current implementation status

This branch introduces the encrypted local configuration vault. It does **not** yet
claim that an end-to-end VPN tunnel is implemented. The native Xray integration,
VpnService packet hand-off, connection-state reporting, and device-level connectivity
tests must be completed and verified before a release APK can be called production-ready.

## Build

Open the project in Android Studio or run the repository's GitHub Actions workflow.
No private VLESS configuration file is required to build the application.
