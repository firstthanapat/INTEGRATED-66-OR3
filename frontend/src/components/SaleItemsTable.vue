<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const items = ref([]);
const loading = ref(false);
const error = ref(null);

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

onMounted(fetchItems);
</script>

<template>
  <div class="max-w-6xl mx-auto mt-8">
    <div class="flex justify-between items-center mb-6">
      <button data-testid="itbms-sale-item-add" class="bg-blue-600 text-white px-4 py-2 rounded shadow hover:bg-blue-700 transition">Add Sale Item</button>
      <button @click="addBrand" data-testid="itbms-manage-brand" class="bg-gray-200 text-blue-700 px-4 py-2 rounded shadow hover:bg-gray-300 transition">Manage Brand</button>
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
          <tr v-for="item in items" :key="item.id" data-testid="itbms-row" class="hover:bg-blue-50 transition">
            <td class="py-2 px-3">{{ item.id }}</td>
            <td class="py-2 px-3" data-testid="itbms-brand">{{ item.brandName }}</td>
            <td class="py-2 px-3" data-testid="itbms-model">{{ item.model }}</td>
            <td class="py-2 px-3" data-testid="itbms-ramGb">{{ item.ramGb || '-'}}</td>
            <td class="py-2 px-3" data-testid="itbms-storageGb">{{ item.storageGb || '-'}}</td>
            <td class="py-2 px-3" data-testid="itbms-color">{{ item.color || '-'}}</td>
            <td class="py-2 px-3" data-testid="itbms-screenSizeInch">{{ item.screenSizeInch || '-'}}</td>
            <td class="py-2 px-3" data-testid="itbms-price">{{ item.price}}</td>
            <td class="py-2 px-3" data-testid="itbms-quantity">{{ item.quantity  }}</td>
            <td class="py-2 px-3 flex gap-2">
              <button data-testid="itbms-edit-button" class="bg-yellow-400 hover:bg-yellow-500 text-white px-2 py-1 rounded">E</button>
              <button data-testid="itbms-delete-button" class="bg-red-500 hover:bg-red-600 text-white px-2 py-1 rounded">D</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="items.length === 0" class="text-center text-gray-400 py-8">No sale items found.</div>
    </div>
  </div>
</template>