# Stage 04 — Automated Tests and Audit Preparation
Date: 2026-12-20

## Automated tests added
- Wallet generation returns 24 words and derives Wallet V4R2.
- Restoring a newly generated phrase derives the same address and public key.
- Wrong phrase length is rejected.
- Valid address normalization is stable.
- Vault encrypt/decrypt round trip.
- Password minimum length enforcement.
- Wrong-password decryption rejection.
- Missing vault handling.
- Vault deletion behavior.

Run from `web/`:
```bash
npm install
npm test
npm run build
```

## Scope and limitations
These tests are newly authored regression tests. They are not a substitute for official TON cryptographic test vectors, property-based tests, fuzzing, code review by a separate auditor, or penetration testing. The phrase round-trip test checks internal consistency, not independent correctness of the TON derivation algorithm.

## Issues identified and fixed
- Fixed malformed literal newline sequences in `App.tsx` imports/state declarations that would prevent TypeScript parsing.
- Updated the overview text to reflect that read-only balance lookup exists.

## Remaining audit requirements
1. Verify TON mnemonic derivation against independently sourced official vectors.
2. Add tests for malformed/corrupted IndexedDB records and interrupted writes.
3. Add fuzz/property tests for address parsing and mnemonic input normalization.
4. Run dependency audit and produce an SBOM.
5. Audit Android Keystore integration once implemented.
6. Have an independent third party review cryptography, signing, transaction construction, and app threat model.

## Security status
No external audit has been performed. Tests have not been executed in this environment because npm dependency installation/build execution is not available here. Do not use with valuable mainnet funds.
