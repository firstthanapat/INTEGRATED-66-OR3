<script setup>
defineProps({
  error: String,
  centered: { type: Boolean, default: true }
});
</script>

<template>
  <div v-if="error" :class="['itbms-message font-semibold', centered ? 'text-center py-8 text-red-500' : 'py-4 text-red-500']">
    {{ error }}
  </div>
</template> 