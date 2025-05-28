<script setup>
import { ref, onMounted, watch, computed, nextTick, onUnmounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const route = useRoute();

const items = ref([]); // รายการสินค้าหน้านี้
const error = ref(null);
const successMessage = ref('');

const sortField = ref('createdOn');
const sortDirection = ref('asc');
const pageSize = ref(10);
const page = ref(0);
const totalPages = ref(1);
const totalElements = ref(0);
const allBrands = ref([]);
const selectedBrands = ref([]);
const brandInput = ref('');
const showBrandDropdown = ref(false);
const brandInputRef = ref(null);
const isShowAll = ref(false);

const PAGE_SIZE_OPTIONS = [5, 10, 20];

const STORAGE_KEY = 'saleitems_gallery_settings';
let isFetching = false;

const dropdownRef = ref(null);
let isRestoringSettings = false;

function saveSettings() {
  try {
    const settings = {
      sortField: sortField.value,
      sortDirection: sortDirection.value,
      selectedBrands: selectedBrands.value,
      page: page.value,
      pageSize: pageSize.value
    };
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(settings));
  } catch (e) {
    console.error('Failed to save settings:', e);
  }
}

function loadSettings() {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    if (raw) {
      const s = JSON.parse(raw);
      if (s.sortField !== undefined) sortField.value = s.sortField;
      if (s.sortDirection !== undefined) sortDirection.value = s.sortDirection;
      if (Array.isArray(s.selectedBrands)) selectedBrands.value = s.selectedBrands;
      if (typeof s.page === 'number') page.value = s.page;
      if (typeof s.pageSize === 'number') pageSize.value = s.pageSize;
    }
  } catch (e) {
    console.error('Failed to load settings:', e);
  }
}

const addBrandFilter = (brand) => {
  if (brand && !selectedBrands.value.includes(brand) && allBrands.value.includes(brand)) {
    selectedBrands.value.push(brand);
    page.value = 0;
    fetchItems();
  }
  isShowAll.value = false;
  brandInput.value = '';
  showBrandDropdown.value = true;
  nextTick(() => {
    brandInputRef.value && brandInputRef.value.focus();
  });
};

const removeBrand = (brand) => {
  selectedBrands.value = selectedBrands.value.filter(b => b !== brand);
  page.value = 0;
  fetchItems();
};

const clearBrandFilter = () => {
  selectedBrands.value = [];
  isShowAll.value = true;
  brandInput.value = '';
  showBrandDropdown.value = false;
  page.value = 0;
  fetchItems();
};

const filteredBrands = computed(() => {
  if (!brandInput.value) return allBrands.value.filter(b => !selectedBrands.value.includes(b));
  return allBrands.value.filter(b => b.toLowerCase().includes(brandInput.value.toLowerCase()) && !selectedBrands.value.includes(b));
});

const handleBrandInputEnter = () => {
  if (filteredBrands.value.length) addBrandFilter(filteredBrands.value[0]);
};

const focusInput = () => {
  nextTick(() => {
    brandInputRef.value && brandInputRef.value.focus();
  });
};

const fetchAllBrands = async () => {
  try {
    const brands = await fetcher.brands.getBrands();
    allBrands.value = brands.map(brand => brand.name).sort((a, b) => a.localeCompare(b));
  } catch (e) {
    console.error('Error fetching brands:', e);
    allBrands.value = [];
  }
};

const fetchItems = async () => {
  if (isFetching) return;
  try {
    isFetching = true;
    error.value = null;
    const res = await fetcher.saleitems.getSaleItemsPaginated({
      page: page.value,
      size: pageSize.value,
      filterBrands: selectedBrands.value,
      sortField: sortField.value,
      sortDirection: sortDirection.value
    });
    items.value = res.content;
    totalPages.value = res.totalPages;
    totalElements.value = res.totalElements;
    pageSize.value = res.size;
    page.value = res.page;
  } catch (err) {
    error.value = 'Cannot call API from backend';
  } finally {
    isFetching = false;
  }
};

const checkForUpdates = async () => {
  try {
    const res = await fetcher.saleitems.getSaleItemsPaginated({
      page: 0,
      size: 1,
      filterBrands: selectedBrands.value,
      sortField: sortField.value,
      sortDirection: sortDirection.value
    });
    
    if (res.totalElements !== totalElements.value) {
      fetchItems();
    }
  } catch (err) {
    console.error('Error checking for updates:', err);
  }
};

