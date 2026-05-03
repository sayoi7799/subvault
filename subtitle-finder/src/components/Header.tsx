import { Link } from 'react-router-dom';
import { useState, useEffect } from 'react';
import { isUsingMock } from '../api/client';

export default function Header() {
  const [mock, setMock] = useState(false);

  useEffect(() => {
    const t = setInterval(() => setMock(isUsingMock()), 2000);
    return () => clearInterval(t);
  }, []);

  return (
    <header className="sticky top-0 z-50 glass border-b border-white/5">
      <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between">
        <Link to="/" className="flex items-center gap-3 group">
          <span className="text-2xl">🎬</span>
          <span className="text-xl font-bold gradient-text">SubVault</span>
        </Link>
        <nav className="flex items-center gap-6 text-sm text-gray-400">
          {mock && (
            <span className="px-2 py-1 rounded-lg bg-amber-500/10 border border-amber-500/20 text-amber-400 text-[10px]">
              离线模式
            </span>
          )}
          <span className="px-3 py-1.5 rounded-full bg-white/5 text-gray-300 text-xs">
            FR · ZH · EN
          </span>
        </nav>
      </div>
    </header>
  );
}
