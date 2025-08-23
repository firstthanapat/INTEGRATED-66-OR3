<template>
  <div class="search-container">
    <div class="search-input-wrapper">
      <input
        ref="searchInput"
        v-model="searchText"
        type="text"
        class="itbms-search-text"
        placeholder="Search..."
        @keyup.enter="handleSearch"
        @input="handleInput"
      />
      <button
        v-if="searchText"
        @click="handleClear"
        class="itbms-search-clear-button"
        type="button"
      >
        Clear
      </button>
    </div>
  </div>
</template>

<script>
import { ref, watch } from 'vue'

export default {
  name: 'SearchBar',
  props: {
    modelValue: {
      type: String,
      default: ''
    },
    placeholder: {
      type: String,
      default: 'Search...'
    }
  },
  emits: ['update:modelValue', 'search', 'clear'],
  setup(props, { emit }) {
    const searchText = ref(props.modelValue)
    const searchInput = ref(null)

    // Watch for external changes to modelValue
    watch(() => props.modelValue, (newValue) => {
      searchText.value = newValue
    })

    // Watch for internal changes to searchText
    watch(searchText, (newValue) => {
      emit('update:modelValue', newValue)
    })

    const handleSearch = () => {
      emit('search', searchText.value)
    }

    const handleClear = () => {
      searchText.value = ''
      emit('clear')
      // Focus back to search input after clearing
      if (searchInput.value) {
        searchInput.value.focus()
      }
    }

    const handleInput = () => {
      // Emit input event for real-time search
      emit('update:modelValue', searchText.value)
    }

    return {
      searchText,
      searchInput,
      handleSearch,
      handleClear,
      handleInput
    }
  }
}
</script>

<style scoped>
.search-container {
  display: flex;
  align-items: center;
  width: 100%;
}

.search-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
  max-width: 400px;
}

.itbms-search-text {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s ease;
}

.itbms-search-text:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.itbms-search-text::placeholder {
  color: #9ca3af;
}

.itbms-search-clear-button {
  margin-left: 8px;
  padding: 8px 12px;
  background-color: #f3f4f6;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  color: #374151;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.itbms-search-clear-button:hover {
  background-color: #e5e7eb;
  border-color: #9ca3af;
}

.itbms-search-clear-button:active {
  background-color: #d1d5db;
}
</style>
