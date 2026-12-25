import { useEffect, useState } from 'react'
import { createTonWallet, restoreTonWallet, type CreatedWallet, type RestoredWallet } from './services/walletCore'
import { hasSavedWallet, loadMnemonic, saveMnemonic } from './services/secureVault'
import { getRecentTonTransactions, getTonBalance, type TonNetwork, type TonTransactionSummary } from './services/tonRpc'

type WalletView = { address: string; publicKeyHex: string; walletVersion: string; workchain: number }

export default function App() {
  const [tab, setTab] = useState('Overview')
  const [wallet, setWallet] = useState<WalletView | null>(null)
  const [phrase, setPhrase] = useState<string[]>([])
  const [words, setWords] = useState('')
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [hasVault, setHasVault] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [network, setNetwork] = useState<TonNetwork>('mainnet')
  const [balance, setBalance] = useState<string | null>(null)\n  const [transactions, setTransactions] = useState<TonTransactionSummary[]>([])\n  const [rpcBusy, setRpcBusy] = useState(false)\n  const [rpcError, setRpcError] = useState('')

  useEffect(() => { hasSavedWallet().then(setHasVault).catch(() => setHasVault(false)) }, [])

  async function create() {
    setBusy(true); setError(''); setNotice('')
    try {
      const result: CreatedWallet = await createTonWallet()
      setWallet(result); setPhrase(result.mnemonic); setTab('Backup')
    } catch (e) { setError(e instanceof Error ? e.message : 'Wallet creation failed.') }
    finally { setBusy(false) }
  }

  async function restore() {
    setBusy(true); setError(''); setNotice('')
    try {
      const result: RestoredWallet = await restoreTonWallet(words.split(/\s+/))
      setWallet(result); setPhrase(words.trim().toLowerCase().split(/\s+/)); setTab('Save wallet')
    } catch (e) { setError(e instanceof Error ? e.message : 'Wallet recovery failed.') }
    finally { setBusy(false) }
  }

  async function persist() {
    setBusy(true); setError(''); setNotice('')
    try {
      if (password !== confirm) throw new Error('Passwords do not match.')
      await saveMnemonic(phrase, password)
      setHasVault(true); setNotice('Encrypted local vault saved. Keep your recovery phrase offline.')
      setTab('Overview'); setPhrase([]); setWords(''); setPassword(''); setConfirm('')
    } catch (e) { setError(e instanceof Error ? e.message : 'Could not save wallet.') }
    finally { setBusy(false) }
  }

  async function unlock() {
    setBusy(true); setError(''); setNotice('')
    try {
      const mnemonic = await loadMnemonic(password)
      const restored = await restoreTonWallet(mnemonic)
      setWallet(restored); setPassword(''); setNotice('Wallet unlocked locally.')
    } catch (e) { setError(e instanceof Error ? e.message : 'Unlock failed.') }
    finally { setBusy(false) }
  }

  async function refreshChainData() {
    if (!wallet) { setRpcError('ابتدا کیف پول را بسازید یا بازیابی کنید.'); return }
    setRpcBusy(true); setRpcError('')
    try {
      const [nextBalance, nextTransactions] = await Promise.all([
        getTonBalance(wallet.address, network),
        getRecentTonTransactions(wallet.address, network, 10)
      ])
      setBalance(nextBalance)
      setTransactions(nextTransactions)
    } catch (e) {
      setRpcError(e instanceof Error ? e.message : 'خطا در دریافت اطلاعات شبکه TON.')
    } finally { setRpcBusy(false) }
  }

  const tabs = ['Overview','Assets','Swap','Stake','NFT','DApps','Activity','Settings']
  return <main className="shell">
    <header><div className="brand"><span className="mark">MQ</span><div><b>M.Q.Wallet</b><small>TON · NON-CUSTODIAL</small></div></div><span className="network">TON · WALLET CORE</span></header>
    <section className="hero">
      <div><p className="eyebrow">YOUR ASSETS. YOUR CONTROL.</p><h1>A smarter home<br/>for your TON assets.</h1><p className="muted">Create or recover a standard TON Wallet V4R2. Your recovery phrase is processed locally in this browser.</p>
      <div className="actions"><button disabled={busy} onClick={create}>Create wallet</button><button className="secondary" onClick={()=>setTab('Restore wallet')}>Restore wallet</button></div></div>
      <aside className="balance"><small>WALLET ADDRESS</small><strong>{wallet ? `${wallet.address.slice(0,8)}…${wallet.address.slice(-8)}` : '—'}</strong><p>{wallet ? 'Wallet derived locally · read-only balance lookup available' : 'No wallet loaded'}</p><div className="line"/></aside>
    </section>
    <nav>{tabs.map(x=><button className={tab===x?'selected':''} onClick={()=>setTab(x)} key={x}>{x}</button>)}</nav>
    <section className="panel"><h2>{tab}</h2>
      {error && <div className="notice error">{error}</div>}{notice && <div className="notice">{notice}</div>}
      {tab==='Backup' && <div className="vault"><div className="notice danger">Write these 24 words on paper and store them offline. Anyone with this phrase can control the wallet. Never share it.</div><div className="words">{phrase.map((w,i)=><div key={i}><b>{i+1}.</b> {w}</div>)}</div><button onClick={()=>setTab('Save wallet')}>I backed up my recovery phrase</button></div>}
      {tab==='Save wallet' && <div className="vault"><p className="muted">Encrypt the recovery phrase in this browser's local IndexedDB vault. Choose a unique password of at least 12 characters.</p><label>Vault password<input type="password" autoComplete="new-password" value={password} onChange={e=>setPassword(e.target.value)}/></label><label>Confirm password<input type="password" autoComplete="new-password" value={confirm} onChange={e=>setConfirm(e.target.value)}/></label><button disabled={busy || password.length<12 || !confirm} onClick={persist}>{busy?'Saving…':'Save encrypted wallet'}</button></div>}
      {tab==='Restore wallet' && <div className="vault"><p className="muted">Enter your 24-word TON recovery phrase. It is processed locally and is not sent to a server by this code.</p><label>Recovery phrase<textarea rows={4} value={words} onChange={e=>setWords(e.target.value)} placeholder="word1 word2 … word24"/></label><button disabled={busy || words.trim().split(/\s+/).length!==24} onClick={restore}>{busy?'Checking…':'Recover wallet'}</button></div>}
      {tab==='Overview' && <div className="vault">
        {wallet ? <><p className="muted">Wallet V4R2 · Workchain {wallet.workchain}</p><div className="address">{wallet.address}</div><p className="muted">Public key: {wallet.publicKeyHex}</p>
          <label>TON network<select value={network} onChange={e=>{setNetwork(e.target.value as TonNetwork);setBalance(null);setTransactions([])}}><option value="mainnet">Mainnet</option><option value="testnet">Testnet</option></select></label>
          <button disabled={rpcBusy} onClick={refreshChainData}>{rpcBusy?'Loading…':'Refresh TON balance & activity'}</button>
          {rpcError && <div className="notice error">{rpcError}</div>}
          <div className="notice">Network: {network.toUpperCase()} · Balance: {balance === null ? 'Not loaded' : `${balance} TON`}</div>
          <h3>Recent transactions</h3>
          {transactions.length===0 ? <p className="muted">No transactions loaded yet.</p> : transactions.map(tx=><div className="address" key={`${tx.lt}-${tx.hash}`}><b>{tx.direction.toUpperCase()}</b> · {tx.amountTon ?? 'Amount unavailable'} TON<br/><small>LT {tx.lt} · {new Date(tx.timestamp*1000).toLocaleString()}</small><br/><small>{tx.hash}</small></div>)}
        </> : <p className="muted">No wallet is currently loaded.</p>}
        {hasVault && <><label>Vault password<input type="password" value={password} onChange={e=>setPassword(e.target.value)} autoComplete="current-password"/></label><button disabled={busy || !password} onClick={unlock}>{busy?'Unlocking…':'Unlock saved wallet'}</button></>}
      </div>}
      {['Assets','Swap','Stake','NFT','DApps','Activity','Settings'].includes(tab) && <div className="notice">Wallet key generation and local encrypted vault are implemented. This feature still needs its live TON provider and transaction integration before it can operate.</div>}
    </section>
    <footer>Never enter a real recovery phrase into a build you have not independently verified. Protect your recovery phrase offline.</footer>
  </main>
}
