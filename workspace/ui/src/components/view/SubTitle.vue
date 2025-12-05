<template>
  <c-sheet :class="classSheet">
    <template v-slot:default>
      <span class="content_ttl" :class="props.class" v-text="title" />
    </template>
  </c-sheet>
</template>

<script setup lang="ts">
import CSheet from '../control/CSheet.vue'

/**
 * props　表示
 */
interface Props {
  title: string
  class?: string
  classSheet?: string
}
const props = defineProps<Props>()
</script>
<style>
@import '../../styles/style_SubTitle.css';
</style>
