import { MovieItem, SubtitleDownloadInfo } from '../types';
import { mockMovies } from '../data/mock';

const BASE = window.__API_BASE__ || import.meta.env.VITE_API_BASE || '/api';

export interface SearchResult {
  results: MovieItem[];
  total: number;
  page: number;
}

let usingMock = false;
export function isUsingMock() {
  return usingMock;
}

async function tryFetch(url: string): Promise<any> {
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), 15_000);

  try {
    const res = await fetch(url, { signal: controller.signal });
    if (!res.ok) throw new Error(`API error: ${res.status}`);
    usingMock = false;
    return res.json();
  } catch {
    usingMock = true;
    return null;
  } finally {
    clearTimeout(timeoutId);
  }
}

export async function searchMovies(
  query: string,
  languages: string[],
  types: string[],
  page: number = 1
): Promise<SearchResult> {
  const params = new URLSearchParams();
  if (query) params.set('query', query);
  if (languages.length > 0) params.set('languages', languages.join(','));
  if (types.length > 0) params.set('types', types.join(','));
  params.set('page', String(page));

  const data = await tryFetch(`${BASE}/movies?${params}`);
  if (data) return data;

  // Fallback to mock data
  let filtered = [...mockMovies];

  if (query) {
    const q = query.toLowerCase();
    filtered = filtered.filter(
      (m) =>
        m.title.toLowerCase().includes(q) ||
        m.originalTitle.toLowerCase().includes(q) ||
        m.genres.some((g) => g.toLowerCase().includes(q))
    );
  }

  if (languages.length > 0) {
    filtered = filtered.filter((m) =>
      languages.every((l) => m.availableSubtitles.includes(l))
    );
  }

  if (types.length > 0) {
    filtered = filtered.filter((m) => types.includes(m.type));
  }

  return {
    results: filtered.slice((page - 1) * 20, page * 20),
    total: filtered.length,
    page,
  };
}

export async function getMovieDetail(id: string, type: string = 'movie'): Promise<MovieItem> {
  const data = await tryFetch(`${BASE}/movies/${id}?type=${type}`);
  if (data) return data;

  const found = mockMovies.find((m) => m.id === id);
  if (found) return found;
  throw new Error('Movie not found');
}

export async function getSubtitles(id: string, languages: string = 'zh,fr'): Promise<SubtitleDownloadInfo[]> {
  const data = await tryFetch(`${BASE}/movies/${id}/subtitles?languages=${languages}`);
  if (data) return data;
  return [];
}

export function getSubtitleDownloadUrl(fileId: number): string {
  return `${BASE}/subtitles/download/${fileId}`;
}
