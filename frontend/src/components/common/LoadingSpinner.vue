<script setup>
defineProps({
  message: { type: String, default: 'Loading...' }
});
</script>

<template>
  <div class="itbms-loading text-center py-8 text-blue-600 font-semibold">
    {{ message }}
  </div>
</template> 