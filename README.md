<p align="center">
  <img src="images/logoAndTitle.png" alt="斗破快送" width="360" />
</p>

<h1 align="center">斗破快送</h1>

<p align="center">面向餐饮商户的一站式在线点餐与外卖履约系统</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="License" /></a>
  <img src="https://img.shields.io/badge/Java-8%2B-orange.svg" alt="Java" />
  <img src="https://img.shields.io/badge/Spring%20Boot-2.7.3-6DB33F.svg" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Vue-2.6%20%2F%203.4-4FC08D.svg" alt="Vue" />
  <img src="https://img.shields.io/badge/WeChat-Mini%20Program-07C160.svg" alt="WeChat Mini Program" />
</p>

斗破快送是一套前后端分离的餐饮外卖系统，包含**商家管理后台**、**用户端 H5 / 微信小程序**、**Spring Boot 后端**和**宣传落地页**。项目覆盖菜单维护、购物车、下单支付、接单派送、订单统计等完整业务链路，适合课程设计、全栈学习和二次开发。

> 微信登录、微信支付需要自行申请并配置凭据；图片存储使用 Docker 内置的 SeaweedFS，不依赖外部 OSS。未配置微信能力时，管理后台仍可正常使用。

## 目录

- [项目预览](#项目预览)
- [功能模块](#功能模块)
- [系统架构](#系统架构)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [快速开始](#快速开始)
- [管理员初始化](#管理员初始化)
- [用户端开发](#用户端开发)
- [接口文档](#接口文档)
- [部署说明](#部署说明)
- [配置与安全](#配置与安全)
- [常见问题](#常见问题)
- [许可证](#许可证)

## 项目预览

<p align="center">
  <img src="front/doupo-uni/docs/screens/home.png" alt="点餐首页" width="19%" />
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

## 功能模块

### 商家管理后台

| 模块 | 主要能力 |
| --- | --- |
| 工作台 | 营业额、订单量、用户数等经营指标 |
| 数据统计 | 营业额、订单量、用户量趋势与销量 Top 10 |
| 订单管理 | 条件查询、详情、接单/拒单、取消、派送、完成、Excel 导出 |
| 菜品管理 | 增删改查、口味配置、图片上传、起售/停售 |
| 套餐管理 | 增删改查、关联菜品维护、起售/停售 |
| 分类管理 | 菜品分类与套餐分类的增删改查、排序 |
| 员工管理 | 增删改查、启用/禁用、重置密码 |
| 店铺状态 | 营业/打烊切换，状态保存至 Redis |
| 来单提醒 | 新订单与用户催单通过 WebSocket 实时通知 |

### 用户端（H5 / 微信小程序）

| 模块 | 主要能力 |
| --- | --- |
| 点餐首页 | 店铺状态、搜索、单点/套餐切换、分类菜单、规格选择 |
| 购物车 | 加购、减购、清空、数量与金额实时汇总 |
| 确认订单 | 收货地址、立即送达/预约时间、餐具数量、备注、费用明细 |
| 收银台 | 15 分钟支付倒计时、支付方式、确认支付 |
| 订单中心 | 历史订单筛选、订单详情、取消、催单、再来一单 |
| 地址管理 | 新增、编辑、删除、默认地址、三级地区选择 |
| 个人中心 | 账户状态、门店状态、地址与订单入口、联系商家 |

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

MySQL、Redis、SeaweedFS、管理员初始化工具与后端由根目录 `docker-compose.yml` 统一编排。首次启动会自动建表、导入演示数据，并生成加盐 MD5 管理员密码。

<p align="center">
  <img src="images/3.png" alt="技术架构" width="92%" />
</p>

## 技术栈

| 层级 | 技术 |
| --- | --- |
| 管理后台 | Vue 2.6、TypeScript、Element UI、ECharts 5、Vue Router、Vuex、Axios、Vue CLI 3 |
| 用户端 | uni-app 3 + Vue 3 + TypeScript，同一套源码编译 H5 与微信小程序 |
| 后端 | Spring Boot 2.7.3、Spring MVC、Spring Task、Spring Cache、MyBatis、PageHelper、JWT |
| 实时通信 | WebSocket（来单提醒、催单） |
| 数据与缓存 | MySQL 8、Redis 7、Druid、Spring Data Redis |
| 对象存储 | SeaweedFS（S3 兼容，图片元数据存 MySQL） |
| 外部服务 | 微信登录、微信支付 API v3 |
| 接口文档 | Knife4j / Swagger 2 |
| 宣传落地页 | Vue 3.4、Vite 5、TypeScript、Tailwind CSS 3、vue-i18n、Swiper |
| 部署与工具 | Docker / Compose、Nginx、GitHub Actions、Maven、Git |

## 项目结构

```text
doupo-take-out/
├── background/                          # 后端 Maven 多模块工程
│   ├── doupo-common/                    # 通用常量、异常、工具与配置属性
│   ├── doupo-pojo/                      # Entity、DTO、VO
│   └── doupo-server/                    # Controller、Service、Mapper、任务、WebSocket
├── front/
│   ├── project-doupo-admin-vue-ts/      # 商家管理后台（Vue 2 + TypeScript）
│   ├── doupo-uni/                       # 用户端 uni-app 源码（H5 / 微信小程序）
│   ├── mp-weixin/                       # 旧版小程序构建产物（仅作对照）
│   └── nginx-1.20.2/                    # Nginx 配置与静态资源目录
├── landing/                             # 宣传落地页（Vue 3 + Vite）
├── database/
│   ├── doupo.sql                        # 建库建表与示例数据
│   └── 数据库设计文档.md
├── deploy/
│   ├── mysql/                           # 图片表与演示数据脚本
│   └── seaweedfs/                       # SeaweedFS S3 配置
├── tools/
│   └── init-admin/                      # 管理员初始化工具（JDBC + 动态 MD5 盐）
├── project_interface/                   # 管理端 / 用户端 Postman 接口集合
└── images/                              # README 截图与架构图
```

## 快速开始

### 方式一：Docker Compose（推荐）

环境要求：Docker Desktop（含 Compose v2）。

```bash
docker compose up -d --build
```

首次启动会依次完成：

1. MySQL 导入 `database/doupo.sql`、图片表与演示数据；
2. `init-admin` 容器等待 MySQL 健康后，创建或更新管理员，密码使用随机盐 + MD5 写入；
3. 后端等待 MySQL、Redis、`init-admin` 全部就绪后启动。

默认端口：

| 服务 | 地址 |
| --- | --- |
| 后端 API | `http://localhost:8080` |
| 接口文档 | `http://localhost:8080/doc.html` |
| MySQL | `localhost:3307` |
| Redis | `localhost:6380` |
| SeaweedFS S3 | `http://localhost:8333` |

默认管理端账号为 `admin`，密码为 `123456`。生产环境请在首次启动前通过环境变量修改：

```bash
DOUPO_ADMIN_PASSWORD='your-strong-password' \
DOUPO_PASSWORD_SALT='your-custom-salt' \
docker compose up -d --build
```

本地调试微信登录时，Compose 默认开启模拟登录（`DOUPO_WECHAT_MOCK_ENABLED=true`），无需真实小程序凭据。接入真实微信登录时设置以下变量并重启后端：

```bash
DOUPO_WECHAT_APPID='你的小程序 AppID' \
DOUPO_WECHAT_SECRET='你的小程序 Secret' \
DOUPO_WECHAT_MOCK_ENABLED=false \
docker compose up -d backend
```

PowerShell：

```powershell
$env:DOUPO_ADMIN_PASSWORD = 'your-strong-password'
$env:DOUPO_PASSWORD_SALT = 'your-custom-salt'
docker compose up -d --build
```

### 方式二：本地开发

环境要求：

| 环境 | 建议版本 |
| --- | --- |
| JDK | 8+（推荐 8 或 11） |
| Maven | 3.6+ |
| MySQL | 8.0 |
| Redis | 6+ |
| Node.js | 管理后台 16，用户端 / 落地页 18+ |

#### 1. 初始化数据库

```bash
mysql -u root -p < database/doupo.sql
```

PowerShell 不支持 `<` 重定向时：

```powershell
cmd /c "mysql -u root -p < database\doupo.sql"
```

#### 2. 配置后端

创建 `background/doupo-server/src/main/resources/application-dev.yml`（该文件已被 `.gitignore` 忽略）：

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
    password: your-db-password
  redis:
    host: localhost
    port: 6379
    password:
    database: 0
  minio:
    endpoint: http://localhost:8333
    access-key: your-access-key
    secret-key: your-secret-key
    bucket: doupo-images
  alioss:
    endpoint: oss-cn-hangzhou.aliyuncs.com
    access-key-id: your-access-key-id
    access-key-secret: your-access-key-secret
    bucket-name: local-dev
  wechat:
    appid: your-appid
    secret: your-app-secret
    mchid: your-mchid
    mch-serial-no: your-mch-serial-no
    private-key-file-path: /path/to/wechat-private-key.pem
    api-v3-key: your-api-v3-key
    we-chat-pay-cert-file-path: /path/to/wechat-pay-cert.pem
    notify-url: http://localhost:8080/notify/pay
    refund-notify-url: http://localhost:8080/notify/refund
  shop:
    address: 北京市海淀区某某路 1 号
  baidu:
    ak: your-baidu-ak
```

也可以不创建该文件，改用 `DOUPO_DATASOURCE_*`、`DOUPO_REDIS_*`、`DOUPO_MINIO_*`、`DOUPO_WECHAT_*` 等环境变量启动。

#### 3. 启动 MySQL、Redis、SeaweedFS

只启动基础设施：

```bash
docker compose up -d mysql redis seaweedfs
```

#### 4. 初始化管理员

见[管理员初始化](#管理员初始化)。

#### 5. 启动后端

```bash
cd background
mvn clean package -DskipTests
java -jar doupo-server/target/doupo-server-1.0-SNAPSHOT.jar
```

也可以在 IDE 中运行 `com.doupo.DoupoApplication`。

#### 6. 启动管理后台

```bash
cd front/project-doupo-admin-vue-ts
npm install
npm run serve
```

访问 `http://localhost:8888`。若使用 Node.js 17+ 遇到 OpenSSL 构建错误，可切换到 Node.js 16，或设置 `NODE_OPTIONS=--openssl-legacy-provider`。

## 管理员初始化

`database/doupo.sql` 中的 `admin` 密码只是明文占位值，不能直接用于登录。项目不再在 SQL 中写入固定 MD5，而是由 `tools/init-admin` 通过 JDBC 动态生成：

```text
md5$<salt>$<md5(password + salt)>
```

盐会随密码一起保存在 `employee.password` 中，后端登录时从记录里解析盐，因此**修改盐不需要修改后端配置**。重复执行工具会更新同一个管理员，可用于重置密码或轮换盐。

### Docker 中初始化

`docker compose up` 会自动运行 `init-admin` 服务。已有 MySQL 数据卷不会重新执行初始化 SQL，需要手动重新运行：

```bash
DOUPO_ADMIN_PASSWORD='new-password' \
DOUPO_PASSWORD_SALT='new-salt' \
docker compose run --rm init-admin
```

PowerShell：

```powershell
$env:DOUPO_ADMIN_PASSWORD = 'new-password'
$env:DOUPO_PASSWORD_SALT = 'new-salt'
docker compose run --rm init-admin
```

### 本地 Java 工具

```powershell
cd tools/init-admin
$env:DOUPO_DB_PASSWORD = '你的数据库密码'
$env:DOUPO_ADMIN_PASSWORD = '123456'
$env:DOUPO_PASSWORD_SALT = 'my-salt'
mvn -q compile exec:java
```

也可以先打包再运行：

```bash
mvn -q -DskipTests package
java -jar target/init-admin.jar \
  --db-password '你的数据库密码' \
  --password '123456' \
  --salt 'my-salt'
```

| 参数 | 说明 | 默认值 |
| --- | --- | --- |
| `--db-url` | JDBC 地址 | `jdbc:mysql://localhost:3306/doupo_take_out...` |
| `--db-user` | 数据库用户名 | `root` |
| `--db-password` | 数据库密码 | 环境变量或交互输入 |
| `--username` | 管理员用户名 | `admin` |
| `--password` | 管理员密码 | 环境变量或交互输入 |
| `--salt` | 自定义盐 | 未提供时随机生成 |
| `--name` / `--phone` / `--sex` / `--id-number` | 管理员资料 | 与 SQL 示例一致 |

对应环境变量：`DOUPO_DB_URL`、`DOUPO_DB_USERNAME`、`DOUPO_DB_PASSWORD`、`DOUPO_ADMIN_USERNAME`、`DOUPO_ADMIN_PASSWORD`、`DOUPO_PASSWORD_SALT`。

盐最长 26 个字符，不能包含 `$`。PowerShell 中密码含 `$`、`&` 时请使用单引号赋值。

## 用户端开发

用户端源码位于 `front/doupo-uni`，是完整的 uni-app 3 + Vue 3 + TypeScript 工程，**同时包含 H5 和微信小程序源码**，不是只有构建产物。

### H5

```bash
cd front/doupo-uni
npm install
npm run dev:h5
```

访问 `http://localhost:5174`。默认请求 `http://localhost:8080`，可通过 `.env.local` 覆盖：

```bash
VITE_API_BASE_URL=http://localhost:8080
```

本地演示登录：

```text
http://localhost:5174/?demo=1#/pages/index/index
```

生产构建：

```bash
npm run build:h5
# 产物：dist/build/h5
```

部署 H5 时，需要在后端 `DOUPO_CORS_ALLOWED_ORIGIN_PATTERNS` 中加入 H5 站点域名。

### 微信小程序

```bash
cd front/doupo-uni
npm install
npm run build:mp-weixin
npm run check:mp
```

使用微信开发者工具导入 `front/doupo-uni/dist/build/mp-weixin`。

1. 在 `src/manifest.json` 的 `mp-weixin.appid` 中填写自己的 AppID，或使用测试号。
2. 在开发者工具「本地设置」中勾选「不校验合法域名、web-view（业务域名）、TLS 版本以及 HTTPS 证书」。
3. 开发者工具中可使用 `http://localhost:8080`；真机调试必须使用 HTTPS 域名，并加入小程序 request 合法域名。

图片地址会自动从 `/api/common/image/{id}` 改写为 `/user/common/image/{id}`，直连后端和经 Nginx 的 `/user/` 代理都能加载。

开发模式：

```bash
npm run dev:mp-weixin
```

## 接口文档

后端启动后访问 Knife4j：

```text
http://localhost:8080/doc.html
```

| 分组 | 路径前缀 | 鉴权请求头 |
| --- | --- | --- |
| 管理端 | `/admin/**` | `token` |
| 用户端 | `/user/**` | `authentication` |

分类、菜品、套餐、店铺状态与图片接口为公开接口；购物车、地址、订单等接口需要用户端 JWT。支付回调为 `/notify/**`，WebSocket 地址为 `/ws/{sid}`。

Postman 集合：

- `project_interface/斗破快送-管理端接口.json`
- `project_interface/斗破快送-用户端接口.json`

## 部署说明

### Nginx 部署管理后台

```bash
cd front/project-doupo-admin-vue-ts
npm install
npm run build
```

将 `dist/` 复制到 `front/nginx-1.20.2/html/sky/`，启动后端后运行 Nginx，访问 `http://localhost`。

| 路径 | 转发目标 |
| --- | --- |
| `/api/` | `http://localhost:8080/admin/` |
| `/user/` | `http://localhost:8080/user/` |
| `/ws/` | `http://localhost:8080/ws/`（WebSocket） |

Nginx 所在路径不要包含中文。

### GitHub Pages 部署落地页

`.github/workflows/deploy-landing.yml` 会在 `landing/` 变更并推送到 `main` 或 `master` 时自动构建部署。

- 地址：`https://siborne.github.io/doupo-take-out/`
- 手动触发：Actions 中选择 `Deploy Landing Page to GitHub Pages` → `Run workflow`

`landing/vite.config.ts` 的 `base` 已配置为 `/doupo-take-out/`。

## 配置与安全

- `application-dev.yml` 已被 `.gitignore` 忽略，不要提交数据库密码、对象存储密钥、微信支付证书等敏感信息。
- 生产环境必须修改默认 JWT 密钥、数据库密码、Redis 密码和管理员密码。
- 管理员密码使用动态盐 + MD5 存储；盐随密码保存，可通过 `tools/init-admin` 随时轮换。
- MD5 仅用于兼容项目现有方案，不建议用于新的生产系统；新系统建议使用 BCrypt 或 Argon2。
- 微信支付回调必须是可公网访问的 HTTPS 地址；本地开发可使用内网穿透。
- 小程序正式发布前需配置服务器域名、隐私协议和合法业务域名。

## 常见问题

**小程序首页没有数据，控制台出现 `401`**

分类、菜品、套餐属于公开只读接口。确认后端已放行 `/user/category/**`、`/user/dish/**`、`/user/setmeal/**`，并重新构建小程序；旧的构建产物不会自动更新。

**小程序报 `Cannot read property 'stopPullDownRefresh' of undefined`**

说明代码错误地使用了 `globalThis.uni`。微信小程序的 `uni` 是编译期注入的全局变量，应直接使用 `uni.stopPullDownRefresh()`、`uni.request()` 等写法。当前源码已修复，重新构建即可。

**小程序显示「已打烊」**

表示 Redis 中的店铺状态为 `0`。在管理后台切换为营业中，或检查 Redis 连接是否正常。

**小程序点击登录没反应或提示「微信登录未配置」**

后端默认使用 `local-dev` 占位凭据，无法调用微信接口。本地调试可设置 `DOUPO_WECHAT_MOCK_ENABLED=true`（Compose 已默认开启）；接入真实小程序时需配置 `DOUPO_WECHAT_APPID` 和 `DOUPO_WECHAT_SECRET`，并关闭模拟登录。

**小程序图片不显示**

确认后端 `/user/common/image/{id}` 能返回图片。用户端会把数据库中的 `/api/common/image/{id}` 自动改写到该公开接口；若使用旧构建产物，请重新执行 `npm run build:mp-weixin`。

**管理员登录提示密码错误**

SQL 中的密码只是占位值。请运行 `tools/init-admin` 或 `docker compose run --rm init-admin` 写入加盐密码，并使用初始化时设置的密码登录。

**后端启动报 `Could not resolve placeholder 'doupo.xxx'`**

缺少 `application-dev.yml` 或配置项不完整。按[配置后端](#2-配置后端)补齐 `doupo.*` 属性，或改用环境变量。

**管理后台接口请求失败**

确认后端运行在 `8080`，并检查 `front/project-doupo-admin-vue-ts/.env.development` 中的 `VUE_APP_URL` 是否为 `http://localhost:8080/admin`。

**图片上传或支付失败**

检查 SeaweedFS 是否正常（S3 端口 `8333`）、对象存储配置是否正确，以及微信登录/支付的 AppID、商户号、证书路径和回调地址是否完整。

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
