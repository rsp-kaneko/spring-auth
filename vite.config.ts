import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// React(TypeScript) のソースは src/main/resources/static/js/src 配下に置き、
// ビルド結果を src/main/resources/static/js/dist に出力する。
// Spring Boot はこれを /js/dist/bundle.js として配信する。
export default defineConfig({
  plugins: [react()],
  publicDir: false,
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
