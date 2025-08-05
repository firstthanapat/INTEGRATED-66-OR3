<script setup>
const props = defineProps({
  sortField: {
    type: String,
    default: 'createdOn'
  },
  sortDirection: {
    type: String,
    default: 'asc'
  }
});

const emit = defineEmits(['update:sortField', 'update:sortDirection']);

const setSort = (field, direction) => {
  emit('update:sortField', field);
  emit('update:sortDirection', direction);
};
</script>

<template>
  <div class="flex items-center ml-4">
    <button
      class="itbms-brand-asc px-3 py-1 rounded-l border border-gray-300"
      :class="sortField==='brandName' && sortDirection==='asc' ? 'bg-gray-400 text-white font-bold' : 'bg-white hover:bg-gray-100'"
      @click="setSort('brandName', 'asc')"
      type="button"
    >
      A-Z
    </button>
    <button
      class="itbms-brand-desc px-3 py-1 border-t border-b border-gray-300"
      :class="sortField==='brandName' && sortDirection==='desc' ? 'bg-gray-400 text-white font-bold' : 'bg-white hover:bg-gray-100'"
      @click="setSort('brandName', 'desc')"
      type="button"
    >
      Z-A
    </button>
    <button
      class="itbms-brand-none px-3 py-1 rounded-r border border-gray-300"
      :class="sortField==='createdOn' ? 'bg-gray-400 text-white font-bold' : 'bg-white hover:bg-gray-100'"
      @click="setSort('createdOn', 'asc')"
      type="button"
    >
      No sort
    </button>
  </div>
</template> 