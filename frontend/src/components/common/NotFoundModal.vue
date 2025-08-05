<script setup>
const props = defineProps({
  visible: Boolean,
  message: { type: String, default: 'The requested item does not exist.' }
});

const emit = defineEmits(['close']);
</script>

<template>
  <div v-if="visible" class="fixed inset-0 flex items-center justify-center bg-white bg-opacity-70 backdrop-blur-sm z-50">
    <div class="bg-[#e9d6ce] border border-black p-8 rounded shadow-lg flex flex-col items-center">
      <div class="text-2xl text-blue-700 mb-4 text-center itbms-message">
        {{ message }}
      </div>
      <button
        class="text-blue-700 bg-[#bfc2c7] px-8 py-2 rounded text-xl border border-blue-700 hover:bg-blue-200"
        @click="$emit('close')"
      >
        OK
      </button>
    </div>
  </div>
</template> 