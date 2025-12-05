<template>
  <!-- 画面下部横スクロール -->
  <div ref="horizontalScrollRef" class="fixed-scrollbar"  @scroll="onHorizontalScroll">
    <div :style="{ width: horizontalScrollStyle + 'px' , height: '1px'}"></div>
  </div>
  <!-- 画面幅変更時、横スクロール幅変更 -->
  <span v-resize="onHorizontalScrollResize"></span>
</template>

<script setup lang="ts">
import { onMounted, Ref, ref, watch, nextTick } from 'vue'

/** propsを定義 */
interface props {
  // 検索件数
  offset: Number
}
const props = defineProps<props>()

/** 画面下部横スクロール定義 */
const horizontalScrollRef: Ref<HTMLFormElement | null> = ref(null)
/** 画面下部横スクロールスタイル */
const horizontalScrollStyle: Ref<number> = ref(0)

/**
 * テーブル横スクロールと画面下部横スクロール同期
 */
const onHorizontalScroll = () => {
  // スクロール時もスクロール横幅を取り直す
  onHorizontalScrollResize()
  // 一覧テーブルの設定値を取得
  const tableWrapper = document.querySelector('.v-table__wrapper') as HTMLElement | null;
  if (tableWrapper && horizontalScrollRef.value) {
    // 一覧テーブルの横スクロールの値を画面下部の横スクロールの値に設定
    tableWrapper.scrollLeft = horizontalScrollRef.value.scrollLeft
  }
}

/**
 * スクロール横幅設定
 */
const onHorizontalScrollResize = () => {
  // 一覧テーブルの設定値を取得
  const tableWrapper = document.querySelector('.v-table__wrapper') as HTMLElement | null;
  if (tableWrapper) {
    // 一覧テーブルの横幅を取得
    const tableWidth = tableWrapper.scrollWidth
    // マージン分を取得 ※全体の横幅-画面に表示されているテーブルの横幅
    const marginWidth = window.innerWidth - tableWrapper.offsetWidth
    // 画面下部スクロールの横幅をテーブル横幅と合わせる(マージン分を考慮)
    horizontalScrollStyle.value = tableWidth + marginWidth
  }
}

/** 
 * 検索回数監視メソッド 
 */
watch(() => props.offset, async (newVal) => {
    // DOM描画完了を待つ
    await nextTick()
    // 検索時DOM描画完後、テーブルの横幅にあわせてスクロール横幅再設定
    onHorizontalScrollResize()
})
</script>
<style scoped>
/** PCの場合のみ適応 */
/** スクロールの位置設定 */
@media screen and (min-width: 800px), (pointer: fine) {
  .fixed-scrollbar {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    height: max(15px, 1.5%);
    overflow-x: auto;
    background-color: #e1f3fc;
    z-index: 1000;
    isolation: isolate;
  }
}
</style>
