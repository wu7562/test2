<template>
  <div class="indexbar_wrap" :style="'height:' + tableHeight + 'px'">
    <span
      v-for="(index, index_num) in indexes"
      class="my-4 clickIndex"
      @click="indexClicked(index_num)"
    >
      {{ index.label }}
    </span>
  </div>
</template>

<script setup lang="ts">
import { Index } from '@/types/index'

/**
 * 親コンポーネントへ送るイベントの定義
 */
const emits = defineEmits<{
  (e: 'indexClicked', index_num: number): void
}>()

/** propsを定義 */
interface props {
  // 表示するindexの一覧
  indexes: Array<Index>
  // テーブルの高さ
  tableHeight: number
}

const props = defineProps<props>()

/**
 * インデックスバーが押された場合の挙動
 * @param index_num 押されたインデックスバーの番号(0始まり)
 */
function indexClicked(index_num: number) {
  emits('indexClicked', index_num)
}
</script>
