<template>
  <div class="custom_vue_datetimepicker datepicker-wrapper">
    <label 
      v-if = "!(input === null || input ==='')"
      class="datepicker-label"
    >{{ props.placeholder }}
    </label>
    <VueDatePicker
      class=""
      :class="error_message !== '' ? 'datepicker_error' : ''"
      style=""
      input-class-name=""
      show-now-button
      now-button-label="今日"
      :enable-time-picker="false"
      :placeholder="props.placeholder"
      position="left"
      auto-apply
      locale="ja"
      format="yyyy/MM/dd"
      v-model="input"
      model-type="yyyyMMdd"
      @update:model-value="emit('update:model-value')"
      :day-class="getDayClass"
      :disabled="disabled"
      :teleport="true"
    />
    <p v-if="error_message !== ''" class="error_message">{{ error_message }}</p>
  </div>
</template>

<script setup lang="ts">
import VueDatePicker from '@vuepic/vue-datepicker'
import '@vuepic/vue-datepicker/dist/main.css'
import { ref } from 'vue'
import { getDayClass } from '@/util/setColor'

/**
 * Propsの型
 */
interface Props {
  placeholder: string
  disabled?: boolean
}

/**
 * Propsのデフォルト値
 */
const props = withDefaults(defineProps<Props>(), {
  placeholder: '',
  disabled: false,
})

/**
 * イベント一覧
 */
const emit = defineEmits<{
  (e: 'update:model-value' ): void
}>()

/** 入力値 */
const input = defineModel<string>('date')

/** エラーメッセージ */
const error_message = ref<string>('')
</script>
<style lang="css" scoped>
.dp__theme_light {
  --dp-border-color: #aaaeb7;
  --dp-menu-border-color: #aaaeb7;
  --dp-border-color-hover: #000;
  --dp-border-color-focus: #000;
}

.datepicker-wrapper {
  position: relative;
  display: inline-block;
  width: 100%;
}

.datepicker-label {
  position: absolute;
  top: -8px; /* 上に配置 */
  left: 14px;
  background: white !important; /* 背景を白にして枠線と重ならないように */
  padding: 0 4px;
  font-size: 12px;
  color: #666;
  z-index: 1;
  pointer-events: none; /* クリックを透過させる */
}

.datepicker_error :deep(.dp__input) {
  border: none !important;
  outline: none !important;
  border-radius: 4px !important;
  color: #b00020 !important; 
  -webkit-text-fill-color: #b00020 !important;
  opacity: 1 !important;
  filter: none !important;
}

.datepicker_error :deep(.dp__input::placeholder) {
  opacity: 1 !important; 
  color: transparent !important;
}

.datepicker_error :deep(.dp__input_icon) {
  color: #b00020 !important;
}

</style>
