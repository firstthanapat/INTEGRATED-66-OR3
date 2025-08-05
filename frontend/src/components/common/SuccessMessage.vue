<script setup>
import { ref, onMounted } from 'vue';

const props = defineProps({
  message: String,
  duration: { type: Number, default: 3000 }
});

const emit = defineEmits(['close']);

const visible = ref(true);

onMounted(() => {
  if (props.duration > 0) {
    setTimeout(() => {
      visible.value = false;
      emit('close');
    }, props.duration);
  }
});

const handleClose = () => {
  visible.value = false;
  emit('close');
};
</script>

<template>
  <Transition name="fade-in-down">
    <div v-if="visible && message" class="fixed top-4 right-4 z-50">
      <div class="bg-white rounded-lg shadow-lg border-l-4 border-blue-500 p-4 flex items-center">
        <div class="flex-shrink-0">
          <svg class="h-6 w-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
          </svg>
        </div>
        <div class="ml-3">
          <p class="text-sm font-medium text-gray-900 itbms-message">{{ message }}</p>
        </div>
        <div class="ml-auto pl-3">
          <div class="-mx-1.5 -my-1.5">
            <button @click="handleClose" class="inline-flex rounded-md p-1.5 text-gray-400 hover:text-gray-500 focus:outline-none">
              <span class="sr-only">ปิด</span>
              <svg class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
@keyframes fade-in-down {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.fade-in-down-enter-active {
  animation: fade-in-down 0.2s ease-out;
}
</style> 