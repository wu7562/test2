<template>
  <c-dialog ref="dialog" :persistent-fg="true">
    <v-card class="d-flex dialog_size dialog_size_m">
      <div
        class="pa-2 nouki_header d-flex justify-center align-center flex-row"
      >
        <span class="header_ttl">確認</span>
      </div>
      <!-- 確認文 -->
      <v-card-text class="ma-1" style="text-align: center; line-height: 26px">
        この提案はすでに確定されています<br />
        ({{ usr_nm }} - {{ kt_date }})<br />
        画面を更新して確定した提案を表示します。
      </v-card-text>
      <!-- OK -->
      <v-card-actions class="justify-center">
        <c-btn text="OK" @click="clickOK()" class="nouki_btn" />
      </v-card-actions>
    </v-card>
  </c-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import CBtn from '../control/CBtn.vue'
import CDialog from '../control/CDialog.vue'
import { setHourMinuteFormat } from '@/util/systemTime'

/**
 * props　表示項目
 */
interface Props {
  //他の作業者の名前
  usr_nm: string
}
defineProps<Props>()
/** ダイアログ */
const dialog = ref<InstanceType<typeof CDialog>>()
/** 確定日時 */
const kt_date = ref<string>(' ')

/**
 * 親コンポーネントのイベント処理を行う
 */
const emits = defineEmits<{ (e: 'updateOrderProposal'): void }>()

/**
 * OKボタン押下処理
 */
function clickOK(): void {
  dialog.value!.closeDialog()
  emits('updateOrderProposal')
}

/**
 * ダイアログを表示する
 */
function show(kt_ymd: string): void {
  kt_date.value = setHourMinuteFormat(kt_ymd)
  dialog.value!.show()
}

defineExpose({
  show,
})
</script>
<style>
@import '../../styles/style_dialog.css';
</style>
