# M.Q.Wallet

Non-custodial TON wallet project foundation for Android and Web.

> This repository is a development foundation, not a production-ready wallet. Mainnet transfers, secure key custody, TON Connect wallet-provider behavior, swap, staking, NFT actions, market aggregation, and security review must be implemented and tested before public release.

## Project layout
- `android/`: Kotlin + Jetpack Compose Android app.
- `web/`: React + TypeScript web wallet.
- `docs/`: architecture, security, feature acceptance criteria.
- `shared/`: specifications for cross-platform TON behavior.

## Build
### Web
```bash
cd web
npm install
npm run dev
```

### Android
Open `android/` in Android Studio and sync Gradle. Use JDK 17.

## Release signing
The Android release signing values are intentionally blank in `android/app/build.gradle`.
Do not commit the keystore or passwords. For CI, use GitHub Actions Secrets and decode the keystore into the runner at build time.

## Mainnet safety
Do not use real funds until:
1. wallet derivation and recovery vectors are verified against TON standards;
2. transaction serialization and signing are independently tested;
3. key storage and backup flows pass security review;
4. TON Connect requests are validated and displayed accurately;
5. all integrations have live-provider tests and failure handling.


Current stage: browser wallet core plus read-only TON Mainnet/Testnet balance and basic activity. See `docs/SECURITY_AUDIT_PRELIMINARY.md`; this is not a third-party audit and is not production-ready.

Stage 05 adds CI test/build checks, a dependency vulnerability audit workflow, CycloneDX SBOM generation, and a threat model. Run the GitHub workflows before treating the reports as current.
