<script setup>
import { ref, computed, nextTick } from 'vue';

const props = defineProps({
  allBrands: {
    type: Array,
    default: () => []
  },
  selectedBrands: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['update:selectedBrands']);

const brandInput = ref('');
const showBrandDropdown = ref(false);
const brandInputRef = ref(null);
const isShowAll = ref(false);

const addBrandFilter = (brand) => {
  if (brand && !props.selectedBrands.includes(brand) && props.allBrands.includes(brand)) {
    const newSelectedBrands = [...props.selectedBrands, brand];
    emit('update:selectedBrands', newSelectedBrands);
  }
  isShowAll.value = false;
  brandInput.value = '';
  showBrandDropdown.value = true;
  nextTick(() => {
    brandInputRef.value && brandInputRef.value.focus();
  });
};

const removeBrand = (brand) => {
  const newSelectedBrands = props.selectedBrands.filter(b => b !== brand);
  emit('update:selectedBrands', newSelectedBrands);
};

const clearBrandFilter = () => {
  emit('update:selectedBrands', []);
  isShowAll.value = true;
  brandInput.value = '';
  showBrandDropdown.value = false;
};

const filteredBrands = computed(() => {
  if (!brandInput.value) return props.allBrands.filter(b => !props.selectedBrands.includes(b));
  return props.allBrands.filter(b => b.toLowerCase().includes(brandInput.value.toLowerCase()) && !props.selectedBrands.includes(b));
});

const handleBrandInputEnter = () => {
  if (filteredBrands.value.length) addBrandFilter(filteredBrands.value[0]);
};

const focusInput = () => {
  nextTick(() => {
    brandInputRef.value && brandInputRef.value.focus();
  });
};

const openBrandDropdown = () => {
  showBrandDropdown.value = true;
  nextTick(() => {
    brandInputRef.value && brandInputRef.value.focus();
  });
};

function handleClickOutside(event) {
  if (
    showBrandDropdown.value &&
    !event.target.closest('.itbms-brand-filter') &&
    !event.target.closest('.itbms-brand-filter-button')
  ) {
    showBrandDropdown.value = false;
  }
}
</script>

<template>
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
</template> 