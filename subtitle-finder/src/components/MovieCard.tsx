import { Link } from 'react-router-dom';
import { MovieItem } from '../types';
import SubtitleBadge from './SubtitleBadge';

interface Props {
  movie: MovieItem;
  size: 'lg' | 'md' | 'sm';
}

export default function MovieCard({ movie, size }: Props) {
  const sizeClasses = {
    lg: 'col-span-2 row-span-2',
    md: 'col-span-1 row-span-1',
    sm: 'col-span-1 row-span-1',
  };

  return (
    <Link
      to={`/${movie.type}/${movie.id}`}
      className={`group relative overflow-hidden rounded-bento-lg bg-gray-900/60
                  border border-white/5 hover:border-white/10
                  transition-all duration-500 hover:-translate-y-1
                  hover:shadow-2xl hover:shadow-indigo-500/5 ${sizeClasses[size]}`}
    >
      {/* Background Image */}
      {(size === 'lg' ? movie.backdrop : movie.poster) ? (
        <img
          src={size === 'lg' ? movie.backdrop : movie.poster}
          alt={movie.title}
          className="absolute inset-0 w-full h-full object-cover transition-transform duration-700
                     group-hover:scale-105"
          loading="lazy"
        />
      ) : (
        <div className="absolute inset-0 bg-gradient-to-br from-gray-800 to-gray-900" />
      )}
      {/* Gradient Overlays */}
      <div className="absolute inset-0 bg-gradient-to-t from-gray-950 via-gray-950/60 to-transparent" />
      <div className="absolute inset-0 bg-gradient-to-r from-gray-950/40 to-transparent" />

      {/* Content */}
      <div className="relative h-full flex flex-col justify-end p-5">
        {/* Top row: type badge + rating */}
        <div className="flex items-center gap-2 mb-auto">
          <span className="px-2 py-0.5 rounded-lg bg-white/10 backdrop-blur text-[10px] font-medium text-white/80 uppercase tracking-wider">
            {movie.type === 'movie' ? 'Film' : 'Série'}
          </span>
        </div>

        {/* Title & Year */}
        <div className="mt-auto">
          <h3 className={`font-bold text-white leading-tight line-clamp-2 ${
            size === 'lg' ? 'text-xl' : 'text-base'
          }`}>
            {movie.title}
          </h3>
          <p className="text-xs text-gray-400 mt-1">
            {movie.year} · {movie.genres.slice(0, 2).join(' / ')}
          </p>
        </div>

        {/* Rating */}
        <div className="flex items-center gap-1 mt-2">
          <svg className="w-3.5 h-3.5 text-amber-400" fill="currentColor" viewBox="0 0 20 20">
            <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
          </svg>
          <span className="text-xs text-gray-300">{movie.rating.toFixed(1)}</span>
        </div>

        {/* Subtitle badges */}
        <div className="flex flex-wrap gap-1.5 mt-3">
          {movie.availableSubtitles.map((lang) => (
            <SubtitleBadge key={lang} lang={lang} size="sm" />
          ))}
        </div>
      </div>
    </Link>
  );
}
