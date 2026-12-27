import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    strictPort: true,
    host: 'localhost',
    open: true,
    proxy: {
      // 本地开发时让 Studio 挂在用户端的 /admin/ 路径下。这样统一登录页
      // 与管理端共享 localhost:5173 的 localStorage，管理员令牌不会因 5174
      // 是不同浏览器 origin 而丢失。
      '/admin': {
        target: 'http://localhost:5174',
        changeOrigin: true,
        ws: true,
      },
      '/api': {
        target: 'http://localhost:3000',
        changeOrigin: true,
        // 浏览器访问 127.0.0.1 时会携带该 Origin。开发代理与后端之间
        // 并非浏览器跨域请求，移除它可避免 IDEA 环境变量中的 CORS
        // 白名单与本机访问地址不一致而被 Spring 拒绝。
        configure(proxy) {
          proxy.on('proxyReq', (proxyReq) => {
            proxyReq.removeHeader('origin')
          })
        },
      },
      '/uploads': {
        target: 'http://localhost:3000',
        changeOrigin: true,
      },
    },
  }
})
