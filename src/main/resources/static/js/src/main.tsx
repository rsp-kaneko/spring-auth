import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import './app.css';
import RootProvider from './contexts/RootProvider';

const container = document.getElementById('root');
if (!container) {
  throw new Error('#root 要素が見つかりません');
}

createRoot(container).render(
  <StrictMode>
    <RootProvider>
      <App />
    </RootProvider>
  </StrictMode>,
);
