# M.Q.Wallet — Preliminary Security Review
Date: 2026-12-20
Scope: source-level review of the current web wallet foundation and read-only TON RPC integration.
Status: preliminary internal review only; **not an independent third-party audit** and not a production security certification.

## Findings

### High — Browser wallet secrets remain exposed to the browser execution environment
The mnemonic is decrypted in the web page when unlocking. Any successful same-origin XSS, malicious browser extension, compromised dependency, or hostile injected script could potentially read it while in memory. AES-GCM encryption at rest does not protect against a compromised running page.
**Mitigation:** strict CSP, dependency pinning and review, no third-party scripts, output encoding, secure deployment, and preferably use the Android Keystore-backed implementation for stronger platform isolation. Do not store meaningful funds in this web build.

### Medium — PBKDF2 password hardening is not a complete vault security design
The vault uses PBKDF2-HMAC-SHA-256 with 310,000 iterations and AES-256-GCM. This is a reasonable baseline, but there is no independent cryptographic review, password-strength estimator, migration/versioning strategy, or recovery/backup UX verification.
**Mitigation:** version the vault record, test tamper/wrong-password cases, benchmark KDF on supported devices, and consider a memory-hard KDF after compatibility and dependency review.

### Medium — RPC data is untrusted and may be unavailable or rate-limited
The new reader uses public TON Center endpoints unless `VITE_TONCENTER_API_KEY` is configured. Public endpoints can rate-limit, fail, or return stale data. A Vite environment key is bundled into the client and is not secret.
**Mitigation:** use a rate-limited proxy for production, show data source/network and refresh time, validate responses, and never treat RPC display data as proof of payment.

### Medium — Transaction summary classification is indicative
The activity view is a lightweight summary. It does not fully decode internal messages, Jetton/NFT operations, bounced messages, compute/action phases, or transaction traces.
**Mitigation:** label this as basic TON activity only. Do not use it for accounting or payment verification.

### Low — Local vault lifecycle and browser support need additional hardening
IndexedDB cleanup on every exceptional path, multi-tab coordination, browser storage eviction, and secure deletion guarantees are not fully addressed. Browser storage deletion cannot guarantee forensic erasure.
**Mitigation:** add robust transaction cleanup, explicit export/backup checks, and document that deleting the vault does not erase previously backed-up phrases or guarantee physical overwrite.

## Checks performed in this stage
- Reviewed wallet generation/recovery and local vault source.
- Added a read-only TON balance and recent-transaction client for Mainnet/Testnet.
- No private key or mnemonic is sent to the RPC service by the new read-only functions.
- No transaction signing, broadcasting, Jetton transfer, NFT transfer, swap, staking, or TON Connect provider is implemented by this stage.

## Required before real funds
1. Independent third-party audit of key derivation, vault, signing, transaction building, and Android secure storage.
2. Automated tests with published TON test vectors and adversarial tests.
3. Dependency/SBOM and vulnerability scan.
4. Android Keystore implementation and review.
5. Mainnet/Testnet integration tests, including bounce, failure, fee, and replay/duplicate handling.
6. A documented incident response and recovery procedure.

## Important
This review does not certify the wallet as secure. Do not use this build to store or transfer valuable assets.
