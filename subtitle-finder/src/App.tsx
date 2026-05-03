import { Routes, Route } from 'react-router-dom';
import Layout from './components/Layout';
import HomePage from './pages/HomePage';
import DetailPage from './pages/DetailPage';
import ErrorBoundary from './components/ErrorBoundary';

export default function App() {
  return (
    <ErrorBoundary>
      <Routes>
        <Route element={<Layout />}>
          <Route path="/" element={<HomePage />} />
          <Route path="/movie/:id" element={<DetailPage />} />
          <Route path="/tv/:id" element={<DetailPage />} />
          <Route path="*" element={<NotFound />} />
        </Route>
      </Routes>
    </ErrorBoundary>
  );
}

function NotFound() {
  return (
    <div className="max-w-7xl mx-auto px-6 py-24 text-center">
      <span className="text-5xl block mb-4">🔍</span>
      <p className="text-lg text-gray-400">页面不存在</p>
      <a href="/" className="mt-4 inline-block px-6 py-2 rounded-xl glass text-sm text-gray-300 hover:text-white transition-colors">
        返回首页
      </a>
    </div>
  );
}
