# 斗破快送 · 用户端（uni-app）

基于 **uni-app + Vue 3 + TypeScript** 重建的用户端源工程，同时编译为 **H5** 和 **微信小程序**。界面沿用管理端的现代蓝色设计体系（主色 `#2563eb`，画布 `#f4f7fb`，卡片 `12–16px` 圆角 + 细边框 + 轻阴影）。

## 界面预览

<p align="center">
  <img src="docs/screens/home.png" alt="点餐首页" width="23%" />
  <img src="docs/screens/order.png" alt="确认订单" width="23%" />
  <img src="docs/screens/pay.png" alt="收银台" width="23%" />
  <img src="docs/screens/order-list.png" alt="历史订单" width="23%" />
</p>

<p align="center">
  <img src="docs/screens/order-detail.png" alt="订单详情" width="23%" />
  <img src="docs/screens/address.png" alt="地址管理" width="23%" />
  <img src="docs/screens/address-edit.png" alt="新增地址" width="23%" />
  <img src="docs/screens/profile.png" alt="个人中心" width="23%" />
</p>

## 功能

| 模块 | 说明 |
| --- | --- |
| 点餐首页 | 店铺状态、搜索、单点菜品与超值套餐切换、分类菜单、规格选择 |
| 购物车 | 加购、减购、清空、数量与金额实时汇总 |
| 确认订单 | 收货地址、立即送达/预约时间、餐具数量、订单备注、费用明细 |
| 收银台 | 15 分钟支付倒计时、微信支付方式、确认支付 |
| 支付成功 | 订单金额、订单号、预计送达与快捷入口 |
| 历史订单 | 全部/待付款/待接单/配送中/已完成筛选与分页加载 |
| 订单详情 | 状态进度、菜品明细、地址信息、取消/催单/再来一单 |
| 地址管理 | 地址列表、设为默认、新增、编辑、删除、三级地区选择 |
| 个人中心 | 账户状态、门店状态、收货地址、历史订单、联系商家、退出登录 |
| 网络异常 | 断网/服务不可用提示与重新加载 |

## 目录结构

```text
front/doupo-uni/
├── src/
│   ├── api/                # 用户端接口封装
│   ├── components/         # 头部、图标、弹层、图片、数量控件、底栏等
│   ├── pages/              # 11 个业务页面
│   ├── store/              # Vuex 状态（登录态、地址、结算草稿、门店状态）
│   ├── styles/             # 全局视觉规范
│   ├── utils/              # 请求、登录、存储、格式化、图标
│   ├── static/             # 本地图标与资源
│   ├── pages.json
│   ├── manifest.json
│   ├── uni.scss
│   ├── App.vue
│   └── main.ts
├── index.html
├── package.json
└── vite.config.ts
```

## 环境要求

- Node.js 18+（已在 Node.js 22 验证）
- npm 9+
- 微信开发者工具（运行小程序时）

## 安装

```bash
cd front/doupo-uni
npm install
```

## H5

```bash
npm run dev:h5
```

访问 `http://localhost:5174`。后端默认地址为 `http://localhost:8080`，可在根目录创建 `.env.local` 指定：

```bash
VITE_API_BASE_URL=http://localhost:8080
```

H5 调试可直接追加 `?demo=1` 使用演示账号，例如：

```text
http://localhost:5174/?demo=1#/pages/index/index
```

生产构建：

```bash
npm run build:h5
# 产物：dist/build/h5
```

部署时后端需要允许 H5 域名跨域，见根目录 `DOUPO_CORS_ALLOWED_ORIGIN_PATTERNS` 配置。

## 微信小程序

```bash
npm run build:mp-weixin
```

用微信开发者工具导入 `dist/build/mp-weixin`。

产物快速检查：

```bash
npm run check:mp
```

- AppID 在 `src/manifest.json` 的 `mp-weixin.appid` 中修改
- 开发阶段勾选「不校验合法域名」
- 真机调试需为 HTTPS 合法域名，后端地址通过 `VITE_API_BASE_URL` 或 `utils/config.ts` 配置

开发模式：

```bash
npm run dev:mp-weixin
```

## 视觉规范

样式变量集中在 `src/uni.scss`，与管理端保持同一组 token：

| 用途 | 变量 | 值 |
| --- | --- | --- |
| 主色 | `$brand` | `#2563eb` |
| 主色悬停 | `$brand-hover` | `#1d4ed8` |
| 浅蓝底 | `$brand-soft` / `$brand-soft-2` | `#eff6ff` / `#dbeafe` |
| 标题色 | `$ink` | `#0f172a` |
| 正文色 | `$text` | `#334155` |
| 次级文字 | `$muted` | `#64748b` |
| 页面背景 | `$canvas` | `#f4f7fb` |
| 成功 / 危险 | `$success` / `$danger` | `#16a34a` / `#ef4444` |

品牌名统一为 **斗破快送**，主视觉采用蓝色渐变、白色圆角卡片和细边框。
