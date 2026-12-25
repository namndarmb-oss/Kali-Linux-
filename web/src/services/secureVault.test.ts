import 'fake-indexeddb/auto';
import { beforeEach, describe, expect, it } from 'vitest';
import { deleteSavedWallet, hasSavedWallet, loadMnemonic, saveMnemonic } from './secureVault';

const phrase = Array.from({ length: 24 }, (_, i) => `testword${i + 1}`);
const password = 'a-long-test-password-123';

describe('encrypted local vault', () => {
  beforeEach(async () => { await deleteSavedWallet(); });

  it('stores and decrypts the same mnemonic with the correct password', async () => {
    await saveMnemonic(phrase, password);
    expect(await hasSavedWallet()).toBe(true);
    await expect(loadMnemonic(password)).resolves.toEqual(phrase);
  });

  it('rejects a password shorter than 12 characters', async () => {
    await expect(saveMnemonic(phrase, 'short')).rejects.toThrow(
      'Use a vault password with at least 12 characters.'
    );
  });

  it('rejects a phrase that is not exactly 24 words', async () => {
    await expect(saveMnemonic(['one', 'two'], password)).rejects.toThrow(
      'A valid 24-word recovery phrase is required.'
    );
  });

  it('does not decrypt with an incorrect password', async () => {
    await saveMnemonic(phrase, password);
    await expect(loadMnemonic('a-different-password-456')).rejects.toThrow(
      'Incorrect password or damaged encrypted vault.'
    );
  });

  it('reports a missing vault', async () => {
    await expect(loadMnemonic(password)).rejects.toThrow('No locally saved wallet was found.');
  });

  it('deletes the saved vault', async () => {
    await saveMnemonic(phrase, password);
    await deleteSavedWallet();
    expect(await hasSavedWallet()).toBe(false);
  });
});
