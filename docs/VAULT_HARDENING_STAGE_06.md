# Stage 06 — Local Vault Hardening
Date: 2026-12-20

## Changes
- Added explicit vault record version 2.
- Added AES-GCM additional authenticated data (AAD) binding ciphertext to the app, vault ID, and format version.
- Kept a legacy v1 read path for vaults created by earlier project builds; new saves use v2.
- Added strict structural checks for salt, IV, ciphertext, record ID, and version.
- Added mnemonic shape validation before encryption and after decryption.
- Ensured IndexedDB connections close in `finally` blocks.
- Added transaction-abort handling and a blocked database-open error.
- Fixed a malformed literal newline sequence in `App.tsx`.

## Security notes
- PBKDF2-HMAC-SHA-256 remains at 310,000 iterations. This is not a guarantee against offline password guessing.
- Browser XSS, malicious extensions, compromised devices, and browser memory inspection remain material threats.
- IndexedDB deletion does not guarantee forensic erasure.
- The legacy v1 format is supported for compatibility; a successful unlock does not automatically rewrite it as v2. A future explicit migration should be tested.

## Validation status
Tests have been updated but not executed in this environment. Run `npm test` and `npm run build` from `web/` in GitHub Actions or a trusted local development environment.
No independent cryptographic audit has been performed.
