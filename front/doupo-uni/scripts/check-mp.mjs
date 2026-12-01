import { readFileSync, existsSync } from 'node:fs'
import { join } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = fileURLToPath(new URL('..', import.meta.url))
const output = join(root, 'dist', 'build', 'mp-weixin')
const failures = []

function check(condition, message) {
  if (!condition) failures.push(message)
}

if (!existsSync(join(output, 'app.json'))) {
  failures.push('未找到 dist/build/mp-weixin/app.json，请先执行 npm run build:mp-weixin')
} else {
  const app = JSON.parse(readFileSync(join(output, 'app.json'), 'utf8'))
  const pages = app.pages || []
  check(pages.length === 11, `页面数量应为 11，实际 ${pages.length}`)
  check(app.window?.navigationBarTitleText === '斗破快送', '小程序导航栏标题必须是「斗破快送」')
  check(app.window?.navigationBarBackgroundColor === '#2563eb', '小程序导航栏必须是品牌蓝 #2563eb')

  for (const page of pages) {
    for (const ext of ['js', 'json', 'wxml', 'wxss']) {
      const file = join(output, `${page}.${ext}`)
      check(existsSync(file), `缺少页面文件 ${page}.${ext}`)
    }
    const json = JSON.parse(readFileSync(join(output, `${page}.json`), 'utf8'))
    check(json.navigationStyle === 'custom', `${page} 需要使用自定义导航`)
  }

  const apiJs = readFileSync(join(output, 'api/index.js'), 'utf8')
  for (const endpoint of [
    '/user/user/login',
    '/user/dish/list',
    '/user/setmeal/list',
    '/user/shoppingCart/list',
    '/user/addressBook/list',
    '/user/order/submit',
    '/user/order/payment'
  ]) {
    check(apiJs.includes(endpoint), `接口封装缺少 ${endpoint}`)
  }

  const requestJs = readFileSync(join(output, 'utils/request.js'), 'utf8')
  check(requestJs.includes('uni.request') || requestJs.includes('.request('), '小程序请求应使用 uni.request')
  check(!requestJs.includes('XMLHttpRequest'), '小程序产物不应包含 XMLHttpRequest 调用')

  const tabJs = readFileSync(join(output, 'components/TabBarLink.js'), 'utf8')
  check(
    tabJs.includes('redirectTo') || tabJs.includes('reLaunch'),
    '小程序未配置原生 tabBar，页面跳转应使用 redirectTo 或 reLaunch'
  )
  check(!tabJs.includes('switchTab'), '小程序未配置原生 tabBar，不应调用 switchTab')

  const navJs = readFileSync(join(output, 'components/BottomNav.js'), 'utf8')
  check(navJs.includes('redirectTo'), '自定义底部导航应使用 redirectTo 跳转')

  const iconWxml = readFileSync(join(output, 'components/DpIcon.wxml'), 'utf8')
  check(!iconWxml.includes('<svg'), '小程序不支持 svg 标签，图标应使用 CSS mask 渲染')

  const iconJs = readFileSync(join(output, 'components/DpIcon.js'), 'utf8')
  check(iconJs.includes('mask-image'), '小程序图标应使用 mask-image 渲染')
}

const manifest = JSON.parse(readFileSync(join(root, 'src/manifest.json'), 'utf8'))
check(manifest.name === '斗破快送', 'manifest.name 必须是「斗破快送」')
check(manifest.h5?.title === '斗破快送', 'H5 标题必须是「斗破快送」')
check(manifest['mp-weixin']?.appid === 'wx5564711441fb1424', 'mp-weixin.appid 应与仓库原 AppID 一致')
check(manifest.vueVersion === '3', '必须使用 Vue 3')

if (failures.length) {
  console.error('微信小程序产物检查失败：')
  failures.forEach((message) => console.error(`- ${message}`))
  process.exit(1)
}

console.log('微信小程序产物检查通过：11 个页面、品牌名、主色、接口与跳转均符合预期。')
