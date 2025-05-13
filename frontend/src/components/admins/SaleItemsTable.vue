<script setup>
import { ref, onMounted } from 'vue';
import fetcher from '@/libs/fetcher';
import { useRouter } from 'vue-router';

const items = ref([]);
const loading = ref(false);
const error = ref(null);
const router = useRouter();

const fetchItems = async () => {
  loading.value = true;
  error.value = null;
  try {
    items.value = await fetcher.saleitems.getSaleItems();
  } catch (err) {
    error.value = 'Failed to fetch sale items';
  } finally {
    loading.value = false;
  }
};

const handleAddSaleItem = () => {
  router.push({ name: 'add-sale-item', query: { from: 'list' } });
};
const handleEditSaleItem = (id) => {
  router.push({ name: 'edit-sale-item', params: { id } });
};
const handleDeleteSaleItem = (id) => {
  router.push({ name: 'delete-sale-item', params: { id } });
};

onMounted(fetchItems);
</script>

<template>
  <div class="max-w-6xl mx-auto mt-8">
    <div class="flex justify-between items-center mb-6">
      <button @click="handleAddSaleItem" class="itbms-sale-item-add bg-blue-600 text-white px-4 py-2 rounded shadow hover:bg-blue-700 transition">Add Sale Item</button>
      <button class="itbms-manage-brand bg-gray-200 text-blue-700 px-4 py-2 rounded shadow hover:bg-gray-300 transition">Manage Brand</button>
    </div>
    <div v-if="loading" class="text-center py-8 text-blue-600 font-semibold">Loading...</div>
    <div v-else-if="error" class="text-center py-8 text-red-500 font-semibold">{{ error }}</div>
    <div v-else>
      <table class="min-w-full bg-white rounded-lg shadow overflow-hidden">
        <thead class="bg-blue-600 text-white">
          <tr>
            <th class="py-2 px-3">Id</th>
            <th class="py-2 px-3">Brand</th>
            <th class="py-2 px-3">Model</th>
            <th class="py-2 px-3">Ram</th>
            <th class="py-2 px-3">Storage</th>
            <th class="py-2 px-3">Color</th>
            <th class="py-2 px-3">Screen Size</th>
            <th class="py-2 px-3">Price</th>
            <th class="py-2 px-3">Quantity</th>
            <th class="py-2 px-3">Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id" class="itbms-row hover:bg-blue-50 transition">
            <td class="py-2 px-3">{{ item.id }}</td>
            <td class="itbms-brand py-2 px-3">{{ item.brandName }}</td>
            <td class="itbms-model py-2 px-3">{{ item.model }}</td>
            <td class="itbms-ramGb py-2 px-3">{{ item.ramGb }}</td>
            <td class="itbms-storageGb py-2 px-3">{{ item.storageGb }}</td>
            <td class="itbms-color py-2 px-3">{{ item.color }}</td>
            <td class="itbms-screenSizeInch py-2 px-3">{{ item.screenSizeInch }}</td>
            <td class="itbms-price py-2 px-3">{{ item.price }}</td>
            <td class="itbms-quantity py-2 px-3">{{ item.quantity }}</td>
            <td class="py-2 px-3 flex gap-2">
              <button @click="handleEditSaleItem(item.id)" class="itbms-edit-button bg-yellow-400 hover:bg-yellow-500 text-white px-2 py-1 rounded">Edit</button>
              <button @click="handleDeleteSaleItem(item.id)" class="itbms-delete-button bg-red-500 hover:bg-red-600 text-white px-2 py-1 rounded">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="items.length === 0" class="text-center text-gray-400 py-8">No sale items found.</div>
    </div>
  </div>
</template>
