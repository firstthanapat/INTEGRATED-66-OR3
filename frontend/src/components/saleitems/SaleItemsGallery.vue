<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const route = useRoute();

const items = ref([]);
const error = ref(null);
const successMessage = ref('');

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

const handleSaleItemAdded = () => {
  if (route.query.message) {
    successMessage.value = route.query.message;
    console.log("success message:", route.query.message);
    // Clear message after 3 seconds
    setTimeout(() => {
      successMessage.value = '';
      // Remove query parameter after message is cleared
      router.replace({ query: {} });
    }, 3000);
  }
};

// Watch for route query changes
watch(
  () => route.query,
  (newQuery) => {
    if (newQuery.message) {
      handleSaleItemAdded();
      // Refresh the items list when we get a message
      fetchItems();
    }
  },
  { immediate: true }
);

// Also watch for route path changes
watch(
  () => route.path,
  () => {
    // Refresh items when navigating back to this page
    fetchItems();
  }
);

onMounted(() => {
  fetchItems();
});
</script>

<template>
  <div class="p-6 max-w-6xl mx-auto">
    <!-- Header + Add Button -->
    <div class="flex flex-col items-start mb-8">
      <!-- <h1 class="text-3xl font-bold mb-4">ITB MShop</h1> -->

       <!-- Success Message -->
      <div v-if="successMessage" class="fixed top-4 right-4 z-50 animate-fade-in-down">
        <div class="bg-white rounded-lg shadow-lg border-l-4 border-blue-500 p-4 flex items-center">
          <div class="flex-shrink-0">
            <svg class="h-6 w-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
            </svg>
          </div>
          <div class="ml-3">
            <p class="text-sm font-medium text-gray-900">{{ successMessage }}</p>
          </div>
          <div class="ml-auto pl-3">
            <div class="-mx-1.5 -my-1.5">
              <button @click="successMessage = ''" class="inline-flex rounded-md p-1.5 text-gray-400 hover:text-gray-500 focus:outline-none">
                <span class="sr-only">ปิด</span>
                <svg class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>

      <button 
        @click="handleAddSaleItem"
        class="itbms-sale-item-add flex items-center bg-blue-500 hover:bg-blue-600 text-white font-semibold py-2 px-4 rounded-lg shadow"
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

    <!-- Add Sale Item Component -->
 
  </div>
</template>
