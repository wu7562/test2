<template>
  <c-dialog ref="dialog" :persistent-fg="true">
    <v-card class="d-flex dialog_text">
      <div
        class="pa-2 nouki_header d-flex justify-center align-center flex-row"
      >
        <span class="header_ttl">確認</span>
      </div>
      <!-- 確認文 -->
      <v-card-text
        class="ma-3 redStr"
        style="text-align: center; line-height: 26px"
      >
        <p>
          未確定の提案が残っています。<br />
          このままログアウトしますか。
        </p>
      </v-card-text>
      <!-- OK/戻る -->
      <v-card-actions class="justify-center">
        <c-btn text="OK" @click="clickOk()" class="nouki_btn" />
        <c-btn text="戻る" @click="closeDialog()" class="nouki_btn_cancel" />
      </v-card-actions>
    </v-card>
  </c-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import CBtn from '../control/CBtn.vue'
import CDialog from '../control/CDialog.vue'
import { performLogout } from '@/util/logout'

/** ダイアログ */
const dialog = ref<InstanceType<typeof CDialog>>()

/**
 * OKボタン押下処理
 */
async function clickOk() {
  await performLogout()
  dialog.value!.closeDialog()
}

/**
 *  クローズ処理
 */
function closeDialog(): void {
  dialog.value!.closeDialog()
}

/**
 * ダイアログを表示する
 */
function show(): void {
  dialog.value!.show()
}

defineExpose({
  show,
})
</script>
<style>
@import '../../styles/style_dialog.css';
@import '../../styles/style_logout_dialog.css';
</style>
