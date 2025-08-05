<script setup>
const props = defineProps({
  page: {
    type: Number,
    default: 0
  },
  totalPages: {
    type: Number,
    default: 1
  }
});

const emit = defineEmits(['page-change']);

const goToPage = (p) => {
  if (p >= 0 && p < props.totalPages) {
    emit('page-change', p);
  }
};

function getPageNumbers(page, totalPages) {
  if (totalPages <= 10) return Array.from({ length: totalPages }, (_, i) => i);
  if (page < 5) return Array.from({ length: 10 }, (_, i) => i);
  if (page > totalPages - 6) return Array.from({ length: 10 }, (_, i) => totalPages - 10 + i);
  return Array.from({ length: 10 }, (_, i) => page - 4 + i);
}
</script>

<template>
  <div class="flex justify-center items-center gap-1 mt-8" v-show="totalPages > 1">
    <button @click="goToPage(0)" :disabled="page === 0" class="itbms-page-first px-2 py-1 border rounded disabled:opacity-50">First</button>
    <button @click="goToPage(page-1)" :disabled="page === 0" class="itbms-page-prev px-2 py-1 border rounded disabled:opacity-50">Prev</button>
    <button
      v-for="p in getPageNumbers(page, totalPages)"
      :key="p"
      @click="goToPage(p)"
      :disabled="page === p"
      :class="['itbms-page-' + p, 'px-2 py-1 border rounded', page === p ? 'bg-blue-500 text-white font-bold' : 'bg-white hover:bg-blue-100']"
    >
      {{ p + 1 }}
    </button>
    <button @click="goToPage(page+1)" :disabled="page === totalPages-1" class="itbms-page-next px-2 py-1 border rounded disabled:opacity-50">Next</button>
    <button @click="goToPage(totalPages-1)" :disabled="page === totalPages-1" class="itbms-page-last px-2 py-1 border rounded disabled:opacity-50">Last</button>
  </div>
</template> 