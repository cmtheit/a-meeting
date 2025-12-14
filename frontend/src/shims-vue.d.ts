declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

// 声明环境变量类型
declare namespace NodeJS {
  interface ProcessEnv {
    readonly BASE_URL: string
    readonly NODE_ENV: 'development' | 'production' | 'test'
  }
}
