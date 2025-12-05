/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_ENABLE_BASE64?: string
  readonly VITE_BASE64_TARGETS?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}
