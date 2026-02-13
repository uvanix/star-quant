import {resolve} from 'path'
import {type ConfigEnv, defineConfig, loadEnv} from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import {ElementPlusResolver} from 'unplugin-vue-components/resolvers'
import Icons from 'unplugin-icons/vite'
import IconsResolver from 'unplugin-icons/resolver'
import UnoCSS from 'unocss/vite'

const pathSrc = resolve(__dirname, 'src')

// https://vite.dev/config/
export default defineConfig(({mode}: ConfigEnv) => {
  const env = loadEnv(mode, process.cwd())
  return {
    resolve: {
      alias: {
        '@': pathSrc
      }
    },
    plugins: [
      vue(),
      AutoImport({
        resolvers: [
          ElementPlusResolver(),
          IconsResolver({prefix: 'Icon'})
        ],
        vueTemplate: true,
        dts: resolve(pathSrc, 'types', 'auto-imports.d.ts')
      }),
      Components({
        resolvers: [
          ElementPlusResolver({importStyle: 'sass'}),
          IconsResolver({
            // 图标库 https://icones.js.org
            enabledCollections: ['ep']
          })],
        dts: resolve(pathSrc, 'types', 'components.d.ts')
      }),
      Icons({autoInstall: true}),
      UnoCSS()
    ],
    css: {
      preprocessorOptions: {
        scss: {
          javascriptEnabled: true,
          additionalData: `@use "@/styles/element/index.scss" as *;`
        }
      }
    },
    server: {
      host: '0.0.0.0',
      port: Number(env.VITE_APP_PORT),
      proxy: {
        [env.VITE_APP_BASE_API]: {
          changeOrigin: true,
          target: 'http://localhost:8080'
        }
      }
    }
  }
})
