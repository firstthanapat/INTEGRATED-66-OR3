<script setup>
const props = defineProps({
  visible: Boolean,
  title: { type: String, default: 'Not Allowed' },
  message: String,
  icon: { type: String, default: 'warning' }
});

const emit = defineEmits(['close']);

const handleClose = () => {
  emit('close');
};
</script>

<template>
  <div v-if="visible" class="fixed inset-0 z-50 flex items-center justify-center">
    <div class="absolute inset-0 bg-black/20 backdrop-blur-sm z-0"></div>
    <div class="relative z-10 bg-white p-6 rounded-lg shadow-lg w-[400px] text-center">
      <div class="flex flex-col items-center mb-4">
        <div class="bg-red-100 rounded-full p-3 mb-2">
          <svg class="h-8 w-8 text-red-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01M21 12c0 4.97-4.03 9-9 9s-9-4.03-9-9 4.03-9 9-9 9 4.03 9 9z" />
          </svg>
        </div>
        <h3 class="text-xl font-bold text-gray-800 mb-2">{{ title }}</h3>
        <p class="itbms-message text-gray-600 mb-4">{{ message }}</p>
      </div>
      <button @click="handleClose" class="itbms-cancel-button bg-gray-300 hover:bg-gray-400 text-gray-800 font-medium py-2 px-4 rounded">
        Cancel
      </button>
    </div>
  </div>
</template> 