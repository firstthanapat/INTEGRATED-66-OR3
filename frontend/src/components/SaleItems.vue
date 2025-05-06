<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();

const items = ref([]);
const error = ref(null);

const fetchItems = async () => {
  try {
    error.value = null;
    items.value = await fetcher.saleitems.getSaleItems();
    console.log(items)
  } catch (error) {
    console.error('Error loading sale items:', error);
    error.value = 'Cannot call API from backend';
  }
};

const formatPrice = (price) => {
  if (!price) return '-'
  return price.toLocaleString()
};

const handleAddSaleItem = () => {
  router.push('/sale-items/add'); // to add page
};

onMounted(() => {
  fetchItems();
});
</script>

<template>
  <div class="p-6 max-w-6xl mx-auto">
    <!-- Header + Add Button -->
    <div class="flex justify-between items-center mb-8">
      <h1 class="text-3xl font-bold">ITB MShop</h1>
      <button 
        @click="handleAddSaleItem"
        class="flex items-center bg-blue-500 hover:bg-blue-600 text-white font-semibold py-2 px-4 rounded-lg shadow"
      >
        <svg class="w-4 h-4 mr-2" fill="currentColor" viewBox="0 0 20 20">
          <path d="M10 5a1 1 0 011 1v3h3a1 1 0 110 2h-3v3a1 1 0 11-2 0v-3H6a1 1 0 110-2h3V6a1 1 0 011-1z" />
        </svg>
        Add Sale Item
      </button>
    </div>

    <!-- Error -->
    <div v-if="error" class="text-center text-red-500 text-xl py-20">
      {{ error }}
    </div>

    <!-- No items -->
    <div v-else-if="items.length === 0" class="text-center text-gray-400 text-xl py-20">
      No sale item
    </div>

    <!-- Item list -->
    <div v-else class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-8">
      <router-link 
        v-for="item in items" 
        :key="item.id" 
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
    </div>
  </div>
</template>
