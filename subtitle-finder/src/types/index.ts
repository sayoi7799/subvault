export type SubtitleLang = 'fr' | 'zh' | 'en';
export type MediaType = 'movie' | 'tv';

export interface MovieItem {
  id: string;
  title: string;
  originalTitle: string;
  year: number;
  type: MediaType;
  poster: string;
  backdrop: string;
  description: string;
  genres: string[];
  rating: number;
  availableSubtitles: string[];
}

export interface SubtitleDownloadInfo {
  language: string;
  fileName: string;
  downloadCount: number;
  fileId: number;
}

export interface FilterState {
  query: string;
  languages: SubtitleLang[];
  types: MediaType[];
}
