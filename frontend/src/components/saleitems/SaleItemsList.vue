<script setup>
import { ref, onMounted,watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const route = useRoute();
const items = ref([]);
const loading = ref(false);
const error = ref(null);
const showDeleteModal = ref(false);
const itemToDelete = ref(null);
const message = ref('');

const fetchItems = async () => {
  loading.value = true;
  error.value = null;
  try {
    items.value = await fetcher.saleitems.getSaleItemsList();
  } catch (err) {
    error.value = 'no sale item';
  } finally {
    loading.value = false;
  }
};

const addBrand = () => {
  router.push('/brands');
};

const addSaleItem = () => {
  router.push({ path: '/sale-items/add', query: { from: 'list' } });
};

const editSaleItem = (id) => {
  router.push({
    path: `/sale-items/${id}/edit`,
    query: { from: 'list' }
  });
};

const confirmDelete = (item) => {
  itemToDelete.value = item;
  showDeleteModal.value = true;
};

const handleDelete = async () => {
  try {
    await fetcher.saleitems.deleteSaleItem(itemToDelete.value.id);
    showDeleteModal.value = false;
    itemToDelete.value = null;
    await fetchItems();
    // redirect พร้อม message (ให้ watch จัดการ)
    router.replace({ query: { ...route.query, message: 'The sale item has been deleted.' } });
  } catch (err) {
    error.value = 'Failed to delete sale item';
  }
};

const cancelDelete = () => {
  showDeleteModal.value = false;
  itemToDelete.value = null;
};


onMounted(() => {
  fetchItems();
});
watch(
  () => route.query.message,
  (newMessage) => {
    if (newMessage) {
      message.value = newMessage;
      setTimeout(() => {
        // ลบ message ออกจาก query string
        const { message, ...rest } = route.query;
        router.replace({ query: rest });
      }, 3000);
    } else {
      // ถ้า query message หายไป ให้ล้าง message.value ด้วย
      message.value = '';
    }
  },
  { immediate: true }
);
</script>

<template>
  <div class="itbms-sale-items-container max-w-6xl mx-auto mt-8">
    <div v-if="message" class="fixed top-4 right-4 z-50 animate-fade-in-down">
      <div class="bg-white rounded-lg shadow-lg border-l-4 border-blue-500 p-4 flex items-center">
        <div class="flex-shrink-0">
          <svg class="h-6 w-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
          </svg>
        </div>
        <div class="ml-3">
          <p class="text-sm font-medium text-gray-900  itbms-message">{{ message }}</p>
        </div>
        <div class="ml-auto pl-3">
          <div class="-mx-1.5 -my-1.5">
            <button @click="message = ''" class="inline-flex rounded-md p-1.5 text-gray-400 hover:text-gray-500 focus:outline-none">
              <span class="sr-only">ปิด</span>
              <svg class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>
    <!-- Delete Confirmation Dialog -->
    <div v-if="showDeleteModal" class="fixed inset-0 flex items-center justify-center z-[9999]">
      <!-- Overlay -->
      <div class="absolute inset-0 bg-black/50"></div>
      <!-- Modal -->
      <div class="bg-white rounded-lg shadow-lg w-[400px] p-6 relative z-10">
        <h3 class="text-lg font-medium text-center mb-4">Confirm Delete</h3>
        <p class="text-gray-600 text-center mb-3  itbms-message">Do you want to delete this sale item?</p>
        <!-- <div class="bg-blue-50 p-3 rounded-md mb-6">
          <p class="text-blue-800 font-medium text-center">{{ itemToDelete?.brandName }} - {{ itemToDelete?.model }}</p>
        </div> -->
        <div class="flex justify-center gap-4">
          <button @click="handleDelete"
            class="px-6 py-2 bg-red-500 text-white rounded-md hover:bg-red-600 transition-colors itbms-confirm-button">
            Delete
          </button>
          <button @click="cancelDelete" 
            class="px-6 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition-colors itbms-cancel-button">
            Cancel
          </button>
        </div>
      </div>
    </div>

    <div class="itbms-sale-items-header flex justify-between items-center mb-6">
      <button @click="addSaleItem"
        class="itbms-sale-item-add bg-blue-600 text-white px-4 py-2 rounded shadow hover:bg-blue-700 transition">Add
        Sale Item</button>
      <button @click="addBrand"
        class="itbms-manage-brand bg-gray-200 text-blue-700 px-4 py-2 rounded shadow hover:bg-gray-300 transition">Manage
        Brand</button>
    </div>
    <div v-if="loading" class="itbms-loading text-center py-8 text-blue-600 font-semibold">Loading...</div>
    <div v-else-if="error" class="itbms-message py-8 text-red-500 font-semibold text-center">{{ error }}</div>
    <div v-else>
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
            <td class="itbms-price py-2 px-3">{{ item.price ? item.price.toLocaleString() : '-' }}</td>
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
      <div v-if="items.length === 0" class="itbms-empty text-center text-gray-400 py-8">No sale items found.</div>
    </div>
  </div>
</template>
