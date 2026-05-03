import { SubtitleLang, MediaType } from '../types';

interface Props {
  selectedLanguages: SubtitleLang[];
  selectedTypes: MediaType[];
  onToggleLanguage: (lang: SubtitleLang) => void;
  onToggleType: (type: MediaType) => void;
}

const LANGUAGES: { value: SubtitleLang; label: string }[] = [
  { value: 'fr', label: '🇫🇷 法语' },
  { value: 'zh', label: '🇨🇳 中文' },
  { value: 'en', label: '🇬🇧 英语' },
];

const TYPES: { value: MediaType; label: string }[] = [
  { value: 'movie', label: '🎥 电影' },
  { value: 'tv', label: '📺 剧集' },
];

export default function FilterChips({
  selectedLanguages,
  selectedTypes,
  onToggleLanguage,
  onToggleType,
}: Props) {
  return (
    <div className="flex flex-wrap items-center gap-6">
      <div className="flex items-center gap-2">
        <span className="text-xs text-gray-500 mr-1">字幕</span>
        {LANGUAGES.map(({ value, label }) => {
          const active = selectedLanguages.includes(value);
          return (
            <button
              key={value}
              onClick={() => onToggleLanguage(value)}
              className={`px-4 py-2 rounded-xl text-sm font-medium transition-all duration-200 ${
                active
                  ? 'bg-white/15 text-white shadow-lg shadow-white/5'
                  : 'glass text-gray-400 hover:text-white'
              }`}
            >
              {label}
            </button>
          );
        })}
      </div>

      <div className="flex items-center gap-2">
        <span className="text-xs text-gray-500 mr-1">类型</span>
        {TYPES.map(({ value, label }) => {
          const active = selectedTypes.includes(value);
          return (
            <button
              key={value}
              onClick={() => onToggleType(value)}
              className={`px-4 py-2 rounded-xl text-sm font-medium transition-all duration-200 ${
                active
                  ? 'bg-white/15 text-white shadow-lg shadow-white/5'
                  : 'glass text-gray-400 hover:text-white'
              }`}
            >
              {label}
            </button>
          );
        })}
      </div>
    </div>
  );
}
