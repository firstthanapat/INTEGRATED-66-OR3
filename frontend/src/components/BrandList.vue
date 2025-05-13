<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const brands = ref([]);
const loading = ref(false);
const error = ref(null);

const fetchBrands = async () => {
  try {
    loading.value = true;
    error.value = null;
    brands.value = await fetcher.saleitems.getBrandsAll();
  } catch (err) {
    error.value = 'Failed to load brands';
    console.error('Error loading brands:', err);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchBrands();
});
</script>
 
<template>
  <div class="max-w-6xl mx-auto mt-8">
    <div class="flex justify-between items-center mb-6">
      <h1 class="text-2xl font-bold text-gray-800">Brand Management</h1>
      <button class="bg-blue-600 text-white px-4 py-2 rounded shadow hover:bg-blue-700 transition">Add Brand</button>
    </div>
    
    <div v-if="loading" class="text-center py-8 text-blue-600 font-semibold">Loading...</div>
    <div v-else-if="error" class="text-center py-8 text-red-500 font-semibold">{{ error }}</div>
    <div v-else>
      <table class="min-w-full bg-white rounded-lg shadow overflow-hidden">
        <thead class="bg-blue-600 text-white">
          <tr>
            <th class="py-2 px-3">Id</th>
            <th class="py-2 px-3">Name</th>
            <th class="py-2 px-3">Website URL</th>
            <th class="py-2 px-3">Status</th>
            <th class="py-2 px-3">Country of Origin</th>
            <th class="py-2 px-3">Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="brand in brands" :key="brand.id" class="hover:bg-blue-50 transition">
            <td class="py-2 px-3">{{ brand.id }}</td>
            <td class="py-2 px-3">{{ brand.name }}</td>
            <td class="py-2 px-3">{{ brand.websiteUrl }}</td>
            <td class="py-2 px-3">{{ brand.isActive  }}</td>
            <td class="py-2 px-3">{{ brand.countryOfOrigin }}</td>
            <td class="py-2 px-3 flex gap-2 justify-center">
              <button class="bg-yellow-400 hover:bg-yellow-500 text-white px-2 py-1 rounded">E</button>
              <button class="bg-red-500 hover:bg-red-600 text-white px-2 py-1 rounded">D</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="brands.length === 0" class="text-center text-gray-400 py-8">No brands found.</div>
    </div>
  </div>
</template>
 
<style scoped>
</style>