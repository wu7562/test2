<template>
  <v-card variant="outlined">
    <v-container style="font-size: large">
      <v-row class="d-flex align-center">
        <v-col cols="auto" class="pb-0" style="color: red; font-size: x-large"
          >*</v-col
        >
        <v-col class="pl-0"
          ><v-textarea
            :model-value="prescriptionName"
            variant="outlined"
            density="compact"
            label="処方元医療機関"
            :rules="[unknownPrescriptionFlag || requireRule('処方元医療機関')]"
            hide-details="auto"
            :readonly="unknownPrescriptionFlag || currentMode === viewMode"
            :append-inner-icon="currentMode === viewMode ? '' : mdiMagnify"
            @click="
              currentMode === viewMode ? '' : (tokuisakiSearchDialogFlag = true)
            "
            rows="1"
            auto-grow
          ></v-textarea
        ></v-col>
        <v-col cols="auto">
          <v-row>
            <v-col cols="auto" class="pr-0 d-flex align-center">不明</v-col
            ><v-col cols="auto" class="pl-0"
              ><v-checkbox-btn
                v-model="unknownPrescriptionFlag"
                @change="onChangeUnknownPrescription"
                :disabled="currentMode === viewMode"
            /></v-col>
          </v-row>
        </v-col>
      </v-row>

      <SearchDCFCodeDialog
        v-model:dialogShowProp="tokuisakiSearchDialogFlag"
        @selectResult="setSearchResult"
      ></SearchDCFCodeDialog>
      <v-row v-if="unknownPrescriptionFlag" class="d-flex align-center">
        <v-col cols="auto" class="py-0" style="color: red; font-size: x-large"
          >*</v-col
        >
        <v-col class="pt-1 pl-0">
          <v-textarea
            v-model="unknownPrescriptionReason_Text"
            variant="outlined"
            density="compact"
            label="不明理由"
            maxlength="200"
            :rules="[!unknownPrescriptionFlag || requireRule('不明理由')]"
            hide-details="auto"
            :readonly="currentMode === viewMode"
            rows="1"
            auto-grow
          ></v-textarea>
        </v-col>
      </v-row>
      <v-row class="d-flex align-center">
        <v-col cols="auto" class="pb-0" style="color: red; font-size: x-large"
          >*</v-col
        >
        <v-col class="pl-0"
          ><v-textarea
            v-model.trim="clinic"
            variant="outlined"
            density="compact"
            label="診療科"
            maxlength="40"
            :rules="[unknownClinicFlag || requireRule('診療科')]"
            hide-details="auto"
            :readonly="unknownClinicFlag || currentMode === viewMode"
            rows="1"
            auto-grow
          ></v-textarea
        ></v-col>
        <v-col cols="auto">
          <v-row>
            <v-col cols="auto" class="pr-0 py-0 d-flex align-center">不明</v-col
            ><v-col cols="auto" class="pl-0 py-0"
              ><v-checkbox-btn
                :disabled="currentMode === viewMode"
                v-model="unknownClinicFlag"
            /></v-col>
          </v-row>
        </v-col>
      </v-row>
    </v-container>
  </v-card>
</template>

<script setup lang="ts">
import { Ref, ref } from 'vue'
import { mdiMagnify } from '@mdi/js'
import SearchDCFCodeDialog from '@/components/view/SearchDCFCodeDialog.vue'
import messageList from '../../util/message.json'
import { registerMode, viewMode } from '@/util/constant'

import { PrescriptionInfo } from '@/types/getDcfSearch'

/** 処方元医療機関名検索ダイアログ開閉フラグ */
const tokuisakiSearchDialogFlag: Ref<boolean> = ref(false)

/** DCFコード */
const prescriptionCode = defineModel<string>('prescriptionCode')

/** 処方元医療機関名（正式） */
const prescriptionName = defineModel<string>('prescriptionName')

/** 処方元医療機関名（略式） */
const prescriptionRykName = defineModel<string>('prescriptionRykName')

/** 処方元医療機関不明フラグ */
const unknownPrescriptionFlag = defineModel<boolean>('unknownPrescriptionFlag')

/** 処方元医療機関不明理由 */
const unknownPrescriptionReason_Text = defineModel<string>(
  'unknownPrescriptionReason_Text'
)

/** 診療科 */
const clinic = defineModel<string>('clinic')

/** 診療科不明フラグ */
const unknownClinicFlag = defineModel<boolean>('unknownClinicFlag')

/**
 * props　表示項目
 */
interface Props {
  currentMode: number
}

/** 現在のモード（未入力・閲覧・修正） */
const { currentMode = registerMode } = defineProps<Props>()

/** 必須項目 */
const requireRule = (fieldName: string) => {
  return (value: string) => {
    return !!value || messageList.E000001.replace('{0}', fieldName)
  }
}

/** 処方元医療機関不明チェックボックスを選択・選択解除したときの連動処理 */
const onChangeUnknownPrescription = () => {
  // 不明にした場合
  if (unknownPrescriptionFlag.value) {
    prescriptionCode.value = ''
    prescriptionName.value = ''

    unknownClinicFlag.value = true
    clinic.value = ''
  }
  // 不明を解除した場合
  else {
    unknownClinicFlag.value = false
    unknownPrescriptionReason_Text.value = ''
  }
}

/** 処方元医療機関検索ダイアログで選択された情報を格納 */
const setSearchResult: (searchResult: PrescriptionInfo) => void = (
  searchResult: PrescriptionInfo
) => {
  prescriptionCode.value = searchResult.pre_dcf_cod
  prescriptionName.value = searchResult.pre_nm
  prescriptionRykName.value = searchResult.pre_ryk_nm
}
</script>
