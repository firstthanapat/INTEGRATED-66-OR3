<script setup>
import { ref, watch, computed } from 'vue';
import BrandFilter from './BrandFilter.vue';
import PriceFilter from './PriceFilter.vue';
import StorageSizeFilter from './StorageSizeFilter.vue';

const props = defineProps({
  allBrands: {
    type: Array,
    default: () => []
  },
  allStorageSizes: {
    type: Array,
    default: () => []
  },
  selectedBrands: {
    type: Array,
    default: () => []
  },
  selectedPriceRanges: {
    type: Array,
    default: () => []
  },
  selectedStorageSizes: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits([
  'update:selectedBrands',
  'update:selectedPriceRanges', 
  'update:selectedStorageSizes',
  'filters-changed'
]);

const clearAllFilters = () => {
  emit('update:selectedBrands', []);
  emit('update:selectedPriceRanges', []);
  emit('update:selectedStorageSizes', []);
};

const hasAnyFilters = computed(() => {
  return props.selectedBrands.length > 0 || 
         props.selectedPriceRanges.length > 0 || 
         props.selectedStorageSizes.length > 0;
});

// Watch for any filter changes and emit the combined event
watch(
  [() => props.selectedBrands, () => props.selectedPriceRanges, () => props.selectedStorageSizes],
  ([brands, priceRanges, storageSizes]) => {
    const hasFilters = brands.length > 0 || priceRanges.length > 0 || storageSizes.length > 0;
    emit('filters-changed', {
      brands,
      priceRanges,
      storageSizes,
      hasFilters
    });
  },
  { deep: true, immediate: true }
);
</script>

<template>
  <div class="flex flex-wrap items-end gap-4 w-full">
    <!-- Brand Filter -->
    <div class="flex-1 min-w-[200px]">
      <label class="block text-sm font-medium text-gray-700 mb-1">Brand</label>
      <BrandFilter 
        :all-brands="allBrands"
        :selected-brands="selectedBrands"
        @update:selected-brands="(value) => emit('update:selectedBrands', value)"
      />
    </div>

    <!-- Price Filter -->
    <div class="flex-1 min-w-[200px]">
      <label class="block text-sm font-medium text-gray-700 mb-1">Price</label>
      <PriceFilter 
        :selected-price-ranges="selectedPriceRanges"
        @update:selected-price-ranges="(value) => emit('update:selectedPriceRanges', value)"
      />
    </div>

    <!-- Storage Size Filter -->
    <div class="flex-1 min-w-[200px]">
      <label class="block text-sm font-medium text-gray-700 mb-1">Storage Size</label>
      <StorageSizeFilter 
        :all-storage-sizes="allStorageSizes"
        :selected-storage-sizes="selectedStorageSizes"
        @update:selected-storage-sizes="(value) => emit('update:selectedStorageSizes', value)"
      />
    </div>

    <!-- Clear All Button -->
    <div class="flex-shrink-0">
      <button 
        @click="clearAllFilters"
        class="itbms-brand-filter-clear px-6 py-2 border rounded bg-gray-100 hover:bg-red-100 text-gray-700 hover:text-red-700 transition-colors font-medium disabled:opacity-50 disabled:cursor-not-allowed"
        :disabled="!hasAnyFilters"
      >
        Clear
      </button>
    </div>
  </div>
</template> 