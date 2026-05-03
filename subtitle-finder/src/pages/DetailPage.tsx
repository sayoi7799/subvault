import { useState, useEffect } from 'react';
import { useParams, useNavigate, useLocation } from 'react-router-dom';
import { useMovieDetail, useMovieSearch } from '../hooks/useMovies';
import { getSubtitles, getSubtitleDownloadUrl } from '../api/client';
import { SubtitleDownloadInfo } from '../types';
import SubtitleBadge from '../components/SubtitleBadge';
import BentoGrid from '../components/BentoGrid';

export default function DetailPage() {
  const { id } = useParams<{ id: string }>();
  const { pathname } = useLocation();
  const navigate = useNavigate();
  const urlType = pathname.startsWith('/tv/') ? 'tv' : 'movie';
  const { movie, loading } = useMovieDetail(id, urlType);
  const [subtitles, setSubtitles] = useState<SubtitleDownloadInfo[]>([]);
  const [subLoading, setSubLoading] = useState(false);

  useEffect(() => {
    if (!id) return;
    setSubLoading(true);
    const langs = movie?.availableSubtitles?.join(',') || 'zh,fr,en';
    getSubtitles(id, langs)
      .then(setSubtitles)
      .catch(() => setSubtitles([]))
      .finally(() => setSubLoading(false));
  }, [id, movie?.availableSubtitles?.join(',')]);

  // Related: search by first genre of current movie
  const genre = movie?.genres?.[0] || '';
  const { movies: related } = useMovieSearch(
    { query: genre, languages: [], types: [] },
    !genre
  );

  if (loading) {
    return (
      <div className="flex items-center justify-center py-24">
        <div className="w-8 h-8 border-2 border-indigo-400 border-t-transparent rounded-full animate-spin" />
        <span className="ml-3 text-gray-400 text-sm">加载中...</span>
      </div>
    );
  }

  if (!movie) {
    return (
      <div className="max-w-7xl mx-auto px-6 py-24 text-center">
        <span className="text-5xl mb-4 block">🎬</span>
        <p className="text-gray-400 text-lg">未找到该影视作品</p>
        <button
          onClick={() => navigate('/')}
          className="mt-4 px-6 py-2 rounded-xl glass text-sm text-gray-300 hover:text-white transition-colors"
        >
          返回首页
        </button>
      </div>
    );
  }

  const filteredRelated = related
    .filter((m) => m.id !== movie.id)
    .slice(0, 4);

  return (
    <div>
      {/* Backdrop Hero */}
      <div className="relative h-[50vh] min-h-[400px] overflow-hidden">
        {movie.backdrop ? (
          <img
            src={movie.backdrop}
            alt=""
            className="absolute inset-0 w-full h-full object-cover"
          />
        ) : (
          <div className="absolute inset-0 bg-gradient-to-br from-indigo-900/50 to-purple-900/50" />
        )}
        <div className="absolute inset-0 bg-gradient-to-t from-gray-950 via-gray-950/70 to-gray-950/30" />

        <div className="absolute bottom-0 left-0 right-0">
          <div className="max-w-7xl mx-auto px-6 pb-10">
            <button
              onClick={() => navigate(-1)}
              className="mb-6 px-4 py-2 rounded-xl glass text-sm text-gray-300 hover:text-white
                         transition-colors inline-flex items-center gap-2"
            >
              <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
              </svg>
              返回
            </button>

            <div className="flex gap-6 items-end">
              {movie.poster && (
                <img
                  src={movie.poster}
                  alt={movie.title}
                  className="w-32 md:w-44 rounded-bento-lg shadow-2xl border border-white/10 hidden sm:block"
                />
              )}

              <div>
                <span className="px-2 py-0.5 rounded-lg bg-white/10 text-[10px] font-medium text-white/80 uppercase tracking-wider">
                  {movie.type === 'movie' ? 'Film' : 'Série'}
                </span>
                <h1 className="text-2xl md:text-4xl font-extrabold mt-2">{movie.title}</h1>
                <p className="text-sm text-gray-400 mt-1">{movie.originalTitle}</p>
                <div className="flex flex-wrap items-center gap-4 mt-3">
                  <span className="text-sm text-gray-300">{movie.year}</span>
                  {movie.rating > 0 && (
                    <div className="flex items-center gap-1">
                      <svg className="w-4 h-4 text-amber-400" fill="currentColor" viewBox="0 0 20 20">
                        <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                      </svg>
                      <span className="text-sm text-gray-300">{movie.rating.toFixed(1)}</span>
                    </div>
                  )}
                  <div className="flex gap-1.5">
                    {movie.genres.map((g) => (
                      <span key={g} className="px-2 py-0.5 rounded-lg glass text-[10px] text-gray-300">
                        {g}
                      </span>
                    ))}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Content */}
      <div className="max-w-7xl mx-auto px-6 py-8">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2 space-y-8">
            {movie.description && (
              <section>
                <h2 className="text-lg font-semibold mb-3">剧情简介</h2>
                <p className="text-sm text-gray-400 leading-relaxed">{movie.description}</p>
              </section>
            )}

            <section>
              <h2 className="text-lg font-semibold mb-3">字幕下载</h2>
              {movie.availableSubtitles.length > 0 ? (
                <div className="space-y-3">
                  {movie.availableSubtitles.map((lang) => {
                    const sub = subtitles.find((s) => s.language === lang);
                    return (
                      <div
                        key={lang}
                        className="flex items-center justify-between glass rounded-xl px-4 py-3"
                      >
                        <div className="flex items-center gap-3">
                          <SubtitleBadge lang={lang as 'fr' | 'zh' | 'en'} size="md" />
                          <div>
                            <p className="text-sm text-gray-300">
                              {sub ? sub.fileName : `${lang === 'fr' ? '法语' : lang === 'zh' ? '中文' : '英语'}字幕`}
                            </p>
                            <p className="text-xs text-gray-500">
                              {sub
                                ? (sub.downloadCount > 0 ? `${sub.downloadCount} 次下载` : '')
                                : (subLoading ? '搜索中...' : '点击下载获取字幕')}
                            </p>
                          </div>
                        </div>
                        {sub ? (
                          <a
                            href={getSubtitleDownloadUrl(sub.fileId)}
                            className="flex items-center gap-1.5 px-4 py-2 rounded-lg bg-indigo-500/20
                                       text-indigo-400 hover:bg-indigo-500/30 hover:text-indigo-300
                                       transition-colors text-sm font-medium"
                          >
                            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2}
                                d="M4 16v1a3 3 0 003 3h10a3 3 0 003-3v-1m-4-4l-4 4m0 0l-4-4m4 4V4" />
                            </svg>
                            下载
                          </a>
                        ) : subLoading ? (
                          <span className="px-4 py-2 text-xs text-gray-500">搜索中...</span>
                        ) : (
                          <span className="px-4 py-2 text-xs text-gray-600">暂无可用下载</span>
                        )}
                      </div>
                    );
                  })}
                </div>
              ) : (
                <p className="text-sm text-gray-500">暂无字幕信息</p>
              )}
            </section>
          </div>

          <div className="space-y-4">
            <div className="glass rounded-bento-lg p-5">
              <h3 className="text-sm font-semibold mb-3">影片信息</h3>
              <dl className="space-y-3 text-sm">
                <div className="flex justify-between">
                  <dt className="text-gray-500">类型</dt>
                  <dd className="text-gray-300">{movie.type === 'movie' ? '电影' : '剧集'}</dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-gray-500">年份</dt>
                  <dd className="text-gray-300">{movie.year}</dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-gray-500">评分</dt>
                  <dd className="text-amber-400 font-medium">{movie.rating.toFixed(1)} / 10</dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-gray-500">字幕语言</dt>
                  <dd className="text-gray-300">{movie.availableSubtitles.length} 种</dd>
                </div>
              </dl>
            </div>
          </div>
        </div>

        {filteredRelated.length > 0 && (
          <section className="mt-12">
            <h2 className="text-lg font-semibold mb-4">相关推荐</h2>
            <BentoGrid movies={filteredRelated} />
          </section>
        )}
      </div>
    </div>
  );
}
