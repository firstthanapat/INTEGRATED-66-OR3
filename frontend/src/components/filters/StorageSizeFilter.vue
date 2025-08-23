<script setup>
import { ref, computed, nextTick, onMounted, onUnmounted } from 'vue';

const props = defineProps({
  allStorageSizes: {
    type: Array,
    default: () => []
  },
  selectedStorageSizes: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['update:selectedStorageSizes']);

const showStorageDropdown = ref(false);

const addStorageSize = (size) => {
  if (size && !props.selectedStorageSizes.includes(size)) {
    const newSelectedSizes = [...props.selectedStorageSizes, size];
    emit('update:selectedStorageSizes', newSelectedSizes);
  }
  showStorageDropdown.value = false;
};

const removeStorageSize = (size) => {
  const newSelectedSizes = props.selectedStorageSizes.filter(s => s !== size);
  emit('update:selectedStorageSizes', newSelectedSizes);
};



const openStorageDropdown = () => {
  showStorageDropdown.value = true;
};

const PRESET_SIZES = ['32Gb', '64Gb', '128Gb', '256Gb', '512Gb', '1Tb'];

const availableStorageSizes = computed(() => {
  const sizes = Array.from(new Set([...
    PRESET_SIZES,
    ...props.allStorageSizes
  ]));
  // Add "Not specified" option if not already present
  if (!sizes.includes('Not specified')) {
    sizes.push('Not specified');
  }
  // Sort numerically, with "Not specified" at the end
  return sizes.sort((a, b) => {
    if (a === 'Not specified') return 1;
    if (b === 'Not specified') return -1;
    
    // Convert to comparable number in GB (treat 1Tb as 1024Gb)
    const parseToGb = (val) => {
      const m = String(val).match(/(\d+)\s*(gb|tb)/i);
      if (!m) return Number.MAX_SAFE_INTEGER;
      const amount = parseInt(m[1]);
      const unit = m[2].toLowerCase();
      return unit === 'tb' ? amount * 1024 : amount;
    };
    const aNum = parseToGb(a);
    const bNum = parseToGb(b);
    
    if (isNaN(aNum) && isNaN(bNum)) return a.localeCompare(b);
    if (isNaN(aNum)) return 1;
    if (isNaN(bNum)) return -1;
    
    return aNum - bNum;
  });
});

const filteredStorageSizes = computed(() => {
  return availableStorageSizes.value.filter(size => !props.selectedStorageSizes.includes(size));
});

function handleClickOutside(event) {
  if (
    showStorageDropdown.value &&
    !event.target.closest('.itbms-storage-size-filter') &&
    !event.target.closest('.itbms-storage-size-filter-button')
  ) {
    showStorageDropdown.value = false;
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
    <div class="flex flex-wrap items-center gap-1 px-2 py-1 border rounded w-full bg-white min-h-[42px] itbms-storage-size-filter">
      <span v-for="size in selectedStorageSizes" :key="size" class="itbms-storage-size-item bg-blue-100 text-blue-700 px-2 py-1 rounded flex items-center">
        {{ size }}
        <button class="itbms-storage-size-item-clear ml-1 text-blue-500 hover:text-red-500" @click.stop="removeStorageSize(size)" title="Remove">
          <svg class="w-3 h-3" fill="currentColor" viewBox="0 0 20 20">
            <path fill-rule="evenodd" d="M6.293 6.293a1 1 0 011.414 0L10 8.586l2.293-2.293a1 1 0 111.414 1.414L11.414 10l2.293 2.293a1 1 0 01-1.414 1.414L10 11.414l-2.293 4.293a1 1 0 01-1.414-1.414L8.586 10 6.293 7.707a1 1 0 010-1.414z" clip-rule="evenodd"/>
          </svg>
        </button>
      </span>
      <input
        type="text"
        placeholder="Storage size(s)"
        class="flex-1 border-0 outline-none min-w-[120px] bg-transparent cursor-pointer"
        @click="openStorageDropdown"
        readonly
        style="background: transparent;"
      />
    </div>
    <button
      class="itbms-storage-size-filter-button flex items-center px-3 py-2 ml-2 rounded border border-gray-300 bg-white hover:bg-blue-100 relative"
      @click.stop="showStorageDropdown = !showStorageDropdown"
      :aria-expanded="showStorageDropdown"
      type="button"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path>
      </svg>
      <div 
        v-if="showStorageDropdown" 
        class="absolute left-0 top-full mt-1 w-48 bg-white border border-gray-200 rounded shadow-lg z-50 max-h-60 overflow-auto"
        @click.stop
      >
        <div v-if="filteredStorageSizes.length" class="py-1">
          <div v-for="size in filteredStorageSizes" 
            :key="size" 
            @click.stop="addStorageSize(size)" 
            class="itbms-storage-size-item px-3 py-1.5 cursor-pointer hover:bg-blue-50 text-gray-700 hover:text-blue-700 text-sm"
          >
            {{ size }}
          </div>
        </div>
        <div v-else class="px-3 py-1.5 text-gray-400 text-sm">All storage sizes selected</div>
      </div>
    </button>
  </div>
</template> 