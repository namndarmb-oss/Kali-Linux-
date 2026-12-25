import { describe, expect, it } from 'vitest';
import { createTonWallet, restoreTonWallet, normalizeTonAddress } from './walletCore';

describe('TON wallet core', () => {
  it('creates a 24-word V4R2 wallet and restores the same address', async () => {
    const created = await createTonWallet();
    expect(created.mnemonic).toHaveLength(24);
    expect(created.walletVersion).toBe('v4R2');
    expect(created.workchain).toBe(0);
    const restored = await restoreTonWallet(created.mnemonic);
    expect(restored.address).toBe(created.address);
    expect(restored.publicKeyHex).toBe(created.publicKeyHex);
  });

  it('rejects a phrase with the wrong number of words', async () => {
    await expect(restoreTonWallet(['only', 'two'])).rejects.toThrow(
      'Enter exactly 24 recovery words.'
    );
  });

  it('normalizes a valid TON address consistently', async () => {
    const created = await createTonWallet();
    expect(normalizeTonAddress(created.address)).toBe(created.address);
  });
});
