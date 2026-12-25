import { mnemonicNew, mnemonicToPrivateKey, mnemonicValidate } from '@ton/crypto';
import { WalletContractV4, Address } from '@ton/ton';

export type CreatedWallet = {
  address: string;
  publicKeyHex: string;
  mnemonic: string[];
  walletVersion: 'v4R2';
  workchain: 0;
};

export type RestoredWallet = Omit<CreatedWallet, 'mnemonic'>;

function bytesToHex(bytes: Uint8Array): string {
  return Array.from(bytes, b => b.toString(16).padStart(2, '0')).join('');
}

/**
 * Generates a TON mnemonic and derives a standard Wallet V4R2 address.
 * The mnemonic is returned only to the caller and must never be logged or uploaded.
 */
export async function createTonWallet(): Promise<CreatedWallet> {
  const mnemonic = await mnemonicNew(24);
  const keyPair = await mnemonicToPrivateKey(mnemonic);
  const wallet = WalletContractV4.create({ workchain: 0, publicKey: keyPair.publicKey });
  return {
    address: wallet.address.toString({ urlSafe: true, bounceable: false }),
    publicKeyHex: bytesToHex(keyPair.publicKey),
    mnemonic,
    walletVersion: 'v4R2',
    workchain: 0
  };
}

/**
 * Restores a standard TON Wallet V4R2 from a 24-word mnemonic.
 * This implementation currently supports the standard mnemonic flow without a
 * custom password/HD derivation path.
 */
export async function restoreTonWallet(words: string[]): Promise<RestoredWallet> {
  const normalized = words.map(x => x.trim().toLowerCase()).filter(Boolean);
  if (normalized.length !== 24) throw new Error('Enter exactly 24 recovery words.');
  if (!(await mnemonicValidate(normalized))) throw new Error('Recovery phrase is invalid.');
  const keyPair = await mnemonicToPrivateKey(normalized);
  const wallet = WalletContractV4.create({ workchain: 0, publicKey: keyPair.publicKey });
  return {
    address: wallet.address.toString({ urlSafe: true, bounceable: false }),
    publicKeyHex: bytesToHex(keyPair.publicKey),
    walletVersion: 'v4R2',
    workchain: 0
  };
}

export function normalizeTonAddress(value: string): string {
  return Address.parse(value.trim()).toString({ urlSafe: true, bounceable: false });
}
