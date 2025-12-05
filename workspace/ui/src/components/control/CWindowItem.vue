<template>
  <v-window-item :value="value" eager>
    <slot name="default">{{ 'スロットが空' }}</slot>
  </v-window-item>
</template>

<script setup lang="ts">
/**
 * props　表示項目
 */
interface Props {
  value: string
}
defineProps<Props>()
</script>
