<script setup>
defineOptions({ inheritAttrs: false })

const props = defineProps({
  placeholder: { type: String, default: "请选择日期" }
})

const model = defineModel({ type: String, default: "" })
</script>

<template>
  <div class="dp">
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
      <input v-bind="$attrs" v-model="model" type="date">
      <i v-if="model">{{ model }}</i>
      <i v-else class="dp-ph">{{ props.placeholder }}</i>
    </span>
    <button
      v-if="model"
      class="dp-clear"
      type="button"
      aria-label="清空日期"
      @click="model = ''"
    >✕</button>
  </div>
</template>
