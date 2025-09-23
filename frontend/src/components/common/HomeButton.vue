<script setup>
import { useRouter } from 'vue-router';
import tokenManager from '@/libs/TokenManager';

const props = defineProps({
  text: {
    type: String,
    default: 'Home'
  },
  disabled: {
    type: Boolean,
    default: false
  }
});

const router = useRouter();

const goHome = () => {
  const userRole = tokenManager.getUserRole();
  
  if (userRole === 'SELLER') {
    router.push('/sale-items/list');
  } else {
    router.push('/sale-items');
  }
};
</script>

<template>
  <button 
    class="btn" 
    @click="goHome" 
    :disabled="disabled"
    :class="{ 'btn-disabled': disabled }"
  >
    {{ text }}
  </button>
</template>

<style scoped>
.btn {
  display: inline-block;
  padding: 6px 12px;
  border: 1px solid #ccc;
  border-radius: 4px;
  background-color: #fff;
  color: #333;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn:hover:not(.btn-disabled) {
  background-color: #f5f5f5;
  border-color: #999;
}

.btn:disabled,
.btn-disabled {
  opacity: 0.6;
  cursor: not-allowed;
  pointer-events: none;
}
</style>
