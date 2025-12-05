<template>
  <c-btn :text="text" @click="back()" :class="classArrowBtn">
    {{ text }}
  </c-btn>
</template>

<script setup lang="ts">
import CBtn from '@/components/control/CBtn.vue'
import { useRouter } from 'vue-router'
import * as Names from '@/router/names'

/**
 * props　項目
 */
interface Props {
  text: string
  pushName: string
  classArrowBtn: string
}

const router = useRouter()

/**
 * props デフォルト値
 */
const props = withDefaults(defineProps<Props>(), { pushName: '' })

/**
 * 戻るボタン押下イベント
 */
function back(): void {
  // pushNameが指定されている場合はpush、そうでなければ戻る
  if (props.pushName) {
    router.push({
      name: props.pushName,
    })
  } else {
    // 前画面が存在しない場合は一律「提案確認画面」へ戻る
    if (window.history.length >= 2) {
      router.go(-1)
    } else {
      router.push({
        name: Names.ORDER_PROPOSAL,
      })
    }
  }
}
</script>
<style lang="css" scoped>
@import '../../styles/style_CArrowBtn.css';
</style>
