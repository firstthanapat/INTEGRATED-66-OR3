<script setup>
const props = defineProps({
  visible: Boolean,
  title: { type: String, default: 'Confirm Delete' },
  message: { type: String, default: 'Do you want to delete this sale item?' },
  itemName: String
});

const emit = defineEmits(['confirm', 'cancel']);
</script>

<template>
  <div v-if="visible" class="fixed inset-0 flex items-center justify-center z-[9999]">
    <!-- Overlay -->
    <div class="absolute inset-0 bg-black/50"></div>
    <!-- Modal -->
    <div class="bg-white rounded-lg shadow-lg w-[400px] p-6 relative z-10">
      <h3 class="text-lg font-medium text-center mb-4">{{ title }}</h3>
      <p class="text-gray-600 text-center mb-3 itbms-message">{{ message }}</p>
      <div v-if="itemName" class="bg-blue-50 p-3 rounded-md mb-6">
        <p class="text-blue-800 font-medium text-center">{{ itemName }}</p>
      </div>
      <div class="flex justify-center gap-4">
        <button @click="$emit('confirm')" class="px-6 py-2 bg-red-500 text-white rounded-md hover:bg-red-600 transition-colors itbms-confirm-button">
          Delete
        </button>
        <button @click="$emit('cancel')" class="px-6 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition-colors itbms-cancel-button">
          Cancel
        </button>
      </div>
    </div>
  </div>
</template> 