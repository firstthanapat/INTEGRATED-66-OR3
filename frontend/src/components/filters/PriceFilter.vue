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
const priceValidationError = ref('');

// Predefined price ranges
const PREDEFINED_RANGES = [
  { label: '0 - 5,000 Baht', min: 0, max: 5000 },
  { label: '5,001 - 10,000 Baht', min: 5001, max: 10000 },
  { label: '10,001 - 20,000 Baht', min: 10001, max: 20000 },
  { label: '20,001 - 30,000 Baht', min: 20001, max: 30000 },
  { label: '30,001 - 40,000 Baht', min: 30001, max: 40000 },
  { label: '40,001 - 50,000 Baht', min: 40001, max: 50000 }
];

const validateCustomPriceRange = () => {
  const hasMin = customMinPrice.value && String(customMinPrice.value).trim() !== '';
  const hasMax = customMaxPrice.value && String(customMaxPrice.value).trim() !== '';
  
  if (hasMax && !hasMin) {
    priceValidationError.value = 'Please specify minimum price when maximum price is provided.';
    return false;
  }
  
  // Check if max is less than min when both values are provided
  if (hasMin && hasMax) {
    const min = parseInt(customMinPrice.value);
    const max = parseInt(customMaxPrice.value);
    
    if (max < min) {
      priceValidationError.value = 'Maximum price cannot be less than minimum price.';
      return false;
    }
  }
  
  priceValidationError.value = '';
  return true;
};

const isApplyDisabled = computed(() => {
  const hasMin = customMinPrice.value !== '' && customMinPrice.value !== null;
  const hasMax = customMaxPrice.value !== '' && customMaxPrice.value !== null;

  // Check if max is less than min
  if (hasMin && hasMax) {
    const min = parseInt(customMinPrice.value);
    const max = parseInt(customMaxPrice.value);
    if (max < min) {
      return true;
    }
  }

  return (!hasMin && !hasMax) || (hasMax && !hasMin);
});


const addPriceRange = (range) => {
  if (!range) return;
  // Allow only ONE selected range at a time per PBI 14
  const newSelectedRanges = [range];
  emit('update:selectedPriceRanges', newSelectedRanges);
  showPriceDropdown.value = false;
};

const removePriceRange = () => {
  emit('update:selectedPriceRanges', []);
};

const addCustomPriceRange = () => {
  // Validate before proceeding
  if (!validateCustomPriceRange()) {
    return;
  }
  
  const min = customMinPrice.value ? parseInt(customMinPrice.value) : null;
  let max = customMaxPrice.value ? parseInt(customMaxPrice.value) : null;
  
  // If only min is provided, set max = min
  if (min !== null && max === null) {
    max = min;
  }
  
  if (min !== null || max !== null) {
    let label = '';
    
    if (min !== null && max !== null) {
      if (min === max) {
        label = `${min} Baht`;
      } else {
        label = `${min} - ${max} Baht`;
      }
    }
    
    const customRange = { label, min, max, isCustom: true };
    addPriceRange(customRange);
    customMinPrice.value = '';
    customMaxPrice.value = '';
  }
};

const openPriceDropdown = () => {
  showPriceDropdown.value = true;
  // Clear validation error when opening dropdown
  priceValidationError.value = '';
};

const clearValidationError = () => {
  if (priceValidationError.value) {
    priceValidationError.value = '';
  }
};

