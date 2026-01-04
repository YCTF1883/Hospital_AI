import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
    plugins: [vue()],
    resolve: {
        alias: {
            '@': fileURLToPath(new URL('./src', import.meta.url))
        }
    },
    server: {
        proxy: {
            // 只要前端请求以 /api 开头，就转发到 8080 后端
            '/api': {
                target: 'http://localhost:8080',
                changeOrigin: true
            }
        }
    }
})