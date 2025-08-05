<script setup>
import { useRouter } from 'vue-router';
import { usePriceFormat } from '@/composables/usePriceFormat.js';

const router = useRouter();
const { formatPrice } = usePriceFormat();

const props = defineProps({
  item: {
    type: Object,
    required: true
  }
});
</script>

<template>
  <router-link 
    :to="{ name: 'sale-item-details', params: { id: item.id }}"
    class="itbms-row bg-white rounded-xl shadow-md hover:shadow-xl transition-shadow p-4 flex flex-col items-center border border-gray-100"
  >
    <img 
      src="/images/iphone15promax.png" 
      alt="product" 
      class="w-28 h-28 object-contain mb-4 rounded-lg bg-gray-50" 
    />
    <div class="itbms-brand font-semibold text-gray-700">
      {{ item.brandName || '-' }}
    </div>
    <div class="itbms-model text-gray-500 mb-1">
      {{ item.model || '-' }}
    </div>
    <div class="text-gray-600 mb-2">
      <span class="itbms-ramGb">{{ item.ramGb || '-' }}</span>
      /
      <span class="itbms-storageGb">{{ item.storageGb || '-' }}</span>
      <span class="itbms-storageGb-unit"> GB</span>
    </div>
    <div class="itbms-price text-xl font-bold text-blue-600 mb-1">
      {{ formatPrice(item.price) }}
      <span class="itbms-price-unit text-base font-normal text-gray-500">BAHT</span>
    </div>
  </router-link>
</template> 