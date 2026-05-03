import { MovieItem } from '../types';
import MovieCard from './MovieCard';

interface Props {
  movies: MovieItem[];
}

function getCardSize(index: number): 'lg' | 'md' | 'sm' {
  // Deterministic: every 5th is large, odd indices are md, even are sm
  if (index % 5 === 0) return 'lg';
  return index % 2 === 0 ? 'sm' : 'md';
}

export default function BentoGrid({ movies }: Props) {
  if (movies.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center py-24 text-gray-500">
        <span className="text-5xl mb-4">🔍</span>
        <p className="text-lg">没有找到匹配的影视作品</p>
        <p className="text-sm mt-1">试试调整筛选条件</p>
      </div>
    );
  }

  return (
    <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 auto-rows-[200px] gap-4">
      {movies.map((movie, i) => (
        <MovieCard key={movie.id} movie={movie} size={getCardSize(i)} />
      ))}
    </div>
  );
}
