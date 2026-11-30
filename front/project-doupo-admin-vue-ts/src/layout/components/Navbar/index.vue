<template>
  <div class="navbar">
    <div class="statusBox">
      <hamburger id="hamburger-container"
                 :is-active="sidebar.opened"
                 class="hamburger-container"
                 @toggleClick="toggleSideBar" />
      <div class="store-status">
        <span v-if="status===1"
              class="businessBtn"><i class="status-dot" />营业中</span>
        <span v-else
              class="businessBtn closing"><i class="status-dot" />打烊中</span>
      </div>
    </div>

    <div :key="restKey"
         class="right-menu">
      <div class="rightStatus">
        <audio ref="audioVo"
               hidden>
          <source src="./../../../assets/preview.mp3" type="audio/mp3" />
        </audio>
        <audio ref="audioVo2"
               hidden>
          <source src="./../../../assets/reminder.mp3" type="audio/mp3" />
        </audio>
        <span class="navicon operatingState" @click="handleStatus"><i />营业状态设置</span>
      </div>
      <div class="avatar-wrapper">
        <div :class="shopShow?'userInfo':''"
             @mouseenter="toggleShow"
             @mouseleave="mouseLeaves">
          <el-button type="primary"
                     :class="shopShow?'active':''">
            {{ name }}<i class="el-icon-arrow-down" />
          </el-button>
          <div v-if="shopShow"
               class="userList">
            <p class="amendPwdIcon"
               @click="handlePwd">
              修改密码<i />
            </p>
            <p class="outLogin"
               @click="logout">
              退出登录<i />
            </p>
          </div>
        </div>
      </div>
    </div>
    <!-- 营业状态弹层 -->
    <el-dialog title="营业状态设置"
               :visible.sync="dialogVisible"
               width="25%"
               :show-close="false"
               class="navbar-status-dialog"
               append-to-body>
      <el-radio-group v-model="setStatus">
        <el-radio :label="1">
          营业中
          <span>当前餐厅处于营业状态，自动接收任何订单，可点击打烊进入店铺打烊状态。</span>
        </el-radio>
        <el-radio :label="0">
          打烊中
          <span>当前餐厅处于打烊状态，仅接受营业时间内的预定订单，可点击营业中手动恢复营业状态。</span>
        </el-radio>
      </el-radio-group>
      <span slot="footer"
            class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary"
                   @click="handleSave">确 定</el-button>
      </span>
    </el-dialog>
    <!-- end -->
    <!-- 修改密码 -->
    <Password :dialog-form-visible="dialogFormVisible"
              @handleclose="handlePwdClose" />
    <!-- end -->
  </div>
</template>

<script lang="ts">
import { Component, Vue, Watch } from 'vue-property-decorator'
import { AppModule } from '@/store/modules/app'
import { UserModule } from '@/store/modules/user'
import Breadcrumb from '@/components/Breadcrumb/index.vue'
import Hamburger from '@/components/Hamburger/index.vue'
import { getStatus, setStatus } from '@/api/users'
import Cookies from 'js-cookie'
import { debounce, throttle } from '@/utils/common'
import { setNewData, getNewData } from '@/utils/cookies'

// 接口
import { getCountUnread } from '@/api/inform'
// 修改密码弹层
import Password from '../components/password.vue'

@Component({
  name: 'Navbar',
  components: {
    Breadcrumb,
    Hamburger,
    Password,
  },
})
export default class extends Vue {
  private storeId = this.getStoreId
  private restKey: number = 0
  private websocket: WebSocket | null = null
  private socketRetry = 0
  private socketTimer: number | null = null
  private socketErrorNotified = false
  private socketClosedByUser = false
  private newOrder = ''
  private message = ''
  private audioIsPlaying = false
  private audioPaused = false
  private statusValue = true
  private audioUrl: './../../../assets/preview.mp3'
  private shopShow = false
  private dialogVisible = false
  private status = 1
  private setStatus = 1
  private dialogFormVisible = false
  private ountUnread = 0
  // get ountUnread() {
  //   return Number(getNewData())
  // }
  get sidebar() {
    return AppModule.sidebar
  }

  get device() {
    return AppModule.device.toString()
  }

  getuserInfo() {
    return UserModule.userInfo
  }

  get name() {
    return (UserModule.userInfo as any).name
      ? (UserModule.userInfo as any).name
      : JSON.parse(Cookies.get('user_info') as any).name
  }

  get getStoreId() {
    let storeId = ''
    if (UserModule.storeId) {
      storeId = UserModule.storeId
    } else if ((UserModule.userInfo as any).stores != null) {
      storeId = (UserModule.userInfo as any).stores[0].storeId
    }
    return storeId
  }
  mounted() {
    document.addEventListener('click', this.handleClose)
    //console.log(this.$store.state.app.statusNumber)
    // const msg = {
    //   data: {
    //     type: 2,
    //     content: '订单1653904906519客户催单，已下单23分钟，仍未接单。',
    //     details: '434'
    //   }
    // }
    this.getStatus()
  }
  created() {
    this.webSocket()
  }
  onload() {
  }
  destroyed() {
    this.closeSocket() //离开路由之后断开websocket连接
  }