function handleClickOutside(event) {
  if (
    showPriceDropdown.value &&
    !event.target.closest('.itbms-price-filter') &&
    !event.target.closest('.itbms-price-filter-button')
  ) {
    showPriceDropdown.value = false;
    // Clear validation error when closing dropdown
    priceValidationError.value = '';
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
    <div class="flex flex-wrap items-center gap-1 px-3 py-2 border border-gray-300 rounded-lg w-full bg-white min-h-[42px] itbms-price-filter shadow-sm hover:border-blue-400 transition-colors">
      <span v-for="range in selectedPriceRanges" :key="range.label" class="itbms-price-item bg-blue-100 text-blue-700 px-3 py-1 rounded-full flex items-center text-sm font-medium">
        {{ range.label }}
        <button class="itbms-price-item-clear ml-2 text-blue-500 hover:text-red-500 transition-colors" @click.stop="removePriceRange(range)" title="Remove">
          <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 20 20">
            <path fill-rule="evenodd" d="M6.293 6.293a1 1 0 011.414 0L10 8.586l2.293-2.293a1 1 0 111.414 1.414L11.414 10l2.293 2.293a1 1 0 01-1.414 1.414L10 11.414l-2.293 4.293a1 1 0 01-1.414-1.414L8.586 10 6.293 7.707a1 1 0 010-1.414z" clip-rule="evenodd"/>
          </svg>
        </button>
      </span>
      <input
        type="text"
        placeholder="Price range"
        class="flex-1 border-0 outline-none min-w-[120px] bg-transparent cursor-pointer text-gray-600 placeholder-gray-400"
        @click="openPriceDropdown"
        readonly
        style="background: transparent;"
      />
    </div>
    <button
      class="itbms-price-filter-button flex items-center px-3 py-2 ml-2 rounded-lg border border-gray-300 bg-white hover:bg-blue-50 hover:border-blue-400 relative transition-all duration-200"
      @click.stop="showPriceDropdown = !showPriceDropdown"
      :aria-expanded="showPriceDropdown"
      type="button"
    >
      <svg class="w-4 h-4 text-gray-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
      </svg>
      <div 
        v-if="showPriceDropdown" 
        class="absolute left-0 top-full mt-2 w-80 bg-white border border-gray-200 rounded-xl shadow-xl z-50 max-h-96 overflow-y-auto"
        @click.stop
      >
       

        <!-- Predefined Price Options -->
        <div class="p-4 border-b border-gray-100">
          <div class="grid grid-cols-1 gap-2">
            <div v-for="range in PREDEFINED_RANGES" 
              :key="range.label" 
              @click.stop="addPriceRange(range)" 
              class="itbms-price-item px-4 py-3 cursor-pointer hover:bg-blue-50 text-gray-700 hover:text-blue-700 text-sm rounded-lg border border-gray-200 hover:border-blue-300 transition-all duration-200 hover:shadow-sm"
            >
              <div class="flex items-center justify-between">
                <span class="font-medium">{{ range.label }}</span>
                <svg class="w-4 h-4 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7"/>
                </svg>
              </div>
            </div>
          </div>
        </div>
        
        <!-- Custom Price Range -->
        <div class="p-4 bg-gray-50">
          
          <!-- Validation Error Display -->
          <div v-if="priceValidationError" class="mb-3 p-3 bg-red-50 border border-red-200 rounded-lg">
            <div class="flex items-start">
              <svg class="w-5 h-5 text-red-500 mt-0.5 mr-2 flex-shrink-0" fill="currentColor" viewBox="0 0 20 20">
                <path fill-rule="evenodd" d="M18 10a8 8 0 11-16 0 8 8 0 0116 0zm-7 4a1 1 0 11-2 0 1 1 0 012 0zm-1-9a1 1 0 00-1 1v4a1 1 0 102 0V6a1 1 0 00-1-1z" clip-rule="evenodd"/>
              </svg>
              <p class="text-red-600 text-sm font-medium">{{ priceValidationError }}</p>
            </div>
          </div>
          
          <div class="space-y-3">
            <div class="flex items-center gap-3">
              <div class="flex-1">
                <input
                  v-model.number="customMinPrice"
                  type="number"
                  placeholder="Min"
                  class="itbms-price-item-min w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all duration-200"
                  min="0"
                  @input="() => { clearValidationError(); validateCustomPriceRange(); }"
                />
              </div>
              <div class="flex-1">
                <input
                  v-model.number="customMaxPrice"
                  type="number"
                  placeholder="Max"
                  class="itbms-price-item-max w-full border border-gray-300 rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-all duration-200"
                  min="0"
                  @input="() => { clearValidationError(); validateCustomPriceRange(); }"
                />
              </div>
            </div>
            <button 
              @click.stop="addCustomPriceRange"
              class="w-full py-2 px-4 rounded-lg text-sm font-medium transition-all duration-200 shadow-sm"
              :class="isApplyDisabled 
                ? 'bg-gray-300 text-gray-500 cursor-not-allowed' 
                : 'bg-gradient-to-r from-blue-500 to-blue-600 text-white hover:from-blue-600 hover:to-blue-700 hover:shadow-md'"
              :disabled="isApplyDisabled"
              :title="isApplyDisabled ? 'Please fix the validation errors before applying' : 'Apply custom price range'"
            >
              Apply
            </button>
          </div>
        </div>
      </div>
    </button>
  </div>
</template> 