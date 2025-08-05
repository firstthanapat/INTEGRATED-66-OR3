<script setup>
import SaleItemCard from './SaleItemCard.vue';

defineProps({
  items: {
    type: Array,
    default: () => []
  }
});
</script>

<template>
  <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-8">
    <SaleItemCard 
      v-for="item in items" 
      :key="item.id" 
      :item="item" 
    />
  </div>
</template> 