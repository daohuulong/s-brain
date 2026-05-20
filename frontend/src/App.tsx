import { useState } from 'react';
import { search, type Event } from './api/client';

export default function App() {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<Event[]>([]);
  const [error, setError] = useState<string | null>(null);

  async function onSearch() {
    setError(null);
    try {
      setResults(await search(query));
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    }
  }

  return (
    <main style={{ maxWidth: 640, margin: '4rem auto', fontFamily: 'system-ui' }}>
      <h1>s-brain</h1>
      <p>Local-first second brain — scaffold UI.</p>
      <div style={{ display: 'flex', gap: 8 }}>
        <input
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Search your brain…"
          style={{ flex: 1, padding: 8 }}
        />
        <button onClick={onSearch}>Search</button>
      </div>
      {error && <p style={{ color: 'crimson' }}>{error}</p>}
      <ul>
        {results.map((r) => (
          <li key={r.id}>{r.title}</li>
        ))}
      </ul>
      {results.length === 0 && !error && (
        <p style={{ color: '#888' }}>No results — retrieval lands with the index layer.</p>
      )}
    </main>
  );
}
