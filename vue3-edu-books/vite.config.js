import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

// https://vite.dev/config/
export default defineConfig({
// // 解决跨域问题
//   server: {
//     host: '0.0.0.0',
//     // port: 4000,
//     proxy: {
//       '/api': {
//         target: 'http://localhost:8081',
//         // secure: false, // 请求是否为https
//         changeOrigin: true,
//         rewrite:(path)=>path.replace(/^\/api/,'') //api替换为'',
//       },
//     },
//   },
  plugins: [
    vue(),
    vueDevTools(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
    }),
    Components({
      resolvers: [ElementPlusResolver()],
    }),
  ],

  base: '/',

  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
})
