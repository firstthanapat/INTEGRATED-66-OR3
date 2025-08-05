<script setup>
import { useRouter } from 'vue-router';
import { usePriceFormat } from '@/composables/usePriceFormat.js';

const router = useRouter();
const { formatPrice } = usePriceFormat();

const props = defineProps({
  items: {
    type: Array,
    default: () => []
  }
});

const editSaleItem = (id) => {
  router.push({
    path: `/sale-items/${id}/edit`,
    query: { from: 'list' }
  });
};

const confirmDelete = (item) => {
  emit('delete', item);
};

const emit = defineEmits(['delete']);
</script>

<template>
  <table class="itbms-table min-w-full bg-white rounded-lg shadow overflow-hidden">
    <thead class="itbms-thead bg-blue-600 text-white">
      <tr>
        <th class="itbms-th py-2 px-3">Id</th>
        <th class="itbms-th py-2 px-3">Brand</th>
        <th class="itbms-th py-2 px-3">Model</th>
        <th class="itbms-th py-2 px-3">Ram</th>
        <th class="itbms-th py-2 px-3">Storage</th>
        <th class="itbms-th py-2 px-3">Color</th>
        <th class="itbms-th py-2 px-3">Screen Size</th>
        <th class="itbms-th py-2 px-3">Price</th>
        <th class="itbms-th py-2 px-3">Quantity</th>
        <th class="itbms-th py-2 px-3">Action</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="item in items" :key="item.id" class="itbms-row hover:bg-blue-50 transition">
        <td class="itbms-id py-2 px-3">{{ item.id || '-' }}</td>
        <td class="itbms-brand py-2 px-3">{{ item.brandName || '-' }}</td>
        <td class="itbms-model py-2 px-3">{{ item.model || '-' }}</td>
        <td class="itbms-ramGb py-2 px-3">{{ item.ramGb || '-' }}</td>
        <td class="itbms-storageGb py-2 px-3">{{ item.storageGb || '-' }}</td>
        <td class="itbms-color py-2 px-3">{{ item.color || '-' }}</td>
        <td class="itbms-screenSizeInch py-2 px-3">{{ item.screenSizeInch || '-' }}</td>
        <td class="itbms-price py-2 px-3">{{ formatPrice(item.price) }}</td>
        <td class="itbms-quantity py-2 px-3">{{ item.quantity || '-' }}</td>
        <td class="itbms-actions py-2 px-3 space-x-2">
          <button @click="editSaleItem(item.id)"
            class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md text-white bg-blue-500 hover:bg-blue-600 shadow-md hover:shadow-lg transition-all duration-200 itbms-edit-button">
            <svg class="h-4 w-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
            </svg>
            Edit
          </button>
          <button @click="confirmDelete(item)"
            class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md text-white bg-red-500 hover:bg-red-600 shadow-md hover:shadow-lg transition-all duration-200 itbms-delete-button">
            <svg class="h-4 w-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
            </svg>
            Delete
          </button>
        </td>
      </tr>
    </tbody>
  </table>
</template> 