import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { readFileSync } from 'fs'
import { resolve } from 'path'

const spaFallbackPlugin = () => ({
  name: 'spa-fallback',
  configureServer(server) {
    const indexHtml = readFileSync(resolve(__dirname, 'index.html'), 'utf-8')
    const proxyPrefixes = ['/api/', '/api', '/upload/', '/upload', '/uploads/', '/uploads', '/@', '/src']
    server.middlewares.use((req, res, next) => {
      if (req.url && proxyPrefixes.some(p => req.url.startsWith(p))) {
        return next()
      }
      if (req.url === '/' || !req.url.includes('.')) {
        res.statusCode = 200
        res.setHeader('Content-Type', 'text/html')
        res.end(indexHtml)
        return
      }
      next()
    })
  }
})

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
    return {
      plugins: [vue(), spaFallbackPlugin()],
      build: {
        target: 'es2020',
        cssCodeSplit: true,
        rollupOptions: {
          output: {
            manualChunks: {
              'vendor-vue': ['vue', 'vue-router', 'pinia'],
              'vendor-element': ['element-plus', '@element-plus/icons-vue'],
              'vendor-editor': ['@wangeditor/editor', '@wangeditor/editor-for-vue'],
              'vendor-utils': ['axios']
            }
          }
        },
        chunkSizeWarningLimit: 1000,
        sourcemap: false
      },
      server: {
      port: 5173,
      proxy: {
        '/api': {
          target: env.VITE_API_BASE_URL || 'http://localhost:8080',
          changeOrigin: true
        },
        '/upload': {
          target: env.VITE_API_BASE_URL || 'http://localhost:8080',
          changeOrigin: true
        },
        '/uploads': {
          target: env.VITE_API_BASE_URL || 'http://localhost:8080',
          changeOrigin: true
        }
      },
      fs: {
        strict: false
      }
    }
  }
})
