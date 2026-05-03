import { useState } from 'react';
import { FilterState, SubtitleLang, MediaType } from '../types';
import { useMovieSearch } from '../hooks/useMovies';
import SearchBar from '../components/SearchBar';
import FilterChips from '../components/FilterChips';
import BentoGrid from '../components/BentoGrid';

export default function HomePage() {
  const [filters, setFilters] = useState<FilterState>({
    query: '',
    languages: [],
    types: [],
  });

  const toggleLanguage = (lang: SubtitleLang) => {
    setFilters((prev) => ({
      ...prev,
      languages: prev.languages.includes(lang)
        ? prev.languages.filter((l) => l !== lang)
        : [...prev.languages, lang],
    }));
  };

  const toggleType = (type: MediaType) => {
    setFilters((prev) => ({
      ...prev,
      types: prev.types.includes(type)
        ? prev.types.filter((t) => t !== type)
        : [...prev.types, type],
    }));
  };

  const { movies, loading, error } = useMovieSearch(filters);

  return (
    <div className="max-w-7xl mx-auto px-6 py-8">
      {/* Hero section */}
      <div className="relative overflow-hidden rounded-bento-lg p-8 md:p-12 mb-8
                      bg-gradient-to-br from-indigo-600/20 via-purple-600/10 to-emerald-600/20
                      border border-white/5">
        <div className="relative z-10">
          <h1 className="text-3xl md:text-4xl font-extrabold gradient-text">
            SubVault
          </h1>
          <p className="mt-3 text-gray-400 max-w-lg text-sm leading-relaxed">
            发现带有法语、中文、英语字幕的优质影视作品。
            专为语言学习者打造的影视资源聚合平台。
          </p>
          <div className="mt-6">
            <SearchBar
              value={filters.query}
              onChange={(v) => setFilters((prev) => ({ ...prev, query: v }))}
            />
          </div>
        </div>
        <div className="absolute top-0 right-0 w-64 h-64 bg-indigo-500/10 rounded-full blur-3xl" />
        <div className="absolute bottom-0 left-1/2 w-48 h-48 bg-emerald-500/10 rounded-full blur-3xl" />
      </div>

      {/* Filters */}
      <div className="mb-6">
        <FilterChips
          selectedLanguages={filters.languages}
          selectedTypes={filters.types}
          onToggleLanguage={toggleLanguage}
          onToggleType={toggleType}
        />
      </div>

      {/* Results count */}
      <div className="flex items-center justify-between mb-4">
        <p className="text-xs text-gray-500">
          {loading ? (
            <span>搜索中...</span>
          ) : (
            <>
              共 <span className="text-gray-300 font-medium">{movies.length}</span> 部作品
              {filters.languages.length > 0 && (
                <span> · 字幕: {filters.languages.map(l => ({ fr: '法语', zh: '中文', en: '英语' }[l])).join(' + ')}</span>
              )}
            </>
          )}
        </p>
      </div>

      {/* Error */}
      {error && (
        <div className="mb-4 p-4 rounded-xl bg-red-500/10 border border-red-500/20 text-red-300 text-sm">
          加载失败: {error}
        </div>
      )}

      {/* Grid */}
      {loading && movies.length === 0 ? (
        <div className="flex items-center justify-center py-24">
          <div className="w-8 h-8 border-2 border-indigo-400 border-t-transparent rounded-full animate-spin" />
          <span className="ml-3 text-gray-400 text-sm">正在搜索...</span>
        </div>
      ) : (
        <BentoGrid movies={movies} />
      )}
    </div>
  );
}
