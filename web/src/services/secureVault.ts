const DB_NAME = 'mqwallet-vault';
const STORE = 'vaults';
const VAULT_ID = 'primary';
const VAULT_VERSION = 2;
const ITERATIONS = 310_000;
const MIN_PASSWORD_LENGTH = 12;

type VaultRecord = {
  id: string;
  version?: number; // missing version is the legacy v1 record
  salt: ArrayBuffer;
  iv: ArrayBuffer;
  ciphertext: ArrayBuffer;
  createdAt: number;
};

function openDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, 1);
    request.onupgradeneeded = () => {
      if (!request.result.objectStoreNames.contains(STORE)) {
        request.result.createObjectStore(STORE, { keyPath: 'id' });
      }
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error ?? new Error('Unable to open secure vault storage.'));
    request.onblocked = () => reject(new Error('Vault database upgrade is blocked by another tab.'));
  });
}

function aadFor(version: number): Uint8Array {
  return new TextEncoder().encode(`M.Q.Wallet|${VAULT_ID}|vault-v${version}`);
}

function assertRecord(value: unknown): asserts value is VaultRecord {
  if (!value || typeof value !== 'object') throw new Error('Encrypted vault record is invalid.');
  const record = value as Partial<VaultRecord>;
  const version = record.version ?? 1;
  if (record.id !== VAULT_ID || ![1, VAULT_VERSION].includes(version)) {
    throw new Error('Unsupported encrypted vault format.');
  }
  if (!(record.salt instanceof ArrayBuffer) || record.salt.byteLength !== 16 ||
      !(record.iv instanceof ArrayBuffer) || record.iv.byteLength !== 12 ||
      !(record.ciphertext instanceof ArrayBuffer) || record.ciphertext.byteLength < 17 ||
      typeof record.createdAt !== 'number') {
    throw new Error('Encrypted vault record is damaged or incomplete.');
  }
}

async function deriveKey(password: string, salt: Uint8Array): Promise<CryptoKey> {
  const material = await crypto.subtle.importKey(
    'raw', new TextEncoder().encode(password), 'PBKDF2', false, ['deriveKey']
  );
  return crypto.subtle.deriveKey(
    { name: 'PBKDF2', salt, iterations: ITERATIONS, hash: 'SHA-256' },
    material,
    { name: 'AES-GCM', length: 256 },
    false,
    ['encrypt', 'decrypt']
  );
}

async function readRecord(db: IDBDatabase): Promise<VaultRecord | undefined> {
  return new Promise((resolve, reject) => {
    const tx = db.transaction(STORE, 'readonly');
    const req = tx.objectStore(STORE).get(VAULT_ID);
    req.onsuccess = () => resolve(req.result as VaultRecord | undefined);
    req.onerror = () => reject(req.error ?? new Error('Vault read failed.'));
    tx.onabort = () => reject(tx.error ?? new Error('Vault read transaction aborted.'));
  });
}

export async function saveMnemonic(mnemonic: string[], password: string): Promise<void> {
  if (password.length < MIN_PASSWORD_LENGTH) {
    throw new Error(`Use a vault password with at least ${MIN_PASSWORD_LENGTH} characters.`);
  }
  if (mnemonic.length !== 24 || mnemonic.some(word => !word.trim() || /\s/.test(word.trim()))) {
    throw new Error('A valid 24-word recovery phrase is required.');
  }

  const salt = crypto.getRandomValues(new Uint8Array(16));
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const key = await deriveKey(password, salt);
  const plaintext = new TextEncoder().encode(mnemonic.join(' '));
  const ciphertext = await crypto.subtle.encrypt(
    { name: 'AES-GCM', iv, additionalData: aadFor(VAULT_VERSION), tagLength: 128 },
    key,
    plaintext
  );

  const db = await openDb();
  try {
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(STORE, 'readwrite');
      tx.objectStore(STORE).put({
        id: VAULT_ID,
        version: VAULT_VERSION,
        salt: salt.slice().buffer,
        iv: iv.slice().buffer,
        ciphertext,
        createdAt: Date.now()
      } satisfies VaultRecord);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error ?? new Error('Vault save failed.'));
      tx.onabort = () => reject(tx.error ?? new Error('Vault save transaction aborted.'));
    });
  } finally {
    db.close();
  }
}

export async function loadMnemonic(password: string): Promise<string[]> {
  const db = await openDb();
  let record: VaultRecord | undefined;
  try {
    record = await readRecord(db);
  } finally {
    db.close();
  }
  if (!record) throw new Error('No locally saved wallet was found.');

  try {
    assertRecord(record);
    const version = record.version ?? 1;
    const key = await deriveKey(password, new Uint8Array(record.salt));
    const plaintext = await crypto.subtle.decrypt(
      {
        name: 'AES-GCM',
        iv: new Uint8Array(record.iv),
        ...(version >= 2 ? { additionalData: aadFor(version), tagLength: 128 } : {})
      },
      key,
      record.ciphertext
    );
    const words = new TextDecoder('utf-8', { fatal: true }).decode(plaintext).split(' ');
    if (words.length !== 24 || words.some(word => !word)) {
      throw new Error('Decrypted recovery phrase has an invalid format.');
    }
    return words;
  } catch (error) {
    if (error instanceof Error && (
      error.message.startsWith('Unsupported encrypted vault') ||
      error.message.startsWith('Encrypted vault record') ||
      error.message.startsWith('Decrypted recovery phrase')
    )) throw error;
    throw new Error('Incorrect password or damaged encrypted vault.');
  }
}

export async function hasSavedWallet(): Promise<boolean> {
  const db = await openDb();
  try {
    return Boolean(await readRecord(db));
  } finally {
    db.close();
  }
}

export async function deleteSavedWallet(): Promise<void> {
  const db = await openDb();
  try {
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(STORE, 'readwrite');
      tx.objectStore(STORE).delete(VAULT_ID);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error ?? new Error('Vault deletion failed.'));
      tx.onabort = () => reject(tx.error ?? new Error('Vault deletion transaction aborted.'));
    });
  } finally {
    db.close();
  }
}