let updateInterval;

onMounted(async () => {
  isRestoringSettings = true;
  loadSettings();
  await fetchAllBrands();
  await fetchItems();
  isRestoringSettings = false;
  document.addEventListener('click', handleClickOutside);
  
  updateInterval = setInterval(checkForUpdates, 5000);
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
  if (updateInterval) {
    clearInterval(updateInterval);
  }
});

const formatPrice = (price) => {
  if (!price) return '-';
  return price.toLocaleString();
};

const handleAddSaleItem = () => {
  router.push('/sale-items/add');
};

const handleSaleItemAdded = () => {
  if (route.query.message) {
    successMessage.value = route.query.message;
    setTimeout(() => {
      successMessage.value = '';
      router.replace({ query: {} });
    }, 3000);
    page.value = 0;
    fetchItems();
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

watch([sortField, sortDirection], ([newSortField, newSortDirection], [oldSortField, oldSortDirection]) => {
  if (isRestoringSettings) return;
  if (newSortField !== oldSortField || newSortDirection !== oldSortDirection) {
    page.value = 0;
  }
  saveSettings();
  fetchItems();
});

watch(pageSize, (newSize, oldSize) => {
  if (isRestoringSettings) return;
  if (newSize !== oldSize) {
    page.value = 0;
  }
  saveSettings();
  fetchItems();
});

watch(selectedBrands, (newBrands, oldBrands) => {
  if (isRestoringSettings) return;
  if (JSON.stringify(newBrands) !== JSON.stringify(oldBrands)) {
    page.value = 0;
  }
  saveSettings();
  fetchItems();
}, { deep: true });

watch(page, () => {
  saveSettings();
  fetchItems();
});

function handleClickOutside(event) {
  if (
    showBrandDropdown.value &&
    !event.target.closest('.itbms-brand-filter') &&
    !event.target.closest('.itbms-brand-filter-button')
  ) {
    showBrandDropdown.value = false;
  }
}

const goToPage = (p) => {
  if (p >= 0 && p < totalPages.value) {
    page.value = p;
    fetchItems();
  } else if (p === totalPages.value) {
    page.value = totalPages.value - 1;
    fetchItems();
  }
};

const handleSizeChange = (e) => {
  const newSize = Number(e.target.value);
  if (newSize !== pageSize.value) {
    pageSize.value = newSize;
  }
};

const openBrandDropdown = () => {
  showBrandDropdown.value = true;
  nextTick(() => {
    brandInputRef.value && brandInputRef.value.focus();
  });
};

function getPageNumbers(page, totalPages) {
  if (totalPages <= 10) return Array.from({ length: totalPages }, (_, i) => i);
  if (page < 5) return Array.from({ length: 10 }, (_, i) => i);
  if (page > totalPages - 6) return Array.from({ length: 10 }, (_, i) => totalPages - 10 + i);
  return Array.from({ length: 10 }, (_, i) => page - 4 + i);
}

</script>

<template>
  <div class="p-6 max-w-6xl mx-auto">
    <!-- Header + Add Button -->
    <div class="flex flex-col items-start mb-8">
      <!-- <h1 class="text-3xl font-bold mb-4">ITB MShop</h1> -->

       <!-- Success Message -->
      <div v-if="successMessage" class=" fixed top-4 right-4 z-50 animate-fade-in-down">
        <div class="bg-white rounded-lg shadow-lg border-l-4 border-blue-500 p-4 flex items-center">
          <div class="flex-shrink-0">
            <svg class="h-6 w-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
            </svg>
          </div>
          <div class="ml-3">
            <p class="text-sm font-medium text-gray-900 itbms-message ">{{ successMessage }}</p>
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
      <!-- Filter by brand(s) -->
      <div class="relative flex items-center w-full max-w-lg">
        <div class="flex flex-wrap items-center gap-1 px-2 py-1 border rounded w-full bg-white min-h-[42px] itbms-brand-filter">
          <span v-for="brand in selectedBrands" :key="brand" class="itbms-filter-item bg-blue-100 text-blue-700 px-2 py-1 rounded flex items-center">
            {{ brand }}
            <button class="itbms-filter-item-clear ml-1 text-blue-500 hover:text-red-500" @click.stop="removeBrand(brand)" title="Remove">
              <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M6.293 6.293a1 1 0 011.414 0L10 8.586l2.293-2.293a1 1 0 111.414 1.414L11.414 10l2.293 2.293a1 1 0 01-1.414 1.414L10 11.414l-2.293 4.293a1 1 0 01-1.414-1.414L8.586 10 6.293 7.707a1 1 0 010-1.414z" clip-rule="evenodd"/>
              </svg>
            </button>
          </span>
          <input
            type="text"
            placeholder="Filter by brand(s)"
            class="flex-1 border-0 outline-none min-w-[120px] bg-transparent cursor-pointer"
            v-model="brandInput"
            @click="openBrandDropdown"
            @keyup.enter="handleBrandInputEnter"
            ref="brandInputRef"
            autocomplete="off"
            readonly
            style="background: transparent;"
          />
        </div>
        <button
          class="itbms-brand-filter-button flex items-center px-3 py-2 ml-2 rounded border border-gray-300 bg-white hover:bg-blue-100 relative"
          @click.stop="showBrandDropdown = !showBrandDropdown"
          :aria-expanded="showBrandDropdown"
          type="button"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 4a1 1 0 011-1h16a1 1 0 011 1v2a1 1 0 01-1 1H4a1 1 0 01-1-1V4zm0 6h18M4 10v10a1 1 0 001 1h14a1 1 0 001-1V10"></path>
          </svg>
          <div 
            v-if="showBrandDropdown" 
            ref="dropdownRef"
            class="absolute left-0 top-full mt-1 w-48 bg-white border border-gray-200 rounded shadow-lg z-50 max-h-60 overflow-auto"
            @click.stop
          >
            <div v-if="filteredBrands.length" class="py-1">
              <div v-for="brand in filteredBrands" 
                :key="brand" 
                @click.stop="addBrandFilter(brand)" 
                class="itbms-filter-item px-3 py-1.5 cursor-pointer hover:bg-blue-50 text-gray-700 hover:text-blue-700 text-sm"
              >
                {{ brand }}
              </div>
            </div>
            <div v-else class="px-3 py-1.5 text-gray-400 text-sm">No brands found</div>
          </div>
        </button>
        <button @click="clearBrandFilter" class="itbms-brand-filter-clear ml-2 px-3 py-2 border rounded bg-gray-100 hover:bg-red-100">Clear</button>
      </div>

      <!-- Page size -->
      <div class="flex items-center ml-4">
        <span class="text-gray-500 mr-1">Show</span>
        <select
          v-model="pageSize"
          @change="handleSizeChange"
          class="itbms-page-size border rounded px-2 py-1 font-semibold"
        >
          <option v-for="opt in PAGE_SIZE_OPTIONS" :key="opt" :value="opt">{{ opt }}</option>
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
          @click="sortField='createdOn'; sortDirection='asc'"
          type="button"
        >
          No sort
        </button>
      </div>
    </div>

    <!-- Error -->
    <div v-if="error" class="text-center text-red-500 text-xl py-20 itbms-message">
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

    <!-- Pagination -->
    <div class=" flex justify-center items-center gap-1 mt-8" v-show="totalPages > 1">
      <button @click="goToPage(0)" :disabled="page === 0" class="itbms-page-first px-2 py-1 border rounded disabled:opacity-50">First</button>
      <button @click="goToPage(page-1)" :disabled="page === 0" class="itbms-page-prev px-2 py-1 border rounded disabled:opacity-50">Prev</button>
      <button
        v-for="p in getPageNumbers(page, totalPages)"
        :key="p"
        @click="goToPage(p)"
        :disabled="page === p"
        :class="['itbms-page-' + p, 'px-2 py-1 border rounded', page === p ? 'bg-blue-500 text-white font-bold' : 'bg-white hover:bg-blue-100']"
      >
        {{ p + 1 }}
      </button>
      <button @click="goToPage(page+1)" :disabled="page === totalPages-1" class="itbms-page-next px-2 py-1 border rounded disabled:opacity-50">Next</button>
      <button @click="goToPage(totalPages-1)" :disabled="page === totalPages-1" class="itbms-page-last px-2 py-1 border rounded disabled:opacity-50">Last</button>
    </div>
  </div>
</template>
