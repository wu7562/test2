<template>
  <v-radio-group v-model="input" :inline="inline" hide-details="auto" @change="onChange">
    <c-radio-btn
      v-for="(button, index) in props.buttons"
      :key="button.value"
      :label="button.label"
      :value="button.value"
      :disabled="button.disabled"
      :tabindex="props.tabindex "
    ></c-radio-btn>
  </v-radio-group>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { RadioButtonBase } from '../../types/radioButton'
import CRadioBtn from './CRadioBtn.vue'


/**
 * Props
 * buttons: ラジオボタンの設定
 */
interface Props {
  buttons: Array<RadioButtonBase>
  inline?:boolean
  tabindex?: number | string
}

const props = defineProps<Props>()

const emit = defineEmits<{
  (e: 'change', value:string):void
}>();

/** 入力値 */
const input = ref('')

/**changeイベント発火 */
function onChange(value: string){
  emit('change',value)
}
defineExpose({
  input,
})
</script>

