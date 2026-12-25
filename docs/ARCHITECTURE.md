# Architecture

## Security model
M.Q.Wallet is intended to be non-custodial. The user's mnemonic/private key must remain under user control and must never be sent to application servers, analytics, crash reporting, or price providers.

## Components
- Wallet core: mnemonic handling, key derivation, address generation, signing.
- Chain data: account state, transactions, Jettons, NFTs, DNS.
- Transaction review: destination, amount, attached TON, fees, decoded operation, risk warnings.
- Connect provider: TON Connect wallet-side protocol.
- Market data: multiple independent market sources, timestamps, liquidity and confidence metadata.
- DeFi adapters: swap and staking providers.
- Android security: Android Keystore-backed encryption and biometric/PIN gate.
- Web security: Web Crypto, IndexedDB, strict CSP, dependency minimization.

## Market price policy
Never average unrelated or stale prices blindly. For each asset:
- identify it by master/contract address, not ticker alone;
- collect source price, timestamp, pair, liquidity and volume;
- reject stale/outlier observations;
- show source coverage and last-updated time;
- distinguish indicative price from executable swap quote;
- if sources disagree materially, show a warning rather than a false precise price.

## Integration rule
Every external integration must have a provider adapter, timeout, retry policy, rate-limit handling, schema validation, and a user-visible unavailable state. Never fake success.
