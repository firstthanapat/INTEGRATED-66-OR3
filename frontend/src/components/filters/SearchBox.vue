<script setup>
import { ref, watch } from 'vue';

const props = defineProps({
  searchKeyword: {
    type: String,
    default: ''
  }
});

const emit = defineEmits(['update:searchKeyword', 'search']);

const searchText = ref(props.searchKeyword);

// Watch for external changes to searchKeyword
watch(() => props.searchKeyword, (newValue) => {
  searchText.value = newValue;
});

// Watch for local changes and emit updates
watch(searchText, (newValue) => {
  emit('update:searchKeyword', newValue);
});

const handleSearch = () => {
  emit('search', searchText.value);
};

const handleKeyPress = (event) => {
  if (event.key === 'Enter') {
    handleSearch();
  }
};

const clearSearch = () => {
  searchText.value = '';
  emit('update:searchKeyword', '');
  emit('search', '');
};
</script>

<template>
  <div class="flex items-center bg-gray-100 rounded-lg px-3 py-2">
    <input
      v-model="searchText"
      @keypress="handleKeyPress"
      type="text"
      placeholder="Search..."
      class="itbms-search-text flex-1 bg-transparent border-none outline-none text-gray-700 placeholder-gray-500"
    />
    <button
      @click="handleSearch"
      class="ml-2 p-1 text-gray-500 hover:text-gray-700 transition-colors"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
      </svg>
    </button>
    <button
      v-if="searchText"
      @click="clearSearch"
      class="itbms-search-clear-button ml-1 p-1 text-gray-400 hover:text-gray-600 transition-colors border border-gray-300 rounded"
    >
      <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
      </svg>
    </button>
  </div>
</template>