  // 添加新订单提示弹窗
  webSocket() {
    const that = this as any
    if (typeof WebSocket == 'undefined') {
      that.$notify({
        title: '提示',
        message: '当前浏览器无法接收实时报警信息，请使用谷歌浏览器！',
        type: 'warning',
        duration: 0,
      })
      return
    }
    this.socketClosedByUser = false
    this.connectSocket()
  }

  // 解析 WebSocket 地址：支持相对路径、绝对地址，自动跟随页面协议使用 ws/wss
  private resolveSocketUrl(clientId: string): string {
    const configured = (process.env.VUE_APP_SOCKET_URL || '').trim()
    const pageScheme = window.location.protocol === 'https:' ? 'wss:' : 'ws:'

    if (!configured) {
      return `${pageScheme}//${window.location.host}/ws/${clientId}`
    }

    if (/^wss?:\/\//i.test(configured)) {
      return configured + clientId
    }

    if (configured.startsWith('//')) {
      return `${pageScheme}${configured}${clientId}`
    }

    const path = configured.startsWith('/') ? configured : `/${configured}`
    return `${pageScheme}//${window.location.host}${path}${clientId}`
  }

  private connectSocket() {
    const that = this as any
    const clientId = Math.random().toString(36).substr(2)
    const socketUrl = this.resolveSocketUrl(clientId)
    console.log(socketUrl, 'socketUrl')

    let socket: WebSocket
    try {
      socket = new WebSocket(socketUrl)
    } catch (e) {
      console.warn('WebSocket 连接创建失败', e)
      this.scheduleReconnect()
      return
    }

    this.websocket = socket

    socket.onopen = () => {
      console.log('浏览器WebSocket已打开')
      this.socketRetry = 0
      this.socketErrorNotified = false
    }

    socket.onmessage = (msg) => {
      that.$refs.audioVo.currentTime = 0
      that.$refs.audioVo2.currentTime = 0

      let jsonMsg: any
      try {
        jsonMsg = JSON.parse(msg.data)
      } catch (e) {
        console.warn('无法解析实时消息', msg.data)
        return
      }

      if (jsonMsg.type === 1) {
        that.$refs.audioVo.play()
      } else if (jsonMsg.type === 2) {
        that.$refs.audioVo2.play()
      }
      that.$notify({
        title: jsonMsg.type === 1 ? '待接单' : '催单',
        duration: 0,
        dangerouslyUseHTMLString: true,
        onClick: () => {
          that.$router
            .push(`/order?orderId=${jsonMsg.orderId}`)
            .catch((err) => {
              console.log(err)
            })
          setTimeout(() => {
            location.reload()
          }, 100)
        },
        message: `${
          jsonMsg.type === 1
            ? `<span>您有1个<span style=color:#2563eb>订单待处理</span>,${jsonMsg.content},请及时接单</span>`
            : `${jsonMsg.content}<span style='color:#2563eb;cursor: pointer'>去处理</span>`
        }`,
      })
    }

    socket.onerror = () => {
      // 连接失败由 onclose 统一安排重连，这里只在首次失败时提示，避免反复弹窗
      if (this.socketErrorNotified) return
      this.socketErrorNotified = true
      that.$notify({
        title: '错误',
        message: '服务器错误，无法接收实时报警信息，正在自动重连…',
        type: 'error',
        duration: 5000,
      })
    }

    socket.onclose = () => {
      console.log('WebSocket已关闭')
      if (this.websocket === socket) {
        this.websocket = null
      }
      this.scheduleReconnect()
    }
  }

  // 断线自动重连，间隔逐次递增，最长 30 秒
  private scheduleReconnect() {
    if (this.socketClosedByUser) return
    if (this.socketTimer !== null) return

    const delay = Math.min(1000 * Math.pow(2, this.socketRetry), 30000)
    this.socketRetry += 1
    console.log(`WebSocket ${delay}ms 后重连`)

    this.socketTimer = window.setTimeout(() => {
      this.socketTimer = null
      if (this.socketClosedByUser) return
      this.connectSocket()
    }, delay)
  }

  private closeSocket() {
    this.socketClosedByUser = true
    if (this.socketTimer !== null) {
      clearTimeout(this.socketTimer)
      this.socketTimer = null
    }
    if (this.websocket) {
      const socket = this.websocket
      this.websocket = null
      socket.onclose = null
      socket.close()
    }
  }

  private toggleSideBar() {
    AppModule.ToggleSideBar(false)
  }
  // 退出
  private async logout() {
    this.$store.dispatch('LogOut').then(() => {
      // location.href = '/'
      this.$router.replace({ path: '/login' })
    })
    // this.$router.push(`/login?redirect=${this.$route.fullPath}`)
  }
  // 获取未读消息
  async getCountUnread() {
    const { data } = await getCountUnread()
    if (data.code === 1) {
      // this.ountUnread = data.data
      AppModule.StatusNumber(data.data)
      // setNewData(data.data)
      // this.$message.success('操作成功！')
    } else {
      this.$message.error(data.msg)
    }
  }
  // 营业状态
  async getStatus() {
    const { data } = await getStatus()
    this.status = data.data
    this.setStatus = this.status
  }
  // 下拉菜单显示
  toggleShow() {
    this.shopShow = true
  }
  // 下拉菜单隐藏
  mouseLeaves() {
    this.shopShow = false
  }
  // 触发空白处下来菜单关闭
  handleClose() {
    // clearTimeout(this.leave)
    // this.shopShow = false
  }
  // 设置营业状态
  handleStatus() {
    this.dialogVisible = true
  }
  // 营业状态设置
  async handleSave() {
    const { data } = await setStatus(this.setStatus)
    if (data.code === 1) {
      this.dialogVisible = false
      this.getStatus()
    }
  }
  // 修改密码
  handlePwd() {
    this.dialogFormVisible = true
  }
  // 关闭密码编辑弹层
  handlePwdClose() {
    this.dialogFormVisible = false
  }
}
</script>

<style lang="scss" scoped>
.navbar {
  height: 64px;
  position: relative;
  background: rgba(255, 255, 255, 0.94);
  border-bottom: 1px solid #e8eef6;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.03);
  z-index: 9;

  .statusBox {
    float: left;
    height: 100%;
    align-items: center;
    display: flex;
  }
  .hamburger-container {
    display: flex;
    align-items: center;
    height: 100%;
    padding: 0 14px 0 22px;
    cursor: pointer;
    color: #475569;
    transition: background 0.2s ease;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: #f1f5f9;
    }
  }

  .store-status {
    display: flex;
    align-items: center;
    height: 100%;
    margin-left: 6px;
  }

  .breadcrumb-container {
    float: left;
  }
  .right-menu {
    float: right;
    display: flex;
    align-items: center;
    height: 100%;
    margin-right: 24px;
    color: #475569;
    font-size: 14px;

    span {
      padding: 0 12px;
      display: inline-flex;
      align-items: center;
      cursor: pointer;
      border-radius: 8px;
      transition: color 0.2s ease, background-color 0.2s ease;
    }
    .amendPwdIcon {
      i {
        width: 18px;
        height: 18px;
        background: url(./../../../assets/icons/btn_gaimi@2x.png) no-repeat;
        background-size: contain;
        margin-top: 8px;
      }
    }
    .outLogin {
      i {
        width: 18px;
        height: 18px;
        background: url(./../../../assets/icons/btn_close@2x.png) no-repeat 100%
          100%;
        background-size: contain;
        margin-top: 8px;
      }
    }
    .outLogin {
      cursor: pointer;
    }

    &:focus {
      outline: none;
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      color: #ffffff;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    // .avatar-container {
    // margin-right: 30px;

    // }
  }
  .rightStatus {
    height: 100%;
    display: flex;
    align-items: center;
    float: left;
  }
  .avatar-wrapper {
    margin-left: 16px;
    position: relative;
    float: right;
    width: 128px;
    text-align: left;
    .user-avatar {
      cursor: pointer;
      width: 40px;
      height: 40px;
      border-radius: 10px;
    }

    .el-icon-caret-bottom {
      cursor: pointer;
      position: absolute;
      right: -20px;
      top: 25px;
      font-size: 12px;
    }

    .el-button--primary {
      background: #f1f5f9;
      border: 1px solid #e2e8f0;
      color: #334155;
      border-radius: 9px;
      padding-top: 0px;
      padding-bottom: 0px;
      position: relative;
      width: 128px;
      padding-left: 12px;
      text-align: left;
      height: 38px;
      line-height: 36px;
      transition: background-color 0.2s ease, border-color 0.2s ease;

      &:hover,
      &:focus {
        background: #eaf2ff;
        border-color: #bfdbfe;
        color: $primary;
      }

      &.active {
        background: #eaf2ff;
        border-color: #bfdbfe;
        color: $primary;
        .el-icon-arrow-down {
          transform: rotate(225deg) translateY(-2px);
        }
      }
    }
  }
  .businessBtn {
    height: 28px;
    line-height: 26px;
    background: #ecfdf5;
    border: 1px solid #bbf7d0;
    border-radius: 999px;
    display: inline-flex;
    align-items: center;
    padding: 0 11px;
    color: #15803d;
    font-size: 12px;
    font-weight: 600;
    letter-spacing: 0.2px;

    .status-dot {
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: #22c55e;
      margin-right: 6px;
      box-shadow: 0 0 0 3px rgba(34, 197, 94, 0.14);
    }
  }
  .closing {
    background: #f8fafc;
    border-color: #e2e8f0;
    color: #64748b;

    .status-dot {
      background: #94a3b8;
      box-shadow: 0 0 0 3px rgba(148, 163, 184, 0.16);
    }
  }
  .navicon {
    color: #64748b;

    i {
      display: inline-block;
      width: 18px;
      height: 18px;
      vertical-align: sub;
      margin: 0 4px 0 0;
    }

    &:hover {
      color: $primary;
      background: $primary-soft;
    }
  }
  .operatingState {
    i {
      background: url('./../../../assets/icons/time.png') no-repeat;
      background-size: contain;
      opacity: 0.72;
    }
  }
  .mesCenter {
    i {
      background: url('./../../../assets/icons/msg.png') no-repeat;
      background-size: contain;
    }
  }
  // .el-badge__content.is-fixed {
  //   top: 20px;
  //   right: 6px;
  // }
}
</style>
<style lang="scss">
.el-notification {
  // background: rgba(255, 255, 255, 0.71);
  width: 419px !important;
  .el-notification__title {
    margin-bottom: 14px;
    color: $gray-1;
    .el-notification__content {
      color: $gray-2;
    }
  }
}
.navbar {
  .el-badge__content.is-fixed {
    top: 24px;
    right: 2px;
    width: 18px;
    height: 18px;
    font-size: 10px;
    line-height: 16px;
    font-size: 10px;
    border-radius: 50%;
    padding: 0;
  }
  .badgeW {
    .el-badge__content.is-fixed {
      width: 30px;
      border-radius: 20px;
    }
  }
}

.navbar-status-dialog {
  .el-dialog {
    min-width: auto !important;
  }
  .el-dialog__header {
    height: 64px;
    line-height: 64px;
    background: #f8fafc;
    padding: 0 30px;
    font-size: 16px;
    color: $gray-1;
    border-bottom: 1px solid #eef2f7;
  }
  .el-dialog__body {
    padding: 10px 30px 30px;
    .el-radio,
    .el-radio__input {
      white-space: normal;
    }
    .el-radio__label {
      padding-left: 5px;
      color: $text;
      font-weight: 600;
      span {
        display: block;
        line-height: 20px;
        padding-top: 12px;
        color: $gray-2;
        font-weight: normal;
      }
    }
    .el-radio__input.is-checked .el-radio__inner {
      &::after {
        background: $primary;
      }
    }
    .el-radio-group {
      & > .is-checked {
        border: 1px solid $primary;
        background: $primary-soft;
      }
    }
    .el-radio {
      width: 100%;
      background: #f8fafc;
      border: 1px solid #e2e8f0;
      border-radius: 10px;
      padding: 14px 22px;
      margin-top: 20px;
    }
  }
}
.el-icon-arrow-down {
  width: 8px;
  height: 8px;
  margin-left: 10px;
  border-right: 1.5px solid currentColor;
  border-bottom: 1.5px solid currentColor;
  transform: rotate(45deg) translateY(-2px);
  transition: transform 0.2s ease;

  &:before {
    content: '';
  }
}

.userList {
  position: absolute;
  top: 42px;
  left: 0;
  z-index: 99;
  width: 100%;
  background: #fff;
  border: 1px solid #e8eef6;
  box-shadow: 0 12px 32px rgba(15, 23, 42, 0.12);
  border-radius: 10px;
  line-height: 38px;
  padding: 6px;

  &::before {
    content: '';
    position: absolute;
    top: -8px;
    left: 0;
    right: 0;
    height: 8px;
  }

  p {
    cursor: pointer;
    height: 32px;
    line-height: 32px;
    padding: 0 10px;
    border-radius: 7px;
    color: #475569;
    transition: color 0.2s ease, background-color 0.2s ease;

    i {
      margin-left: 10px;

      vertical-align: middle;
      margin-top: 4px;
      float: right;
    }
    &:hover {
      color: $primary;
      background: $primary-soft;
    }
  }
}
.msgTip {
  color: $primary;
  padding: 0 5px;
}
// .el-dropdown{
//   .el-button--primary{
//     height: 32px;
//     background: rgba(255,255,255,0.52);
//     border-radius: 4px;
//     padding-top: 0px;
//     padding-bottom: 0px;
//   }
//   margin-top: 2px;
// }
// .el-popper{
//   top: 45px !important;
//   padding-top: 50px !important;
//   border-radius: 0 0 4px 4px;
// }
// .el-popper[x-placement^=bottom] .popper__arrow::after,.popper__arrow{
//   display: none !important;
// }
</style>
