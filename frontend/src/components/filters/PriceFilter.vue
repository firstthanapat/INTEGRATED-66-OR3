<script setup>
import { ref, computed, nextTick, onMounted, onUnmounted } from 'vue';

const props = defineProps({
  selectedPriceRanges: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['update:selectedPriceRanges']);

const showPriceDropdown = ref(false);
const customMinPrice = ref('');
const customMaxPrice = ref('');
const showCustomInput = ref(false);

// Predefined price ranges
const PREDEFINED_RANGES = [
  { label: '0 - 5,000 Baht', min: 0, max: 5000 },
  { label: '5,001 - 10,000 Baht', min: 5001, max: 10000 },
  { label: '10,001 - 20,000 Baht', min: 10001, max: 20000 },
  { label: '20,001 - 30,000 Baht', min: 20001, max: 30000 },
  { label: '30,001 - 40,000 Baht', min: 30001, max: 40000 },
  { label: '40,001 - 50,000 Baht', min: 40001, max: 50000 }
];

const addPriceRange = (range) => {
  if (!range) return;
  // Allow only ONE selected range at a time per PBI 14
  const newSelectedRanges = [range];
  emit('update:selectedPriceRanges', newSelectedRanges);
  showPriceDropdown.value = false;
  showCustomInput.value = false;
};

const removePriceRange = () => {
  emit('update:selectedPriceRanges', []);
};



const addCustomPriceRange = () => {
  const min = customMinPrice.value ? parseInt(customMinPrice.value) : null;
  const max = customMaxPrice.value ? parseInt(customMaxPrice.value) : null;
  
  if (min !== null) {
    let label = '';
    if (max !== null) {
      if (max >= min) {
        label = `${min.toLocaleString()} - ${max.toLocaleString()} Baht`;
      } else {
        return; // Invalid range
      }
    } else {
      // Per PBI: only min provided => equal to that exact value
      label = `${min.toLocaleString()} Baht`;
      // Ensure max is null to signal equality on BE
    }
    
    const customRange = { label, min, max, isCustom: true };
    addPriceRange(customRange);
    customMinPrice.value = '';
    customMaxPrice.value = '';
  }
};

const openPriceDropdown = () => {
  showPriceDropdown.value = true;
};

const toggleCustomInput = () => {
  showCustomInput.value = !showCustomInput.value;
};

function handleClickOutside(event) {
  if (
    showPriceDropdown.value &&
    !event.target.closest('.itbms-price-filter') &&
    !event.target.closest('.itbms-price-filter-button')
  ) {
    showPriceDropdown.value = false;
    showCustomInput.value = false;
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside);
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
});
</script>

<template>
  <div class="relative flex items-center w-full max-w-lg">
    <div class="flex flex-wrap items-center gap-1 px-2 py-1 border rounded w-full bg-white min-h-[42px] itbms-price-filter">
      <span v-for="range in selectedPriceRanges" :key="range.label" class="itbms-price-item bg-blue-100 text-blue-700 px-2 py-1 rounded flex items-center">
        {{ range.label }}
        <button class="itbms-price-item-clear ml-1 text-blue-500 hover:text-red-500" @click.stop="removePriceRange(range)" title="Remove">
          <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
            <path fill-rule="evenodd" d="M6.293 6.293a1 1 0 011.414 0L10 8.586l2.293-2.293a1 1 0 111.414 1.414L11.414 10l2.293 2.293a1 1 0 01-1.414 1.414L10 11.414l-2.293 4.293a1 1 0 01-1.414-1.414L8.586 10 6.293 7.707a1 1 0 010-1.414z" clip-rule="evenodd"/>
          </svg>
        </button>
      </span>
      <input
        type="text"
        placeholder="Price Range"
        class="flex-1 border-0 outline-none min-w-[120px] bg-transparent cursor-pointer"
        @click="openPriceDropdown"
        readonly
        style="background: transparent;"
      />
    </div>
    <button
      class="itbms-price-filter-button flex items-center px-3 py-2 ml-2 rounded border border-gray-300 bg-white hover:bg-blue-100 relative"
      @click.stop="showPriceDropdown = !showPriceDropdown"
      :aria-expanded="showPriceDropdown"
      type="button"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
      </svg>
      <div 
        v-if="showPriceDropdown" 
        class="absolute left-0 top-full mt-1 w-64 bg-white border border-gray-200 rounded shadow-lg z-50 max-h-80 overflow-auto"
        @click.stop
      >
        <!-- Predefined Price Options -->
        <div class="p-2 border-b">
          <h4 class="font-semibold text-gray-700 mb-2">Price options</h4>
          <div class="space-y-1">
            <div v-for="range in PREDEFINED_RANGES" 
              :key="range.label" 
              @click.stop="addPriceRange(range)" 
              class="itbms-price-item px-3 py-1.5 cursor-pointer hover:bg-blue-50 text-gray-700 hover:text-blue-700 text-sm"
            >
              {{ range.label }}
            </div>
          </div>
        </div>
        
        <!-- Custom Price Range -->
        <div class="p-2">
          <div class="flex items-center justify-between mb-2">
            <h4 class="font-semibold text-gray-700">Custom Range</h4>
            <button 
              @click.stop="toggleCustomInput"
              class="text-blue-500 hover:text-blue-700 text-sm"
            >
              {{ showCustomInput ? 'Cancel' : 'Add Custom' }}
            </button>
          </div>
          
          <div v-if="showCustomInput" class="space-y-2">
            <div class="flex items-center gap-2">
              <input
                v-model="customMinPrice"
                type="number"
                placeholder="Min Price"
                class="itbms-price-item-min flex-1 border rounded px-2 py-1 text-sm"
                min="0"
              />
              <span class="text-gray-500">-</span>
              <input
                v-model="customMaxPrice"
                type="number"
                placeholder="Max Price"
                class="itbms-price-item-max flex-1 border rounded px-2 py-1 text-sm"
                min="0"
              />
              <span class="text-gray-500 text-sm">Baht</span>
            </div>
            <button 
              @click.stop="addCustomPriceRange"
              class="w-full bg-blue-500 text-white py-1 px-2 rounded text-sm hover:bg-blue-600"
            >
              Add Range
            </button>
          </div>
        </div>
      </div>
    </button>
  </div>
</template> 