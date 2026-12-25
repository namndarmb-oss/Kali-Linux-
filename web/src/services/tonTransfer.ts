import { Address, toNano } from '@ton/core';
import { mnemonicToPrivateKey } from '@ton/crypto';
import { internal, SendMode, TonClient, WalletContractV4 } from '@ton/ton';
import type { TonNetwork } from './tonRpc';

export type TonTransferDraft = {
  network: 'testnet';
  walletAddress: string;
  destinationAddress: string;
  amountTon: string;
  seqno: number;
  signedBocBase64: string;
  warning: string;
};

const TESTNET_ENDPOINT = 'https://testnet.toncenter.com/api/v2/jsonRPC';

/** Creates a locally signed Wallet V4R2 transfer BOC. Testnet only; does not broadcast. */
export async function createTestnetTransferDraft(args: {
  mnemonic: string[];
  destination: string;
  amountTon: string;
  comment?: string;
  network: TonNetwork;
}): Promise<TonTransferDraft> {
  if (args.network !== 'testnet') {
    throw new Error('Transfer signing is restricted to TON Testnet in this development stage.');
  }
  const destination = Address.parse(args.destination.trim());
  const amount = args.amountTon.trim();
  if (!/^(?:0|[1-9]\d*)(?:\.\d{1,9})?$/.test(amount) || Number(amount) <= 0) {
    throw new Error('Enter a positive TON amount with up to 9 decimal places.');
  }
  const amountNano = toNano(amount);
  if (amountNano < toNano('0.01') || amountNano > toNano('0.5')) {
    throw new Error('For this test stage, amount must be between 0.01 and 0.5 TON.');
  }
  if (args.mnemonic.length !== 24 || args.mnemonic.some(w => !w.trim())) {
    throw new Error('A 24-word recovery phrase is required.');
  }

  const keyPair = await mnemonicToPrivateKey(args.mnemonic);
  try {
    const wallet = WalletContractV4.create({ workchain: 0, publicKey: keyPair.publicKey });
    const client = new TonClient({ endpoint: TESTNET_ENDPOINT });
    const contract = client.open(wallet);
    const seqno = await contract.getSeqno();
    const transfer = wallet.createTransfer({
      seqno,
      secretKey: keyPair.secretKey,
      sendMode: SendMode.PAY_GAS_SEPARATELY,
      timeout: Math.floor(Date.now() / 1000) + 60,
      messages: [internal({
        to: destination,
        value: amountNano,
        ...(args.comment?.trim() ? { body: args.comment.trim().slice(0, 120) } : {})
      })]
    });
    return {
      network: 'testnet',
      walletAddress: wallet.address.toString({ urlSafe: true, bounceable: false }),
      destinationAddress: destination.toString({ urlSafe: true, bounceable: false }),
      amountTon: amount,
      seqno,
      signedBocBase64: transfer.toBoc().toString('base64'),
      warning: 'Signed locally for Testnet only. This BOC has NOT been broadcast. Treat it as sensitive until submitted.'
    };
  } finally {
    keyPair.secretKey.fill(0);
  }
}
