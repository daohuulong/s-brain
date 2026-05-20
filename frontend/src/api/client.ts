/** Mirrors {@code com.secondbrain.domain.Event} on the backend. */
export interface Event {
  id: string;
  source: string;
  occurredAt: string;
  kind: string;
  title: string;
  body: string;
  entityRefs: string[];
}

const BASE = '/api';

export async function search(query: string): Promise<Event[]> {
  const res = await fetch(`${BASE}/search?q=${encodeURIComponent(query)}`);
  if (!res.ok) throw new Error(`search failed: ${res.status}`);
  return res.json();
}

export async function health(): Promise<string> {
  const res = await fetch(`${BASE}/health`);
  return res.text();
}
