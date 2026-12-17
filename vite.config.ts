import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// React(TypeScript) のソースは src/main/resources/static/js/src 配下に置き、
// ビルド結果を src/main/resources/static/js/dist に出力する。
// Spring Boot はこれを /js/dist/bundle.js として配信する。
export default defineConfig({
  plugins: [react()],
  publicDir: false,
  // 開発用 dev サーバー(npm run dev)。画面はプロジェクト直下の index.html から配信し、
  // /api は Spring Boot(8080) へ転送する。ブラウザからは同一オリジンに見えるため
  // セッション Cookie / CSRF トークンは本番と同じ仕組みで動作する。
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  build: {
    outDir: 'src/main/resources/static/js/dist',
    emptyOutDir: true,
    sourcemap: true,
    rolldownOptions: {
      input: 'src/main/resources/static/js/src/main.tsx',
      output: {
        // Thymeleaf テンプレートから固定名で読み込めるようにハッシュを付けない
        entryFileNames: 'bundle.js',
        chunkFileNames: 'chunks/[name].js',
        assetFileNames: (assetInfo) =>
          assetInfo.names?.some((n) => n.endsWith('.css')) ? 'bundle.css' : 'assets/[name][extname]',
      },
    },
  },
});
