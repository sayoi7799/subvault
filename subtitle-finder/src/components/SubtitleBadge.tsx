const LANG_CONFIG: Record<string, { label: string; color: string }> = {
  fr: { label: 'FR', color: 'bg-blue-500/20 text-blue-300 border-blue-500/30' },
  zh: { label: '中文', color: 'bg-red-500/20 text-red-300 border-red-500/30' },
  en: { label: 'EN', color: 'bg-emerald-500/20 text-emerald-300 border-emerald-500/30' },
};

interface Props {
  lang: string;
  size?: 'sm' | 'md';
}

export default function SubtitleBadge({ lang, size = 'sm' }: Props) {
  const config = LANG_CONFIG[lang] || { label: lang.toUpperCase(), color: 'bg-gray-500/20 text-gray-300 border-gray-500/30' };
  return (
    <span
      className={`inline-block border rounded-full font-medium ${config.color} ${
        size === 'sm' ? 'px-2 py-0.5 text-[10px]' : 'px-3 py-1 text-xs'
      }`}
    >
      {config.label}
    </span>
  );
}
