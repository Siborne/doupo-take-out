<template>
  <div class="error-page">
    <div class="error-card">
      <div class="error-badge">404</div>
      <h1>页面走丢了</h1>
      <p>你访问的页面不存在，或已被移动到其他位置。</p>
      <el-button type="primary" size="medium" @click="goHome">
        返回工作台
      </el-button>
    </div>
  </div>
</template>

<script lang="ts">
import { Component, Vue } from 'vue-property-decorator'

@Component({
  name: 'Page404',
})
export default class extends Vue {
  private goHome() {
    this.$router.push('/')
  }
}
</script>

<style lang="scss" scoped>
.error-page {
  min-height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background:
    radial-gradient(circle at 20% 20%, rgba(37, 99, 235, 0.1), transparent 30%),
    radial-gradient(circle at 80% 80%, rgba(59, 130, 246, 0.08), transparent 32%),
    $bgColor;
}

.error-card {
  width: 520px;
  padding: 56px 48px;
  text-align: center;
  background: #ffffff;
  border: 1px solid #e8eef6;
  border-radius: 24px;
  box-shadow: 0 24px 60px rgba(15, 23, 42, 0.08);

  h1 {
    margin: 24px 0 10px;
    color: $gray-1;
    font-size: 24px;
    font-weight: 700;
  }

  p {
    margin: 0 0 28px;
    color: $gray-2;
    font-size: 14px;
    line-height: 1.7;
  }
}

.error-badge {
  font-size: 96px;
  line-height: 1;
  font-weight: 800;
  letter-spacing: -4px;
  background: linear-gradient(135deg, $primary 0%, $primary-light 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}
</style>
