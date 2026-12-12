# WiNNER VPN release candidate

This is an incremental review note for the full source archive. The current GitHub branch is not yet the complete Android project tree.

## Added hardening
- Monitor VPN service state after connection. If the TUN/hev service stops or permission is revoked, stop Xray and show a failed state.
- Guard startup on ABIs with a bundled Xray executable (arm64-v8a and x86_64).
- Attempt native hev cleanup after failed tunnel startup.
- Add Persian and English error messages and ABI regression tests.
- Remove release-build fallback to the debug signing key. A private release keystore must remain on the owner's own machine.

## Validation
- Incremental patch dry-run against the prior hardened source archive: passed.
- Standalone Kotlin ABI guard test: passed.
- Five VLESS fixtures (TLS/ALPN, Reality/Vision, WebSocket, gRPC, IPv6) parsed and composed; generated JSON parsed successfully.
- Android manifest and string resource XML parsed successfully.
- Native arm64 Xray and hev ELF LOAD segments show 16 KiB alignment.

## Not yet release-verified
- Full Gradle tests and APK assembly could not run because this environment could not resolve services.gradle.org.
- No real-device tunnel test has been completed on Redmi 14C.
- Throughput and latency have not yet been benchmarked.
- Configure the release keystore locally before producing a distributable signed APK.

This patch is a review artifact only. Apply it to the full source archive before building; do not treat the reduced GitHub starter tree as the full app.