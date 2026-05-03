import { Component, type ReactNode } from 'react';

interface Props {
  children: ReactNode;
}

interface State {
  error: Error | null;
}

export default class ErrorBoundary extends Component<Props, State> {
  state: State = { error: null };

  static getDerivedStateFromError(error: Error): State {
    return { error };
  }

  render() {
    if (this.state.error) {
      return (
        <div className="min-h-screen flex items-center justify-center bg-gray-950 px-6">
          <div className="text-center max-w-md">
            <span className="text-5xl block mb-4">⚠️</span>
            <h1 className="text-xl font-bold text-white mb-2">应用出错了</h1>
            <p className="text-sm text-gray-400 mb-6 leading-relaxed">
              {this.state.error.message || '未知错误'}
            </p>
            <button
              onClick={() => {
                this.setState({ error: null });
                window.location.href = '/';
              }}
              className="px-6 py-2.5 rounded-xl bg-indigo-600 text-white text-sm font-medium
                         hover:bg-indigo-500 transition-colors"
            >
              返回首页
            </button>
          </div>
        </div>
      );
    }
    return this.props.children;
  }
}
