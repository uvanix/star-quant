import 'vue-router'

declare module 'vue-router' {
  // https://router.vuejs.org/zh/guide/advanced/meta.html#typescript
  // 可以通过扩展 RouteMeta 接口来输入 meta 字段
  interface RouteMeta {
    title?: string,         // 菜单名称
    icon?: string,          // 菜单图标
    hidden?: boolean,       // 是否隐藏菜单
  }
}
