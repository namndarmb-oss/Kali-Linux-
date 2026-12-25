# Implementation status — 2026-12-20

## Implemented in this increment
- TON Wallet V4R2 mnemonic generation using `@ton/crypto`.
- 24-word mnemonic validation and recovery.
- Local address and public-key derivation.
- Browser-side encrypted mnemonic vault using PBKDF2-HMAC-SHA-256 and AES-256-GCM.
- IndexedDB persistence; mnemonic is not sent to an application server by these modules.
- Web UI for create, backup display, restore, encrypt/save, and unlock.

## Still not production-complete
- Independent cryptographic/security audit and test vectors.
- Android wallet engine and Android Keystore vault.
- TON RPC account state, balances and transaction history.
- TON transfer construction, fee estimation, signing and broadcast.
- Jetton and NFT transfers.
- TON Connect wallet-provider implementation.
- Swap execution adapters, staking adapters, multisig, DNS, notifications and revenue systems.
- Multi-source market-data validation against live source schemas and executable quotes.

Do not use real funds until independent review and end-to-end testing are complete.


## Stage 03 — Read-only TON network access (2026-12-20)
- Added Mainnet/Testnet TON Center read-only client.
- Added balance and basic recent TON transaction display in Overview.
- Added preliminary source-level security review: `SECURITY_AUDIT_PRELIMINARY.md`.
- Not implemented: sending/signing, Jettons, NFTs, swap, staking, TON Connect, Android wallet core.
- Public RPC endpoints may rate-limit. A Vite API key is public in the browser bundle and must not be treated as a secret.
- This is not a third-party independent audit or production approval.


## Stage 04 — Automated test coverage and source correction (2026-12-20)
- Added Vitest test suites for wallet generation/recovery/address normalization and encrypted vault lifecycle.
- Fixed malformed newline escape sequences in `App.tsx` that would break parsing.
- Added `docs/TESTING_AND_AUDIT_STAGE_04.md`.
- Tests are authored but not executed here; install dependencies and run `npm test` and `npm run build` from `web/`.
- Official external test-vector verification and independent third-party audit remain outstanding.


## Stage 05 — Dependency audit pipeline and threat model (2026-12-20)
- Web CI now runs automated tests and production build.
- Added dependency audit workflow with `npm audit --audit-level=high`.
- Added CycloneDX SBOM generation in GitHub Actions.
- Added dependency security/SBOM guidance and current limitations.
- Added a threat model for the browser wallet, vault, RPC, dependencies, and CI.
- No live npm audit or SBOM has been produced in this environment. CI must run to generate current results.
- No third-party audit has been performed.


## Stage 06 — Browser vault hardening (2026-12-20)
- Added versioned AES-GCM vault records with authenticated additional data for new saves.
- Added strict record and mnemonic format validation.
- Added IndexedDB cleanup in finally blocks and transaction abort handling.
- Preserved legacy v1 read compatibility.
- Fixed a malformed newline escape in App.tsx.
- Updated vault tests for malformed mnemonic input.
- Tests/build remain unexecuted here; independent third-party audit remains outstanding.

## Stage 07 — Testnet signing preparation (2026-12-25)
- Added local Wallet V4R2 Testnet-only signed transfer BOC builder.
- Added destination/amount validation, 0.01–0.5 TON development cap, seqno retrieval, and Mainnet refusal.
- BOC is returned locally and is not broadcast.
- Added safety guard tests and stage documentation.
- Transfer UI, broadcasting, fee estimation, confirmation tracking, and Android signing are not implemented.
- Tests/build have not been run here; independent audit remains outstanding.
