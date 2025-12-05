<template>
  <v-radio color="info" :label="props.label" :value="props.value" :disabled="props.disabled"></v-radio>
</template>

<script setup lang="ts">
/**
 * propsの型
 */
interface Props {
  label: string
  value: string
  disabled?:boolean
}

/**
 * 引数の設定
 */
const props = defineProps<Props>()
</script>
