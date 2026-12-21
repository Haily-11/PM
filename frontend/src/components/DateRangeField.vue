<script setup>
const props = defineProps({
  startLabel: { type: String, default: "开始日期" },
  endLabel: { type: String, default: "结束日期" }
})

const start = defineModel("start", { type: String, default: "" })
const end = defineModel("end", { type: String, default: "" })

const emit = defineEmits(["change"])

function clear() {
  start.value = ""
  end.value = ""
  emit("change")
}
</script>

<template>
  <div class="dp dp-range">
    <svg
      class="dp-ico"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      stroke-width="1.8"
      stroke-linecap="round"
      stroke-linejoin="round"
    >
      <rect x="3.5" y="5" width="17" height="15.5" rx="2.5" />
      <path d="M3.5 9.5h17M8 3.5v3M16 3.5v3" />
    </svg>
    <span class="dp-cell">
      <input v-model="start" type="date" :aria-label="props.startLabel" @change="emit('change')">
      <i v-if="start">{{ start }}</i>
      <i v-else class="dp-ph">{{ props.startLabel }}</i>
    </span>
    <span class="dp-sep">-</span>
    <span class="dp-cell">
      <input v-model="end" type="date" :aria-label="props.endLabel" @change="emit('change')">
      <i v-if="end">{{ end }}</i>
      <i v-else class="dp-ph">{{ props.endLabel }}</i>
    </span>
    <button
      v-if="start || end"
      class="dp-clear"
      type="button"
      aria-label="清除日期范围"
      @click="clear"
    >✕</button>
  </div>
</template>
