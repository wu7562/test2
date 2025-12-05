<template>
  <v-textarea
    ref="textareaRef"
    hide-details="auto"
    variant="outlined"
    density="compact"
    v-model="input"
    :label="title"
    :placeholder="placeholder"
    :maxlength="maxlength"
    :disabled="disabled"
    :prepend-inner-icon="prependInnerIcon"
    @focus="emit('focus')"
    @change="emit('change')"
    @blur="emit('blur')"
    @update:model-value="emit('updateModel')"
    @input="deleteLineBreak"
    rows="1"
    auto-grow
  >
  </v-textarea>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const textareaRef = ref<any>(null)
// リアクティブなdataの初期化方法
/**
 * props　項目
 */
interface Props {
  title?: string
  placeholder?: string
  maxlength?: string
  disabled?: boolean
  prependInnerIcon?: string
  deleteLineBreakFlag?: boolean 
}

/**
 * props　デフォルト値
 */
const props = withDefaults(defineProps<Props>(), {
  title: '',
  placeholder: '',
  maxlength: '',
  disabled: false,
  prependInnerIcon: '',
  deleteLineBreakFlag: true,
})

/**
 * 親コンポーネントのイベント処理を行う
 */
const emit = defineEmits<{
  (e: 'focus'): void
  (e: 'change'): void
  (e: 'blur'): void
  (e: 'updateModel'): void
}>()

/** 入力値 */
const input = defineModel<string>()

defineExpose({
  input,
  validate:() => textareaRef.value?.validate?.()
})

/** 改行を削除 */
const deleteLineBreak = () => {
  if (props.deleteLineBreakFlag) {
    input.value = input.value?.replace(/\r?\n/g, '')
  }
}
</script>

<style lang="css" scoped>
.v-textarea,
.v-textarea * {
  /* テキストボックスの高さ */
  /* --v-input-control-height: 36px !important; */
  /* テキストボックスの入力部分の上下のパディングの値 */
  --v-input-padding-top: 6px !important;
  --v-field-padding-bottom: 6px !important;
}



</style>

