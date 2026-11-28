<template>
  <div class="container">
    <h2 class="homeTitle">
      今日数据<i>{{ days[1] }}</i
      ><span><router-link to="statistics">详细数据</router-link></span>
    </h2>
    <div class="overviewBox">
      <ul>
        <li class="metric-card">
          <div class="metric-head">
            <p class="tit">营业额</p>
            <span class="metric-icon"><i class="el-icon-wallet"></i></span>
          </div>
          <p class="num">¥ {{ Number(overviewData.turnover || 0).toFixed(2) }}</p>
        </li>
        <li class="metric-card">
          <div class="metric-head">
            <p class="tit">有效订单</p>
            <span class="metric-icon"><i class="el-icon-document"></i></span>
          </div>
          <p class="num">{{ overviewData.validOrderCount }}</p>
        </li>
        <li class="metric-card">
          <div class="metric-head">
            <p class="tit">订单完成率</p>
            <span class="metric-icon"><i class="el-icon-data-line"></i></span>
          </div>
          <p class="num">
            {{ (overviewData.orderCompletionRate * 100).toFixed(0) }}%
          </p>
        </li>
        <li class="metric-card">
          <div class="metric-head">
            <p class="tit">平均客单价</p>
            <span class="metric-icon"><i class="el-icon-coin"></i></span>
          </div>
          <p class="num">¥ {{ Number(overviewData.unitPrice || 0).toFixed(2) }}</p>
        </li>
        <li class="metric-card">
          <div class="metric-head">
            <p class="tit">新增用户</p>
            <span class="metric-icon"><i class="el-icon-user"></i></span>
          </div>
          <p class="num">{{ overviewData.newUsers }}</p>
        </li>
      </ul>
    </div>
  </div>
</template>
<script lang="ts">
import { Component, Vue, Prop } from 'vue-property-decorator'
import { getday } from '@/utils/formValidate'
@Component({
  name: 'Overview',
})
export default class extends Vue {
  @Prop() private overviewData!: any
  get days() {
    return getday()
  }
}
</script>
