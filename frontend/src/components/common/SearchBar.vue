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
      />
      <button
        @click="handleSearch"
        class="itbms-search-button"
        type="button"
        title="Search"
      >
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M21 21L16.514 16.506L21 21ZM19 10.5C19 15.194 15.194 19 10.5 19C5.806 19 2 15.194 2 10.5C2 5.806 5.806 2 10.5 2C15.194 2 19 5.806 19 10.5Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>
      <button
        @click="handleClear"
        class="itbms-search-clear-button"
        type="button"
        title="Clear"
        :disabled="!searchText"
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

    // Watch for internal changes to searchText - only update modelValue, don't trigger search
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

    return {
      searchText,
      searchInput,
      handleSearch,
      handleClear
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

.itbms-search-button {
  margin-left: 8px;
  padding: 8px;
  background-color: #3b82f6;
  border: 1px solid #3b82f6;
  border-radius: 6px;
  color: white;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.itbms-search-button:hover {
  background-color: #2563eb;
  border-color: #2563eb;
}

.itbms-search-button:active {
  background-color: #1d4ed8;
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

.itbms-search-clear-button:disabled {
  background-color: #f9fafb;
  border-color: #e5e7eb;
  color: #9ca3af;
  cursor: not-allowed;
}

.itbms-search-clear-button:disabled:hover {
  background-color: #f9fafb;
  border-color: #e5e7eb;
}
</style>
