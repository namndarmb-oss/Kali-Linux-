export type MarketQuote = {
  source: string;
  pairAddress?: string;
  priceUsd: number;
  liquidityUsd?: number;
  volume24hUsd?: number;
  updatedAt: number;
  url?: string;
};

export type AggregatedPrice = {
  assetAddress: string;
  symbol: string;
  quotes: MarketQuote[];
  medianUsd: number | null;
  minUsd: number | null;
  maxUsd: number | null;
  spreadPercent: number | null;
  confidence: 'high' | 'medium' | 'low' | 'unavailable';
  updatedAt: number | null;
  warning: string | null;
};

const TON_NETWORK = 'ton';
const STON_API = 'https://api.ston.fi';
const DEXSCREENER_API = 'https://api.dexscreener.com';
const GECKOTERMINAL_API = 'https://api.geckoterminal.com/api/v2';

function num(value: unknown): number | undefined {
  const n = typeof value === 'string' ? Number(value) : typeof value === 'number' ? value : NaN;
  return Number.isFinite(n) && n > 0 ? n : undefined;
}

async function json<T>(url: string, timeoutMs = 9000): Promise<T> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    const response = await fetch(url, { signal: controller.signal, headers: { accept: 'application/json' } });
    if (!response.ok) throw new Error(`${response.status} ${response.statusText}`);
    return await response.json() as T;
  } finally {
    clearTimeout(timer);
  }
}

function median(values: number[]): number | null {
  if (!values.length) return null;
  const sorted = [...values].sort((a,b) => a-b);
  const mid = Math.floor(sorted.length/2);
  return sorted.length % 2 ? sorted[mid] : (sorted[mid-1] + sorted[mid]) / 2;
}

function dexScreenerQuotes(payload: any): MarketQuote[] {
  const pairs = Array.isArray(payload?.pairs) ? payload.pairs : [];
  return pairs.filter((p:any) => (p.chainId || '').toLowerCase() === TON_NETWORK)
    .map((p:any): MarketQuote | null => {
      const priceUsd = num(p.priceUsd);
      if (!priceUsd) return null;
      return {
        source: `DexScreener/${p.dexId || 'DEX'}`,
        pairAddress: p.pairAddress,
        priceUsd,
        liquidityUsd: num(p.liquidity?.usd),
        volume24hUsd: num(p.volume?.h24),
        updatedAt: num(p.pairCreatedAt) || Date.now(),
        url: p.url
      };
    }).filter((q:MarketQuote | null): q is MarketQuote => q !== null);
}

function geckoQuotes(payload: any): MarketQuote[] {
  const pools = Array.isArray(payload?.data) ? payload.data : [];
  return pools.map((p:any): MarketQuote | null => {
    const a = p.attributes || {};
    const priceUsd = num(a.base_token_price_usd) || num(a.quote_token_price_usd);
    if (!priceUsd) return null;
    return {
      source: `GeckoTerminal/${a.dex_name || 'TON DEX'}`,
      pairAddress: a.address,
      priceUsd,
      liquidityUsd: num(a.reserve_in_usd),
      volume24hUsd: num(a.volume_usd?.h24),
      updatedAt: a.updated_at ? Date.parse(a.updated_at) : Date.now(),
      url: a.pool_created_at ? `https://www.geckoterminal.com/ton/pools/${a.address}` : undefined
    };
  }).filter((q:MarketQuote | null): q is MarketQuote => q !== null);
}

/**
 * Collects independent market observations for a TON asset.
 * The asset must be identified by its master contract address; ticker symbols are not identifiers.
 * This returns indicative market data, never a guaranteed executable swap price.
 */
export async function getTonAssetPrice(assetAddress: string, symbol: string): Promise<AggregatedPrice> {
  const address = assetAddress.trim();
  if (!address) throw new Error('A Jetton master contract address is required.');
  const jobs: Promise<MarketQuote[]>[] = [
    json<any>(`${DEXSCREENER_API}/latest/dex/tokens/${encodeURIComponent(address)}`)
      .then(dexScreenerQuotes),
    json<any>(`${GECKOTERMINAL_API}/networks/ton/tokens/${encodeURIComponent(address)}/pools?page=1`)
      .then(geckoQuotes),
    // STON.fi is queried independently; its raw API response is retained as a source observation
    // only when it can be safely associated with the exact contract address.
    json<any>(`${STON_API}/v1/assets/${encodeURIComponent(address)}`)
      .then((asset:any) => {
        const price = num(asset?.dex_price_usd) || num(asset?.price_usd);
        return price ? [{
          source: 'STON.fi',
          priceUsd: price,
          liquidityUsd: num(asset?.liquidity_usd),
          volume24hUsd: num(asset?.volume_24h_usd),
          updatedAt: Date.now(),
          url: `https://ston.fi`
        }] : [];
      })
  ];

  const settled = await Promise.allSettled(jobs);
  const quotes = settled.flatMap(x => x.status === 'fulfilled' ? x.value : []);
  const now = Date.now();
  const fresh = quotes.filter(q => q.updatedAt > 0 && now - q.updatedAt < 15 * 60_000);
  const usable = fresh.length ? fresh : quotes;
  const prices = usable.map(q => q.priceUsd).filter(Number.isFinite);
  const med = median(prices);
  const min = prices.length ? Math.min(...prices) : null;
  const max = prices.length ? Math.max(...prices) : null;
  const spread = med && min !== null && max !== null ? ((max-min)/med)*100 : null;
  const highLiquidity = usable.filter(q => (q.liquidityUsd || 0) >= 10_000).length;
  const confidence = !usable.length ? 'unavailable'
    : usable.length >= 3 && highLiquidity >= 2 && (spread ?? 100) <= 3 ? 'high'
    : usable.length >= 2 && (spread ?? 100) <= 8 ? 'medium' : 'low';

  return {
    assetAddress: address, symbol, quotes: usable, medianUsd: med, minUsd: min, maxUsd: max,
    spreadPercent: spread, confidence,
    updatedAt: usable.length ? Math.max(...usable.map(q => q.updatedAt)) : null,
    warning: !usable.length ? 'No verified market quote is currently available.'
      : spread !== null && spread > 8 ? 'Market sources disagree materially. Do not treat this indicative price as an executable quote.'
      : confidence === 'low' ? 'Limited source coverage or liquidity. Verify the swap quote before signing.' : null
  };
}
