import { Address, fromNano } from '@ton/core';
import { TonClient } from '@ton/ton';

export type TonNetwork = 'mainnet' | 'testnet';

export type TonTransactionSummary = {
  hash: string;
  lt: string;
  timestamp: number;
  direction: 'in' | 'out' | 'unknown';
  amountTon: string | null;
};

const ENDPOINTS: Record<TonNetwork, string> = {
  mainnet: 'https://toncenter.com/api/v2/jsonRPC',
  testnet: 'https://testnet.toncenter.com/api/v2/jsonRPC'
};

function clientFor(network: TonNetwork): TonClient {
  const apiKey = import.meta.env.VITE_TONCENTER_API_KEY?.trim();
  return new TonClient({
    endpoint: ENDPOINTS[network],
    ...(apiKey ? { apiKey } : {})
  });
}

export async function getTonBalance(addressText: string, network: TonNetwork): Promise<string> {
  const address = Address.parse(addressText);
  const balance = await clientFor(network).getBalance(address);
  return fromNano(balance);
}

export async function getRecentTonTransactions(
  addressText: string,
  network: TonNetwork,
  limit = 10
): Promise<TonTransactionSummary[]> {
  const address = Address.parse(addressText);
  const transactions = await clientFor(network).getTransactions(address, { limit });
  return transactions.map((tx) => {
    const inbound = tx.inMessage;
    const outbound = tx.outMessages.size > 0;
    const direction: TonTransactionSummary['direction'] =
      inbound ? 'in' : outbound ? 'out' : 'unknown';
    const value = inbound?.info.type === 'internal' ? inbound.info.value.coins : null;
    return {
      hash: tx.hash().toString('hex'),
      lt: tx.lt.toString(),
      timestamp: tx.now,
      direction,
      amountTon: value === null ? null : fromNano(value)
    };
  });
}

export function getTonEndpoint(network: TonNetwork): string {
  return ENDPOINTS[network];
}
