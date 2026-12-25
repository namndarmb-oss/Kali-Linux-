# Stage 07 — Testnet Transfer Signing Preparation
Date: 2026-12-25

## Implemented
- Added a Testnet-only Wallet V4R2 transfer draft builder.
- Validates destination address and TON decimal amount (up to 9 decimal places).
- Restricts amount to 0.01–0.5 TON for this development stage.
- Reads current Testnet seqno.
- Builds a signed transfer cell locally using PAY_GAS_SEPARATELY.
- Serializes the signed cell to Base64 BOC.
- Mainnet signing is explicitly rejected.
- The function does not broadcast the BOC.

## Critical security notes
- The mnemonic is used locally; never log it or send it to a backend.
- JavaScript cannot guarantee reliable zeroization of all secret copies. The returned secretKey byte array is cleared, but library/runtime copies may remain.
- A signed BOC is authorization to execute the specified transaction while valid. Do not share it publicly.
- The amount cap is a development guard, not a fee estimate or guarantee of sufficient balance.
- Seqno may change before broadcast; stale BOCs may fail.
- No send UI or Mainnet transfer UI has been added.

## Tests and limitations
- Added guards for Mainnet rejection, malformed amount, and amount cap.
- Tests are authored but not executed in this environment.
- Valid mnemonic signing, BOC parsing, live Testnet broadcast, fee estimation, and confirmation tracking remain outstanding.
- Independent third-party audit has not been performed.

Do not use this feature with valuable assets. Use only test wallets and Testnet tokens.
