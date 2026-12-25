# Security requirements

- Never log or transmit mnemonic, seed, private key, signing payload secrets, or decrypted vault data.
- Encrypt locally stored secrets with a key protected by platform facilities.
- Android: use Android Keystore; require user authentication for sensitive operations where supported.
- Web: use Web Crypto and IndexedDB; warn that browser extensions, XSS, compromised devices and malicious injected scripts remain risks.
- Display complete transaction intent before signing.
- Validate chain, destination, amount, attached TON, payload and contract address.
- Use official TON standards and audited libraries; do not invent cryptographic primitives.
- Keep provider/API keys out of the client when they are secret.
- Perform dependency, static, dynamic and independent security reviews before mainnet launch.
- A backup/recovery flow must be tested with known test vectors.
