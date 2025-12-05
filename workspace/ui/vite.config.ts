// Plugins
import vue from '@vitejs/plugin-vue'
import vuetify, { transformAssetUrls } from 'vite-plugin-vuetify'
// ▼▼▼ [統合] 入力側から singlefile プラグインをインポート ▼▼▼
import { viteSingleFile } from "vite-plugin-singlefile"

// Utilities
import { defineConfig } from 'vite'
import { fileURLToPath, URL } from 'node:url'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    vue({
      template: { transformAssetUrls },
    }),
    // https://github.com/vuetifyjs/vuetify-loader/tree/next/packages/vite-plugin
    vuetify({
      autoImport: true,
    }),
// ▼▼▼ [統合] 入力側から singlefile プラグインを追加。ベースパスを/に固定 ▼▼▼
    viteSingleFile({
      overrideConfig: {
        base: '/',
      },
    }),
  ],
  // ▼▼▼ [統合] 両方の define 設定をマージ ▼▼▼
  define: {
    'process.env': {},
    'import.meta.env.INDEX_PAGE': JSON.stringify(process.env.INDEX_PAGE || 'http://localhost:8080/index.html')
  },
  base: '/',
  publicDir: './public/',
  build: {
    rollupOptions: {
      output: {
        assetFileNames: 'assets/ui/[name]-[hash][extname]',
        chunkFileNames: 'assets/ui/[name]-[hash].js',
        entryFileNames: 'assets/ui/[name]-[hash].js',
      },
    },
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
    extensions: ['.js', '.json', '.jsx', '.mjs', '.ts', '.tsx', '.vue'],
  },
  // ▼▼▼ [統合] 入力側の server 設定を採用 ▼▼▼
  server: {
    host: '0.0.0.0',
    port: 3000,
    watch: {
      usePolling: true,
      interval: 1000
    },
    allowedHosts: ['sw20']
  },
})
