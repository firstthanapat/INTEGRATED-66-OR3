<script setup>
import { ref, onMounted, watch, computed, nextTick, onUnmounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import SuccessMessage from '@/components/common/SuccessMessage.vue';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import LoadingSpinner from '@/components/common/LoadingSpinner.vue';
import SaleItemsGrid from '@/components/saleitems/SaleItemsGrid.vue';
import FilterContainer from '@/components/filters/FilterContainer.vue';
import SortControls from '@/components/filters/SortControls.vue';
import Pagination from '@/components/filters/Pagination.vue';
import SearchBar from '@/components/common/SearchBar.vue';

const router = useRouter();
const route = useRoute();

// ย้าย logic ของ useMessage กลับมา
const successMessage = ref('');

const setMessage = (msg) => {
  successMessage.value = msg;
};

const clearMessage = () => {
  successMessage.value = '';
};

const setMessageFromQuery = () => {
  if (route.query.message) {
    successMessage.value = route.query.message;
    // ลบ message จาก query เพื่อไม่ให้แสดงซ้ำ
    router.replace({ query: { ...route.query, message: undefined } });
  }
};

const items = ref([]); // รายการสินค้าหน้านี้
const error = ref(null);
const loading = ref(false);

const sortField = ref('createdOn');
const sortDirection = ref('asc');
const pageSize = ref(10);
const page = ref(0);
const totalPages = ref(1);
const totalElements = ref(0);
const allBrands = ref([]);
const allStorageSizes = ref([]);
const selectedBrands = ref([]);
const selectedPriceRanges = ref([]);
const selectedStorageSizes = ref([]);
const searchKeyword = ref('');

const PAGE_SIZE_OPTIONS = [5, 10, 20];

const STORAGE_KEY = 'saleitems_gallery_settings';
let isFetching = false;
let isRestoringSettings = false;
let searchTimeout = null;

function saveSettings() {
  try {
    const settings = {
      sortField: sortField.value,
      sortDirection: sortDirection.value,
      selectedBrands: selectedBrands.value,
      selectedPriceRanges: selectedPriceRanges.value,
      selectedStorageSizes: selectedStorageSizes.value,
      searchKeyword: searchKeyword.value,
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
      if (Array.isArray(s.selectedPriceRanges)) selectedPriceRanges.value = s.selectedPriceRanges;
      if (Array.isArray(s.selectedStorageSizes)) selectedStorageSizes.value = s.selectedStorageSizes;
      if (typeof s.searchKeyword === 'string') searchKeyword.value = s.searchKeyword;
      if (typeof s.page === 'number') page.value = s.page;
      if (typeof s.pageSize === 'number') pageSize.value = s.pageSize;
    }
  } catch (e) {
    console.error('Failed to load settings:', e);
  }
}

const fetchAllBrands = async () => {
  try {
    const brands = await fetcher.brands.getBrands();
    allBrands.value = brands.map(brand => brand.name).sort((a, b) => a.localeCompare(b));
  } catch (e) {
    console.error('Error fetching brands:', e);
    allBrands.value = [];
  }
};

const fetchAllStorageSizes = async () => {
  try {
    const storageSizes = await fetcher.saleitems.getStorageSizes();
    allStorageSizes.value = storageSizes;
  } catch (e) {
    console.error('Error fetching storage sizes:', e);
    allStorageSizes.value = [];
  }
};

const fetchItems = async () => {
  if (isFetching) return;
  try {
    isFetching = true;
    loading.value = true;
    error.value = null;
    const res = await fetcher.saleitems.getSaleItemsPaginated({
      page: page.value,
      size: pageSize.value,
      filterBrands: selectedBrands.value,
      filterPriceRanges: selectedPriceRanges.value,
      filterStorageSizes: selectedStorageSizes.value,
      sortField: sortField.value,
      sortDirection: sortDirection.value,
      searchKeyword: searchKeyword.value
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
    loading.value = false;
  }
};

// Debounced search function
const debouncedSearch = () => {
  if (searchTimeout) {
    clearTimeout(searchTimeout);
  }
  searchTimeout = setTimeout(() => {
    if (!isRestoringSettings) {
      page.value = 0;
      saveSettings();
      fetchItems();
    }
  }, 300); // 300ms delay
};

const handleAddSaleItem = () => {
  router.push('/sale-items/add');
};

const handleSaleItemAdded = () => {
  if (route.query.message) {
    setMessage(route.query.message);
    setTimeout(() => {
      clearMessage();
      router.replace({ query: {} });
    }, 3000);
  }
};

const handlePageChange = async (newPage) => {
  if (newPage >= 0) {
    // ถ้าเป็นการไปหน้าสุดท้าย ให้ดึงข้อมูลล่าสุดก่อน
    if (newPage === totalPages.value - 1) {
      const res = await fetcher.saleitems.getSaleItemsPaginated({
        page: 0,
        size: pageSize.value,
        filterBrands: selectedBrands.value,
        filterPriceRanges: selectedPriceRanges.value,
        filterStorageSizes: selectedStorageSizes.value,
        sortField: sortField.value,
        sortDirection: sortDirection.value,
        searchKeyword: searchKeyword.value
      });
      totalPages.value = res.totalPages;
      newPage = res.totalPages - 1;
    }
    
    if (newPage < totalPages.value) {
      page.value = newPage;
      await fetchItems();
    }
  }
};

const handleSizeChange = (e) => {
  const newSize = Number(e.target.value);
  if (newSize !== pageSize.value) {
    pageSize.value = newSize;
  }
};

// Handle search events
const handleSearch = () => {
  if (!isRestoringSettings) {
    page.value = 0;
    saveSettings();
    fetchItems();
  }
};

const handleSearchClear = () => {
  if (!isRestoringSettings) {
    searchKeyword.value = '';
    page.value = 0;
    saveSettings();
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

watch(selectedPriceRanges, (newRanges, oldRanges) => {
  if (isRestoringSettings) return;
  if (JSON.stringify(newRanges) !== JSON.stringify(oldRanges)) {
    page.value = 0;
  }
  saveSettings();
  fetchItems();
}, { deep: true });

watch(selectedStorageSizes, (newSizes, oldSizes) => {
  if (isRestoringSettings) return;
  if (JSON.stringify(newSizes) !== JSON.stringify(oldSizes)) {
    page.value = 0;
  }
  saveSettings();
  fetchItems();
}, { deep: true });

// Watch search keyword with debouncing
watch(searchKeyword, (newKeyword, oldKeyword) => {
  if (isRestoringSettings) return;
  if (newKeyword !== oldKeyword) {
    debouncedSearch();
  }
});

watch(page, () => {
  saveSettings();
  fetchItems();
});

onMounted(async () => {
  isRestoringSettings = true;
  loadSettings();
  await Promise.all([fetchAllBrands(), fetchAllStorageSizes()]);
  await fetchItems();
  isRestoringSettings = false;
});

onUnmounted(() => {
  if (searchTimeout) {
    clearTimeout(searchTimeout);
  }
});
</script>

<template>
  <div class="p-6 max-w-6xl mx-auto">
    <!-- Success Message -->
    <SuccessMessage 
      :message="successMessage" 
      @close="clearMessage"
    />

    <!-- Header + Add Button -->
    <div class="flex flex-col items-start mb-8">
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

    <!-- Search Bar -->
    <div class="bg-white rounded-lg shadow p-4 mb-6">
      <SearchBar 
        v-model="searchKeyword"
        placeholder="Search by description, model, or color..."
        @search="handleSearch"
        @clear="handleSearchClear"
      />
    </div>

    <!-- Filters -->
    <div class="bg-white rounded-lg shadow p-4 mb-6">
      <FilterContainer 
        :all-brands="allBrands"
        :all-storage-sizes="allStorageSizes"
        :selected-brands="selectedBrands"
        :selected-price-ranges="selectedPriceRanges"
        :selected-storage-sizes="selectedStorageSizes"
        @update:selected-brands="(value) => selectedBrands = value"
        @update:selected-price-ranges="(value) => selectedPriceRanges = value"
        @update:selected-storage-sizes="(value) => selectedStorageSizes = value"
      />
    </div>

    <!-- Toolbar Show size/Sort -->
    <div class="flex items-center w-full bg-white rounded-lg shadow px-4 py-2 mb-6 gap-2">
      <!-- Page size -->
      <div class="flex items-center">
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
      <SortControls 
        v-model:sort-field="sortField"
        v-model:sort-direction="sortDirection"
      />
    </div>

    <!-- Error -->
    <ErrorDisplay :error="error" />

    <!-- Loading -->
    <LoadingSpinner v-if="loading" />

    <!-- No items -->
    <div v-else-if="items.length === 0" class="text-center text-gray-400 text-xl py-20">
      No sale item
    </div>

    <!-- Item list -->
    <SaleItemsGrid v-else :items="items" />

    <!-- Pagination -->
    <Pagination 
      :page="page"
      :total-pages="totalPages"
      @page-change="handlePageChange"
    />
  </div>
</template> 