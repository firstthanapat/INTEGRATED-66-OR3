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
    error.value = 'Failed to fetch sale items';
  } finally {
    loading.value = false;
  }
};

const addBrand = () => {
  router.push('/sale-items/list/brand');
};

const addSaleItem = () => {
  router.push({ path: '/sale-items/add', query: { from: 'list' } });
};

const editSaleItem = (id) => {
  router.push(`/sale-items/${id}/edit`);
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
    <div v-if="message" class="mb-4 px-4 py-2 rounded bg-green-100 text-green-800 border border-green-300 shadow">
      {{ message }}
    </div>
    <!-- Delete Confirmation Modal -->
    <!-- ใหม่: ไม่มี overlay ดำ, modal กล่องลอยกลางจอ -->
    <div v-if="showDeleteModal"
      class="absolute left-1/2 top-1/2 -translate-x-1/2 -translate-y-1/2 bg-white rounded-lg p-6 max-w-md w-full shadow-lg z-50 border border-gray-200">
      <h3 class="text-xl font-semibold text-gray-900 mb-4">Confirm Delete</h3>
      <p class="text-gray-600 mb-6">
        Are you sure you want to delete this sale item?
        <span class="block font-medium mt-2">
          {{ itemToDelete?.brandName }} - {{ itemToDelete?.model }}
        </span>
      </p>
      <div class="flex justify-end gap-4">
        <button @click="cancelDelete" class="px-4 py-2 bg-gray-200 text-gray-800 rounded hover:bg-gray-300 transition">
          Cancel
        </button>
        <button @click="handleDelete" class="px-4 py-2 bg-red-500 text-white rounded hover:bg-red-600 transition">
          Delete
        </button>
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
    <div v-else-if="error" class="itbms-error text-center py-8 text-red-500 font-semibold">{{ error }}</div>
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
            <td class="itbms-id py-2 px-3">{{ item.id }}</td>
            <td class="itbms-brand py-2 px-3">{{ item.brandName }}</td>
            <td class="itbms-model py-2 px-3">{{ item.model }}</td>
            <td class="itbms-ramGb py-2 px-3">{{ item.ramGb || '-' }}</td>
            <td class="itbms-storageGb py-2 px-3">{{ item.storageGb || '-' }}</td>
            <td class="itbms-color py-2 px-3">{{ item.color || '-' }}</td>
            <td class="itbms-screenSizeInch py-2 px-3">{{ item.screenSizeInch || '-' }}</td>
            <td class="itbms-price py-2 px-3">{{ item.price }}</td>
            <td class="itbms-quantity py-2 px-3">{{ item.quantity }}</td>
            <td class="itbms-actions py-2 px-3 flex gap-2">
              <button @click="editSaleItem(item.id)"
                class="itbms-edit-button bg-yellow-400 hover:bg-yellow-500 text-white px-2 py-1 rounded">Edit</button>
              <button @click="confirmDelete(item)"
                class="itbms-delete-button bg-red-500 hover:bg-red-600 text-white px-2 py-1 rounded">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="items.length === 0" class="itbms-empty text-center text-gray-400 py-8">No sale items found.</div>
    </div>
  </div>
</template>
