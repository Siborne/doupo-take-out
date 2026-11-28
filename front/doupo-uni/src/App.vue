<script setup lang="ts">
import { onLaunch } from '@dcloudio/uni-app'
import { restore } from './store'

onLaunch(() => {
  restore()
})
</script>

<style lang="scss">
@import './styles/global.scss';
</style>
