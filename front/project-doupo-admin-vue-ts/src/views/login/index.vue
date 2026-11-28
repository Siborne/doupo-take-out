<template>
  <div class="login">
    <div class="login-box">
      <div class="login-visual">
        <img src="@/assets/login/login-l.png" alt="" />
      </div>
      <div class="login-form">
        <el-form ref="loginForm" :model="loginForm" :rules="loginRules">
          <div class="login-form-title">
            <img
              src="@/assets/login/icon_logo.png"
              style="width: 150px; height: auto"
              alt=""
            />
            <!-- <span class="title-label">斗破快送</span> -->
          </div>
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              type="text"
              auto-complete="off"
              placeholder="账号"
              prefix-icon="el-icon-user"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              prefix-icon="el-icon-lock"
              @keyup.enter.native="handleLogin"
            />
          </el-form-item>
          <el-form-item style="width: 100%">
            <el-button
              :loading="loading"
              class="login-btn"
              size="medium"
              type="primary"
              style="width: 100%"
              @click.native.prevent="handleLogin"
            >
              <span v-if="!loading">登录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { Component, Vue, Watch } from 'vue-property-decorator'
import { Route } from 'vue-router'
import { Form as ElForm, Input } from 'element-ui'
import { UserModule } from '@/store/modules/user'
import { isValidUsername } from '@/utils/validate'

@Component({
  name: 'Login',
})
export default class extends Vue {
  private validateUsername = (rule: any, value: string, callback: Function) => {
    if (!value) {
      callback(new Error('请输入用户名'))
    } else {
      callback()
    }
  }
  private validatePassword = (rule: any, value: string, callback: Function) => {
    if (value.length < 6) {
      callback(new Error('密码必须在6位以上'))
    } else {
      callback()
    }
  }
  private loginForm = {
    username: 'admin',
    password: '123456',
  } as {
    username: String
    password: String
  }

  loginRules = {
    username: [{ validator: this.validateUsername, trigger: 'blur' }],
    password: [{ validator: this.validatePassword, trigger: 'blur' }],
  }
  private loading = false
  private redirect?: string

  @Watch('$route', { immediate: true })
  private onRouteChange(route: Route) {}

  // 登录
  private handleLogin() {
    ;(this.$refs.loginForm as ElForm).validate(async (valid: boolean) => {
      if (valid) {
        this.loading = true
        await UserModule.Login(this.loginForm as any)
          .then((res: any) => {
            if (String(res.code) === '1') {
              this.$router.push('/')
            } else {
              // this.$message.error(res.msg)
              this.loading = false
            }
          })
          .catch(() => {
            // this.$message.error('用户名或密码错误！')
            this.loading = false
          })
      } else {
        return false
      }
    })
  }
}
</script>

<style lang="scss">
.login {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  overflow: hidden;
  background:
    radial-gradient(circle at 15% 15%, rgba(59, 130, 246, 0.28), transparent 34%),
    radial-gradient(circle at 85% 80%, rgba(37, 99, 235, 0.22), transparent 36%),
    linear-gradient(135deg, #071426 0%, #0f2a52 55%, #143b70 100%);
}

.login-box {
  position: relative;
  z-index: 1;
  width: 1000px;
  height: 474px;
  border-radius: 20px;
  overflow: hidden;
  display: flex;
  background: #ffffff;
  box-shadow: 0 30px 80px rgba(2, 8, 23, 0.35);
}

.login-visual {
  position: relative;
  width: 60%;
  height: 100%;
  overflow: hidden;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    filter: saturate(0.55) contrast(1.02);
  }

  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background: linear-gradient(
      140deg,
      rgba(7, 20, 38, 0.76) 0%,
      rgba(30, 64, 175, 0.52) 55%,
      rgba(37, 99, 235, 0.42) 100%
    );
  }
}

.title {
  margin: 0px auto 10px auto;
  text-align: left;
  color: $gray-2;
}

.login-form {
  background: #ffffff;
  width: 40%;
  border-radius: 0 20px 20px 0;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;

  .el-form {
    width: 260px;
  }
  .el-form-item {
    margin-bottom: 24px;
  }
  .el-form-item.is-error .el-input__inner {
    border: 1px solid #fca5a5 !important;
    border-radius: 10px;
    background: #fff !important;
  }
  .input-icon {
    height: 32px;
    width: 18px;
    margin-left: -2px;
  }
  .el-input__inner {
    border: 1px solid #dbe3ee;
    border-radius: 10px;
    font-size: 13px;
    font-weight: 400;
    color: #0f172a;
    height: 46px;
    line-height: 44px;
    padding-left: 40px;
    background: #f8fafc;
    transition: border-color 0.2s ease, box-shadow 0.2s ease,
      background-color 0.2s ease;

    &:hover {
      border-color: #bfdbfe;
    }

    &:focus {
      border-color: $primary;
      background: #ffffff;
      box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.12);
    }
  }
  .el-input__prefix {
    left: 12px;
    color: #94a3b8;
  }
  .el-input--prefix .el-input__inner {
    padding-left: 40px;
  }
  .el-input__inner::placeholder {
    color: #94a3b8;
  }
  .el-form-item--medium .el-form-item__content {
    line-height: 46px;
  }
  .el-input--medium .el-input__icon {
    line-height: 46px;
  }
}

.login-btn {
  border-radius: 10px;
  padding: 13px 20px !important;
  margin-top: 8px;
  font-weight: 600;
  font-size: 14px;
  border: 0;
  color: #ffffff;
  background-color: $primary;
  box-shadow: 0 10px 24px rgba(37, 99, 235, 0.28);

  &:hover,
  &:focus {
    background-color: $primary-hover;
    color: #ffffff;
  }
}
.login-form-title {
  height: 40px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 32px;

  img {
    width: 149px;
    height: auto;
  }
  .title-label {
    font-weight: 600;
    font-size: 20px;
    color: $gray-1;
    margin-left: 10px;
  }
}

@media (max-width: 1100px) {
  .login-box {
    width: calc(100% - 48px);
    max-width: 1000px;
  }
}

@media (max-width: 860px) {
  .login-box {
    width: calc(100% - 40px);
    height: auto;
    min-height: 0;
  }

  .login-visual {
    display: none;
  }

  .login-form {
    width: 100%;
    border-radius: 20px;
    padding: 48px 20px;
  }
}
</style>
