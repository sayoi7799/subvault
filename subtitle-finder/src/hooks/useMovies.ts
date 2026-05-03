import { useState, useEffect, useCallback } from 'react';
import { MovieItem, SubtitleLang, MediaType } from '../types';
import { searchMovies, getMovieDetail } from '../api/client';

export function useMovieSearch(
  filters: {
    query: string;
    languages: SubtitleLang[];
    types: MediaType[];
  },
  skip = false
) {
  const [movies, setMovies] = useState<MovieItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (skip) return;
    let cancelled = false;
    setLoading(true);
    setError(null);

    searchMovies(filters.query, filters.languages, filters.types)
      .then((data) => {
        if (!cancelled) setMovies(data.results);
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [filters.query, filters.languages.join(','), filters.types.join(','), skip]);

  return { movies, loading, error };
}

export function useMovieDetail(id: string | undefined, type: string = 'movie') {
  const [movie, setMovie] = useState<MovieItem | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!id) return;
    let cancelled = false;
    setLoading(true);

    getMovieDetail(id, type)
      .then((data) => {
        if (!cancelled) setMovie(data);
      })
      .catch(() => {
        if (!cancelled) setMovie(null);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });

    return () => {
      cancelled = true;
    };
  }, [id, type]);

  return { movie, loading };
}
