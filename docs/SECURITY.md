# Security notes

## Configuration data

Imported VLESS links are credentials: anyone who obtains a link may be able to use the
corresponding endpoint. Never commit real links, CSV exports, subscription URLs, access
tokens, signing keys, or passwords to this public repository.

The app-side configuration vault uses AES-256-GCM. Its key is generated in Android
Keystore and is not exported by the application. The serialized collection is stored
as authenticated ciphertext in private app preferences. The format is versioned so a
future migration can be explicit.

## Logging

Do not log configuration strings, UUIDs, subscription URLs, decrypted payloads, or
native engine request bodies. Diagnostics should contain only non-sensitive status
codes and sanitized error categories.

## Release gate

A successful Gradle build is not proof of a working VPN. Release approval requires
native-engine integration tests, VpnService lifecycle tests, traffic-routing checks,
DNS behavior checks, revocation handling, and testing on physical Android devices.
