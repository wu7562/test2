<template>
  <v-card>
    <v-container style="font-size: large">
      <v-row class="d-flex align-center">
        <v-col class="pl-0"
          ><c-text-field
            :model-value="medicalName"
            density="compact"
            label="医療機関名"
            hide-details="auto"
            maxlength="20"
            :append-inner-icon="mdiMagnify"
            :disabled="currentMode === viewMode"
            @click="medicalDcfSearchDialogFlag = true"
          />
        </v-col>
      </v-row>

      <SearchMedicalDCFDialog
        v-model:dialogShowProp="medicalDcfSearchDialogFlag"
        @selectResult="setSearchResult"
      ></SearchMedicalDCFDialog>
    </v-container>
  </v-card>
</template>

<script setup lang="ts">
import { Ref, ref } from 'vue'
import { mdiMagnify } from '@mdi/js'
import SearchMedicalDCFDialog from '@/components/view/SearchMedicalDCFDialog.vue'
import messageList from '../../util/message.json'
import { registerMode, viewMode } from '@/util/constant'
import CTextField from '@/components/control/CTextField.vue'

import { MedicalInfo } from '@/types/getMedicalDcfSearch'

/** 処方元医療機関検索ダイアログ開閉フラグ */
const medicalDcfSearchDialogFlag: Ref<boolean> = ref(false)

/** 医療機関DCF */
const medicalDcf = defineModel<string>('knj_medical_dcf')

/** 医療機関名 */
const medicalName = defineModel<string>('knj_medical_name')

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

/** 医療機関検索ダイアログで選択された情報を格納 */
const setSearchResult: (searchResult: MedicalInfo) => void = (
  searchResult: MedicalInfo
) => {
  medicalDcf.value = searchResult.pre_dcf_cod
  medicalName.value = searchResult.pre_ful_nm
}
</script>
