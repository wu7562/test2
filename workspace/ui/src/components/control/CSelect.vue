<template>
  <v-select
    hide-details="auto"
    bg-color="white"
    variant="outlined"
    density="compact"
    v-model="selectedItem"
    :label="title"
    :placeholder="placeholder"
    :items="items"
    :disabled="disabled"
    @update:model-value="onUpdateModel"
    @change="onChange"
    no-data-text="データが見つかりません。"
  >
  </v-select>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { SelectsBase } from '../../types/selects'

/**
 * props　項目
 */
interface Props {
  title: string
  placeholder?: string
  items: Array<SelectsBase>
  disabled?: boolean
}

/**
 * props　デフォルト値
 */
withDefaults(defineProps<Props>(), {
  title: '',
  placeholder: '',
  disabled: false,
})

/**
 * 親コンポーネントのイベント処理を行う
 */
const emit = defineEmits<{
  (e: 'update:model-value',value:string): void
  (e: 'change', value: string): void
}>()

const onChange = (value: string) => {
  emit('change', value)      
}

const onUpdateModel =(value: string) =>{
  emit('update:model-value',value)
}

/**
 * 選択中の項目（valueが設定される）
 */
const selectedItem = ref<string>('')

defineExpose({
  selectedItem,
})
</script>

<style lang="css" scoped>
.v-select,
.v-select * {
  /* セレクトボックスの高さ */
  --v-input-control-height: 36px !important;
  /* セレクトボックスの文字表示部分の上下のパディングの値 */
  --v-input-padding-top: 6px !important;
  --v-field-padding-bottom: 6px !important;
}
</style>
