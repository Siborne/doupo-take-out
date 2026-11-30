<p align="center">
  <img src="images/logoAndTitle.png" alt="斗破快送" width="360" />
</p>

<h1 align="center">斗破快送</h1>

<p align="center">
  面向餐饮商户的一站式在线点餐与外卖履约系统
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License" /></a>
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java" />
  <img src="https://img.shields.io/badge/Spring%20Boot-2.7.3-6DB33F.svg" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Vue-2.6%20%2F%203.4-4FC08D.svg" alt="Vue" />
  <img src="https://img.shields.io/badge/WeChat-Mini%20Program-07C160.svg" alt="WeChat Mini Program" />
</p>

斗破快送是一套前后端分离的餐饮外卖系统，包含**商家管理后台**、**微信小程序**、**Spring Boot 后端服务**和**宣传落地页**。系统覆盖菜单维护、购物车、下单支付、接单派送、订单统计等主要业务链路，适合用于全栈项目学习、课程设计或二次开发。

> 微信登录、微信支付等外部能力需要自行申请并配置相应凭据；图片存储使用 Docker 内置的 SeaweedFS，无需再申请 OSS。未配置微信能力时，管理后台的主体功能仍可运行。

## 目录

- [项目预览](#项目预览)
- [功能模块](#功能模块)
- [系统架构](#系统架构)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [快速开始](#快速开始)
- [接口文档](#接口文档)
- [部署说明](#部署说明)
- [配置与安全](#配置与安全)
- [常见问题](#常见问题)
- [许可证](#许可证)

## 项目预览

<p align="center">
  <img src="front/doupo-uni/docs/screens/home.png" alt="斗破快送点餐首页" width="19%" />
  <img src="front/doupo-uni/docs/screens/order.png" alt="确认订单" width="19%" />
  <img src="front/doupo-uni/docs/screens/pay.png" alt="收银台" width="19%" />
  <img src="front/doupo-uni/docs/screens/order-list.png" alt="历史订单" width="19%" />
  <img src="front/doupo-uni/docs/screens/profile.png" alt="个人中心" width="19%" />
</p>

<p align="center">
  <img src="images/1.workSpace.png" alt="工作台" width="32%" />
  <img src="images/2.dateView.png" alt="数据统计" width="32%" />
  <img src="images/3.orderManger.png" alt="订单管理" width="32%" />
</p>

<p align="center">
  <img src="images/4.stemalManger.png" alt="套餐管理" width="32%" />
  <img src="images/5.dishManger.png" alt="菜品管理" width="32%" />
  <img src="images/6.manger.png" alt="分类管理" width="32%" />
</p>

<p align="center">
  <img src="images/7.addDishOrSteaml.png" alt="新增菜品" width="32%" />
  <img src="images/8.employeeManger.png" alt="员工管理" width="32%" />
  <img src="images/9.shopStatusManger.png" alt="店铺状态" width="32%" />
</p>

## 功能模块

### 商家管理后台

| 模块 | 主要能力 |
| --- | --- |
| 工作台 | 展示营业额、订单量、用户数等经营指标 |
| 数据统计 | 按日期查看营业额、订单量、用户量趋势及销量 Top 10 |
| 订单管理 | 条件查询、订单详情、接单/拒单、取消、派送、完成、Excel 导出 |
| 菜品管理 | 菜品增删改查、口味配置、图片上传、起售/停售 |
| 套餐管理 | 套餐增删改查、关联菜品维护、起售/停售 |
| 分类管理 | 菜品分类与套餐分类的增删改查、排序 |
| 员工管理 | 员工增删改查、启用/禁用、重置密码 |
| 店铺状态 | 营业/打烊切换，状态保存至 Redis |
| 来单提醒 | 新订单与用户催单通过 WebSocket 实时通知后台 |

### 微信小程序

| 模块 | 主要能力 |
| --- | --- |
| 微信登录 | 通过微信授权获取 `openid`，签发用户端 JWT |
| 点餐菜单 | 按分类浏览菜品与套餐，查看详情并选择口味 |
| 购物车 | 加购、增加/减少数量、清空购物车 |
| 地址管理 | 新增、编辑、删除收货地址，设置默认地址 |
| 下单支付 | 填写备注、餐具数量、配送时间，发起微信支付 |
| 订单中心 | 查看历史订单与详情、取消订单、再来一单 |
| 用户催单 | 发起催单，后台实时接收提醒 |

<p align="center">
  <img src="images/2.png" alt="功能模块" width="82%" />
</p>

## 系统架构

<p align="center">
  <img src="images/1.png" alt="前后端分离架构" width="78%" />
</p>

```text
管理后台 Web（Vue 2 + Element UI）──┐
用户端 H5（uni-app + Vue 3）───────┼── Nginx ── Spring Boot REST API ── MySQL
微信小程序（uni-app + Vue 3）──────┘              │
                                                 ├── Redis
                                                 ├── SeaweedFS（S3 图片对象存储）
                                                 ├── WebSocket
                                                 └── 微信支付 API v3
```

MySQL、Redis、SeaweedFS 与后端由 `docker-compose.yml` 统一编排，首次启动会自动建表、导入预置图片和演示数据。

<p align="center">
  <img src="images/3.png" alt="技术架构" width="92%" />
</p>

## 技术栈

| 层级 | 技术 |
| --- | --- |
| 管理后台 | Vue 2.6、TypeScript、Element UI、ECharts 5、Vue Router、Vuex、Axios、Vue CLI 3 |
| 用户端 | uni-app 3 + Vue 3 + TypeScript，支持 H5 与微信小程序双端 |
| 后端 | Spring Boot 2.7.3、Spring MVC、Spring Task、Spring Cache、MyBatis、PageHelper、JWT |
| 实时通信 | WebSocket（来单提醒、催单） |
| 数据与缓存 | MySQL、Redis、Druid、Spring Data Redis |
| 对象存储 | SeaweedFS（S3 兼容，Docker 部署，图片元数据存 MySQL） |
| 外部服务 | 微信登录、微信支付 API v3 |
| 接口文档 | Knife4j / Swagger 2 |
| 宣传落地页 | Vue 3.4、Vite 5、TypeScript、Tailwind CSS 3、vue-i18n、Swiper |
| 部署与工具 | Docker / Compose、Nginx、GitHub Actions、Maven、Git |

> 仓库根目录提供 `docker-compose.yml`，可一键启动 MySQL、Redis、SeaweedFS 与后端；首次启动会自动建表、导入预置图片和演示数据。

## 项目结构

```text
doupo-take-out/
├── background/                          # 后端 Maven 多模块工程
│   ├── doupo-common/                    # 通用常量、异常、工具与配置属性
│   ├── doupo-pojo/                      # Entity、DTO、VO
│   └── doupo-server/                    # Controller、Service、Mapper、任务、WebSocket
├── front/
│   ├── project-doupo-admin-vue-ts/      # 商家管理后台（Vue 2 + TypeScript）
│   ├── doupo-uni/                       # 用户端 uni-app 源工程（H5 / 微信小程序）
│   ├── mp-weixin/                       # 旧版 uni-app 构建产物（仅作对照）
│   └── nginx-1.20.2/                    # Nginx 配置与静态资源目录
├── landing/                             # 宣传落地页（Vue 3 + Vite）
├── database/
│   ├── doupo.sql                        # 建库建表与示例数据
│   └── 数据库设计文档.md
├── tools/
│   └── init-admin/                      # 管理员初始化工具（动态 MD5 + 盐）
├── project_interface/                   # 管理端/用户端 Postman 接口集合
└── images/                              # README 截图与架构图
```

## 快速开始

### 环境要求

| 环境 | 版本建议 |
| --- | --- |
| JDK | 8+（推荐 8 或 11） |
| Maven | 3.6+ |
| MySQL | 5.7+ / 8.0 |
| Redis | 6+ |
| Node.js | 管理后台建议 14/16，落地页建议 18+ |
| 其他 | 微信开发者工具（运行小程序时） |

### 1. 克隆项目

```bash
git clone https://github.com/Siborne/doupo-take-out.git
cd doupo-take-out
```

### 2. 初始化数据库

`database/doupo.sql` 会自动创建 `doupo_take_out` 数据库、数据表并写入示例数据。

```bash
mysql -u root -p < database/doupo.sql
```

在 PowerShell 中不支持 `<` 重定向，可以使用：

```powershell
cmd /c "mysql -u root -p < database\doupo.sql"
```

也可以使用 Navicat、DataGrip 等工具直接导入该 SQL 文件。

### 3. 初始化管理员

SQL 脚本中的演示密码是明文，不能直接用于登录。项目提供了独立的 Java 工具，在导入 SQL 后创建或更新管理员账号，并动态生成加盐 MD5 密码。

```powershell
cd tools/init-admin
$env:DOUPO_DB_PASSWORD = "你的数据库密码"
$env:DOUPO_ADMIN_PASSWORD = "123456"
$env:DOUPO_PASSWORD_SALT = "my-salt"
mvn -q compile exec:java
```

工具会向 `employee` 表写入与原始 SQL 示例一致的管理员资料，仅密码改为 MD5 加盐哈希。再次执行会更新已有管理员，因此可以随时更换密码或盐。

| 参数 | 说明 | 默认值 |
| --- | --- | --- |
| `--db-url` | JDBC 连接地址 | `jdbc:mysql://localhost:3306/doupo_take_out...` |
| `--db-user` | 数据库用户名 | `root` |
| `--db-password` | 数据库密码 | 未提供时读取环境变量或交互输入 |
| `--username` | 管理员用户名 | `admin` |
| `--password` | 管理员密码 | 未提供时读取环境变量或交互输入 |
| `--salt` | 自定义盐 | 未提供时随机生成 |
| `--name` / `--phone` / `--sex` / `--id-number` | 管理员资料 | 与 SQL 示例一致 |

也支持通过 `DOUPO_DB_PASSWORD`、`DOUPO_ADMIN_PASSWORD`、`DOUPO_PASSWORD_SALT` 等环境变量传参。盐最长 27 个字符，并会随密码一起保存；后端会从密码记录中解析盐，因此修改盐后不需要改后端配置。

PowerShell 中密码包含 `$`、`&` 等特殊字符时，请使用单引号赋值，避免变量展开。

### 4. 启动 Redis

确保本地 Redis 已启动。没有本地服务时，可以使用 Docker：

```bash
docker run -d --name doupo-redis -p 6379:6379 redis:7-alpine
```

### 5. 配置后端

后端默认使用 `dev` 环境，但 `application-dev.yml` 已被 `.gitignore` 忽略，需要手动创建：

`background/doupo-server/src/main/resources/application-dev.yml`

```yaml
server:
  port: 8080

doupo:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    host: localhost
    port: 3306
    database: doupo_take_out
    username: root
    password: ${MYSQL_PASSWORD:123456}
  redis:
    host: localhost
    port: 6379
    password: ${REDIS_PASSWORD:}
    database: 0
  minio:
    endpoint: ${DOUPO_MINIO_ENDPOINT:http://localhost:8333}
    access-key: ${DOUPO_MINIO_ACCESS_KEY:minioadmin}
    secret-key: ${DOUPO_MINIO_SECRET_KEY:minioadmin123}
    bucket: ${DOUPO_MINIO_BUCKET:doupo-images}
  wechat:
    appid: ${WECHAT_APPID:changeme}
    secret: ${WECHAT_APP_SECRET:changeme}
    mchid: ${WECHAT_MCHID:changeme}
    mch-serial-no: ${WECHAT_MCH_SERIAL_NO:changeme}
    private-key-file-path: ${WECHAT_PRIVATE_KEY_PATH:changeme}
    api-v3-key: ${WECHAT_API_V3_KEY:changeme}
    we-chat-pay-cert-file-path: ${WECHAT_PAY_CERT_PATH:changeme}
    notify-url: ${WECHAT_NOTIFY_URL:http://localhost:8080/notify/paySuccess}
    refund-notify-url: ${WECHAT_REFUND_NOTIFY_URL:http://localhost:8080/notify/refundSuccess}
  shop:
    address: ${SHOP_ADDRESS:北京市海淀区某某路 1 号}
  baidu:
    ak: ${BAIDU_AK:changeme}
```

图片上传依赖 S3 兼容对象存储（Docker 中为 SeaweedFS，默认 S3 端口 `8333`）；微信登录或支付不使用时可保留占位值。

### 6. 启动后端

```bash
cd background
mvn clean package -DskipTests
java -jar doupo-server/target/doupo-server-1.0-SNAPSHOT.jar
```

也可以在 IDE 中运行 `com.doupo.DoupoApplication`。

启动成功后：

- 服务地址：`http://localhost:8080`
- 接口文档：`http://localhost:8080/doc.html`

### 7. 启动管理后台

```bash
cd front/project-doupo-admin-vue-ts
npm install
npm run serve
```

访问 `http://localhost:8888`。

| 账号 | 密码 |
| --- | --- |
| `admin` | 初始化时设置的密码（示例为 `123456`） |

> 如果使用 Node.js 17+ 遇到 OpenSSL 相关构建错误，可切换到 Node.js 16，或设置 `NODE_OPTIONS=--openssl-legacy-provider` 后重试。

### 8. 运行用户端 H5

用户端源码位于 `front/doupo-uni`，沿用管理端的现代蓝色设计体系（主色 `#2563eb`）。

```bash
cd front/doupo-uni
npm install
npm run dev:h5
```

访问 `http://localhost:5174`。

- 默认请求 `http://localhost:8080`，可通过 `VITE_API_BASE_URL` 覆盖
- 本地调试可使用 `http://localhost:5174/?demo=1#/pages/index/index` 进入演示账号
- 生产构建：`npm run build:h5`，产物位于 `dist/build/h5`
- 生产部署需在 `DOUPO_CORS_ALLOWED_ORIGIN_PATTERNS` 中加入 H5 站点域名

### 9. 编译用户端微信小程序

```bash
cd front/doupo-uni
npm run build:mp-weixin
```

1. 使用微信开发者工具导入 `front/doupo-uni/dist/build/mp-weixin`。
2. 在 `src/manifest.json` 的 `mp-weixin.appid` 中填写自己的小程序 AppID，或使用测试号。
3. 在开发者工具的「本地设置」中勾选「不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书」。
4. 真机调试时，后端需使用 HTTPS 域名并加入小程序 request 合法域名。

### 10. 启动宣传落地页

```bash
cd landing
npm install
npm run dev
```

访问 `http://localhost:5173`。生产构建：

```bash
npm run build
```

## 接口文档

后端启动后访问 Knife4j 文档：

```text
http://localhost:8080/doc.html
```

文档按角色分为两组：

| 分组 | 路径前缀 | 鉴权请求头 |
| --- | --- | --- |
| 管理端接口 | `/admin/**` | `token` |
| 用户端接口 | `/user/**` | `authentication` |

支付回调路径为 `/notify/**`，WebSocket 地址为 `/ws/{sid}`。

仓库同时提供 Postman 接口集合：

- `project_interface/斗破快送-管理端接口.json`
- `project_interface/斗破快送-用户端接口.json`

## 部署说明

### Nginx 部署管理后台

1. 构建管理后台：

   ```bash
   cd front/project-doupo-admin-vue-ts
   npm install
   npm run build
   ```

2. 将 `dist/` 中的文件复制到 `front/nginx-1.20.2/html/sky/`。
3. 启动后端服务（默认 `8080` 端口）。
4. 启动 Nginx，访问 `http://localhost`。

仓库内的 Nginx 配置已完成以下转发：

| 路径 | 转发目标 |
| --- | --- |
| `/api/` | `http://localhost:8080/admin/` |
| `/user/` | `http://localhost:8080/user/` |
| `/ws/` | `http://localhost:8080/ws/`（WebSocket） |

> Nginx 所在路径不要包含中文，否则可能出现启动或静态资源访问异常。

### GitHub Pages 部署落地页

`.github/workflows/deploy-landing.yml` 会在 `landing/` 目录发生变更并推送到 `main` 或 `master` 分支时，自动构建并部署落地页。

- 部署地址：`https://siborne.github.io/doupo-take-out/`
- 手动触发：在 GitHub Actions 页面选择 `Deploy Landing Page to GitHub Pages`，点击 `Run workflow`

`landing/vite.config.ts` 中的 `base` 已设置为 `/doupo-take-out/`，与 GitHub Pages 子路径保持一致。

## 配置与安全

- `application-dev.yml` 已加入 `.gitignore`，不要将数据库密码、对象存储密钥、微信支付证书等敏感信息提交到仓库。
- 生产环境请修改 `application.yml` 中默认的 JWT 密钥，并使用独立的高强度密钥。
- 管理员密码使用 MD5 加盐存储，盐随密码记录保存；可在初始化工具中随时更换盐并重新写入管理员。
- MD5 仅用于兼容项目现有方案，不建议用于新的生产系统；生产环境建议迁移到 BCrypt 或 Argon2。
- 首次部署后应立即修改管理端默认账号密码。
- 微信支付回调地址必须是可公网访问的 HTTPS 地址；本地开发可使用内网穿透工具。
- 微信小程序正式发布前，需要配置服务器域名、隐私协议和合法业务域名。

## 常见问题

**后端启动时报 `Could not resolve placeholder 'doupo.xxx'`**

说明缺少 `application-dev.yml` 或配置项不完整，请按照[配置后端](#5-配置后端)补齐所有 `doupo.*` 属性。

**管理后台能打开但接口请求失败**

确认后端已在 `8080` 端口启动，并检查 `front/project-doupo-admin-vue-ts/.env.development` 中的 `VUE_APP_URL` 是否为 `http://localhost:8080/admin`。

**管理员登录提示密码错误**

SQL 脚本中的管理员密码只是占位值，请先运行 `tools/init-admin` 初始化管理员，并确认使用的密码与初始化时一致。

**小程序请求失败**

开发者工具中确认已关闭合法域名校验；真机调试需将后端部署到 HTTPS 域名，并在 `front/doupo-uni/.env.local` 中配置 `VITE_API_BASE_URL` 后重新构建小程序。

**图片上传或支付失败**

检查 SeaweedFS 容器是否正常运行（S3 端口 `8333`）、对象存储连接配置是否正确，以及微信登录、微信支付的密钥、商户号、证书路径和回调地址是否完整。

**Nginx 启动失败或页面 404**

确认 Nginx 路径不含中文，管理后台构建产物已复制到 `html/sky/`，后端服务运行在 `8080` 端口。

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
