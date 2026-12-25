import { describe, expect, it } from 'vitest';
import { createTestnetTransferDraft } from './tonTransfer';

const mnemonic = Array.from({ length: 24 }, (_, i) => `not-a-real-word-${i + 1}`);
const destination = 'EQAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAM9c';

describe('Testnet transfer safety guards', () => {
  it('refuses Mainnet before deriving a key', async () => {
    await expect(createTestnetTransferDraft({ mnemonic, destination, amountTon: '0.1', network: 'mainnet' }))
      .rejects.toThrow('Transfer signing is restricted to TON Testnet');
  });
  it('rejects malformed amounts before key derivation', async () => {
    await expect(createTestnetTransferDraft({ mnemonic, destination, amountTon: '1e3', network: 'testnet' }))
      .rejects.toThrow('Enter a positive TON amount');
  });
  it('rejects amounts outside the test-stage cap before key derivation', async () => {
    await expect(createTestnetTransferDraft({ mnemonic, destination, amountTon: '0.6', network: 'testnet' }))
      .rejects.toThrow('between 0.01 and 0.5 TON');
  });
});
