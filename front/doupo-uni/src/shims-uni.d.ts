export {}

declare module 'vue' {
  interface ComponentCustomProperties {
    uni: UniApp.Uni
  }
}
