# M.Q.Wallet — Threat Model (Stage 05)
Date: 2026-12-20
Scope: current browser wallet foundation and read-only RPC features.

## Assets
- Recovery phrase and derived private key.
- Encrypted local vault record and vault password.
- Wallet address and public key.
- Transaction and balance display integrity.
- Build/release artifacts and dependency integrity.

## Trust boundaries
1. Browser page ↔ browser storage (IndexedDB).
2. Browser page ↔ TON Center RPC over HTTPS.
3. Source repository ↔ npm registry dependencies.
4. Developer workstation ↔ GitHub Actions runner/artifacts.
5. User ↔ recovery phrase backup and local device.

## Threats and controls
| Threat | Current exposure | Required controls |
|---|---|---|
| Same-origin XSS reads unlocked mnemonic | High impact; browser page handles plaintext | Strict CSP, no untrusted HTML, dependency review, minimize scripts, security testing |
| Malicious browser extension/device compromise | Outside app's complete control | User guidance; Android Keystore isolation; never claim browser vault protects compromised devices |
| Weak/reused vault password | Offline guessing against encrypted record | Minimum length currently enforced; add password strength guidance and memory-hard KDF review |
| IndexedDB tampering/corruption | Decryption failure or malformed records | Validate record schema, add corruption tests, version records |
| RPC outage/rate-limit/manipulation | Incorrect/unavailable displayed data | HTTPS, source/time labels, retry/backoff, independent providers for critical decisions |
| Dependency compromise | Malicious package code can access secrets | Lockfile, audit, SBOM, provenance review, minimize dependencies |
| Compromised CI/release artifact | Modified wallet binary | Protected branches, reviewed workflow changes, signed releases and reproducible build work |
| Clipboard/screenshot/backup leakage | Phrase may be exposed outside app | No automatic clipboard; explicit warnings; secure backup UX |

## Out of scope / not yet implemented
- Transaction signing and broadcasting.
- Jetton and NFT parsing/transfers.
- TON Connect dApp request validation.
- Android secure key custody.
- Swap/staking/multisig.
- Third-party penetration testing.

## Security conclusion
The present app is not suitable for storing valuable assets. The threat model is a planning artifact, not proof that listed controls have been implemented.
