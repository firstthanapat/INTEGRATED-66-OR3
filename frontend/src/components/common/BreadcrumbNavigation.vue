<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();

const props = defineProps({
  items: {
    type: Array,
    default: () => []
  }
});

const navigateTo = (item) => {
  if (item.route) {
    router.push(item.route);
  }
};
</script>

<template>
  <nav class="text-sm py-4">
    <template v-for="(item, index) in items" :key="index">
      <template v-if="item.isButton && $slots['home-button']">
        <slot name="home-button" />
      </template>
      <button 
        v-else-if="item.route" 
        @click="navigateTo(item)"
        class="itbms-home-button text-blue-600 underline"
      >
        {{ item.text }}
      </button>
      <span v-else class="text-gray-700">{{ item.text }}</span>
      <span v-if="index < items.length - 1" class="mx-2">&gt;</span>
    </template>
  </nav>
</template> 