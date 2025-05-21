<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const route = useRoute();

const items = ref([]);
const error = ref(null);
const successMessage = ref('');

const sortField = ref('createdOn');
const sortDirection = ref('none');
const pageSize = ref(5);
const page = ref(0);
const allBrands = ref([]);
const selectedBrands = ref([]);
const brandInput = ref('');
const showBrandDropdown = ref(false);

const addBrandFilter = () => {
  const val = brandInput.value.trim();
  if (val && !selectedBrands.value.includes(val) && allBrands.value.includes(val)) {
    selectedBrands.value.push(val);
  }
  brandInput.value = '';
};

const fetchItems = async () => {
  try {
    error.value = null;
    const res = await fetcher.saleitems.getSaleItems({
      page: page.value,
      size: pageSize.value,
      sortField: sortField.value,
      sortDirection: sortDirection.value,
      filterBrands: selectedBrands.value
    });
    items.value = res;
    allBrands.value = [...new Set(res.map(i => i.brandName))];

    if (sortField.value === 'brandName') {
      items.value.sort((a, b) => {
        if (!a.brandName) return 1;
        if (!b.brandName) return -1;
        if (sortDirection.value === 'asc') {
          return a.brandName.localeCompare(b.brandName);
        } else {
          return b.brandName.localeCompare(a.brandName);
        }
      });
    } else if (sortField.value === 'createdOn') {
      items.value.sort((a, b) => {
        if (!a.createdOn) return 1;
        if (!b.createdOn) return -1;
        if (sortDirection.value === 'asc') {
          return new Date(a.createdOn) - new Date(b.createdOn);
        } else {
          return new Date(b.createdOn) - new Date(a.createdOn);
        }
      });
    }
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
  router.push('/sale-items/add');
};

const handleSaleItemAdded = () => {
  if (route.query.message) {
    successMessage.value = route.query.message;
    console.log("success message:", route.query.message);
    setTimeout(() => {
      successMessage.value = '';
      router.replace({ query: {} });
    }, 3000);
  }
};

watch(
  () => route.query,
  (newQuery) => {
    if (newQuery.message) {
      handleSaleItemAdded();
      fetchItems();
    }
  },
  { immediate: true }
);

watch(
  () => route.path,
  () => {
    fetchItems();
  }
);

watch([sortField, sortDirection, pageSize, selectedBrands], () => {
  fetchItems();
});

onMounted(() => {
  fetchItems();
});

const selectBrand = (brand) => {
  selectedBrands.value = [brand];
  showBrandDropdown.value = false;
};

const clearBrandFilter = () => {
  selectedBrands.value = [];
  showBrandDropdown.value = false;
};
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

    <!-- Toolbar Filter/Show size/Sort -->
    <div class="flex items-center w-full bg-white rounded-lg shadow px-4 py-2 mb-6 gap-2">
      <!-- Filter by brand (button + dropdown) -->
      <div class="relative flex items-center">
        <button
          class="itbms-brand-filter-button flex items-center px-3 py-1 rounded border border-gray-300 bg-white hover:bg-blue-100"
          @click="showBrandDropdown = !showBrandDropdown"
          :aria-expanded="showBrandDropdown"
          type="button"
        >
          <svg class="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 4a1 1 0 011-1h16a1 1 0 011 1v2a1 1 0 01-1 1H4a1 1 0 01-1-1V4zm0 6h18M4 10v10a1 1 0 001 1h14a1 1 0 001-1V10"></path>
          </svg>
          <span>Filter</span>
        </button>
        <!-- Dropdown -->
        <div
          v-if="showBrandDropdown"
          class="absolute left-0 mt-2 w-48 bg-white border border-gray-200 rounded shadow-lg z-50"
        >
          <div
            v-for="brand in allBrands"
            :key="brand"
            @click="selectBrand(brand)"
            class="px-4 py-2 cursor-pointer hover:bg-blue-100"
          >
            {{ brand }}
          </div>
          <div class="border-t my-1"></div>
          <div
            @click="clearBrandFilter"
            class="px-4 py-2 text-red-500 cursor-pointer hover:bg-red-100"
          >
            Clear
          </div>
        </div>
      </div>

      <!-- Filtered items chips -->
      <div v-if="selectedBrands.length" class="flex items-center ml-2">
        <span
          v-for="brand in selectedBrands"
          :key="brand"
          class="itbms-filter-item bg-blue-100 text-blue-700 px-2 py-1 rounded flex items-center mr-1"
        >
          {{ brand }}
          <button
            class="itbms-filter-item-clear ml-1 text-blue-500 hover:text-red-500"
            @click="clearBrandFilter"
            title="Remove"
          >
            <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
              <path fill-rule="evenodd" d="M6.293 6.293a1 1 0 011.414 0L10 8.586l2.293-2.293a1 1 0 111.414 1.414L11.414 10l2.293 2.293a1 1 0 01-1.414 1.414L10 11.414l-2.293 2.293a1 1 0 01-1.414-1.414L8.586 10 6.293 7.707a1 1 0 010-1.414z" clip-rule="evenodd"/>
            </svg>
          </button>
        </span>
      </div>

      <!-- Page size -->
      <div class="flex items-center ml-4">
        <span class="text-gray-500 mr-1">Show</span>
        <select
          v-model="pageSize"
          class="itbms-page-size border rounded px-2 py-1 font-semibold"
        >
          <option :value="5">5</option>
          <option :value="10">10</option>
          <option :value="20">20</option>
        </select>
      </div>

      <!-- Sort buttons -->
      <div class="flex items-center ml-4">
        <button
          class="itbms-brand-asc px-3 py-1 rounded-l border border-gray-300"
          :class="sortField==='brandName' && sortDirection==='asc' ? 'bg-gray-400 text-white font-bold' : 'bg-white hover:bg-gray-100'"
          @click="sortField='brandName'; sortDirection='asc'"
          type="button"
        >
          A-Z
        </button>
        <button
          class="itbms-brand-desc px-3 py-1 border-t border-b border-gray-300"
          :class="sortField==='brandName' && sortDirection==='desc' ? 'bg-gray-400 text-white font-bold' : 'bg-white hover:bg-gray-100'"
          @click="sortField='brandName'; sortDirection='desc'"
          type="button"
        >
          Z-A
        </button>
        <button
          class="itbms-brand-none px-3 py-1 rounded-r border border-gray-300"
          :class="sortField==='createdOn' ? 'bg-gray-400 text-white font-bold' : 'bg-white hover:bg-gray-100'"
          @click="sortField='createdOn'; sortDirection='none'"
          type="button"
        >
          No sort
        </button>
      </div>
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
