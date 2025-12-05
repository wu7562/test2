<template>
  <v-dialog v-model="dialogShow" class="d-flex align-start" >
    <v-card class="my-2">
      <v-container>
        <v-row>
          <v-col class="d-flex justify-center dialog-text" style="line-height: 1.6; text-align: center; white-space: nowrap;"
            >   入力内容が保存されていません。<br />
            内容を破棄して本画面を閉じてよろしいですか？<br />
            
          </v-col>
        </v-row>
        <v-row class="d-flex justify-center">
          <v-col cols="auto"
            ><v-btn
              class="text-black nouki_btn_outlined"
              variant="outlined"
              @click="onclickCancel()"
              >キャンセル</v-btn
            ></v-col
          >
          <v-col cols="auto" class="d-flex justify-end"
            ><c-btn
              class="nouki_btn"
              text="OK"
              prependIcon=""
              color=""
              :disabled="false"
              @click="onclickOk()"
          /></v-col>
        </v-row>
      </v-container>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import CBtn from '@/components/control/CBtn.vue'
import { onMounted, watch } from 'vue'

/**
 * props　表示項目
 */
interface Props {
  dialogShowProp: boolean
}
defineProps<Props>()

/** ダイアログ開閉フラグ */
const dialogShow = defineModel<boolean>('dialogShowProp')

const onclickOk = () => {
  resolve('confirm')
  dialogShow.value = false
}

const onclickCancel = () => {
  resolve('cancel')
  dialogShow.value = false
}

let resolve: (action: 'cancel' | 'confirm') => void

const openDialog: () => Promise<'cancel' | 'confirm'> = async () => {
  dialogShow.value = true
  return await new Promise<'cancel' | 'confirm'>((res) => {
    resolve = res
  })
}

defineExpose({
  openDialog,
})

watch(dialogShow, (newVal) => {
  if (!newVal && resolve) {
    resolve('cancel')
  }
})
</script>

<style>
@media (max-width: 600px) {
  .dialog-text {
    font-size: 0.9rem;
  }
}
</style>
