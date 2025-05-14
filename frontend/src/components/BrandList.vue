<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';
import BrandForm from '@/components/BrandForm.vue';

const router = useRouter();
const brands = ref([]);
const loading = ref(false);
const error = ref(null);
const showForm = ref(false);

const fetchBrands = async () => {
  try {
    loading.value = true;
    error.value = null;
    brands.value = await fetcher.brands.getBrandsAll();
  } catch (err) {
    error.value = 'Failed to load brands';
    console.error('Error loading brands:', err);
  } finally {
    loading.value = false;
  }
};

const addBrand = async (data) => {
  try {
    await fetcher.brands.createBrand(data);
    showForm.value = false;
    await fetchBrands();
  } catch (err) {
    console.error('Failed to create brand:', err);
    alert('Failed to create brand');
  }
};

onMounted(() => {
  fetchBrands();
});
</script>

<template>
  <div class="max-w-6xl mx-auto mt-8">
    <div class="flex items-center justify-between mb-6">
      <p class="text-xl font-bold text-gray-800">
        <router-link to="/sale-items/list" class="text-blue-600 hover:underline">Home</router-link>&gt;Brand Management
      </p>
      <button
        @click="showForm = true"
        class="bg-blue-600 text-white px-4 py-2 rounded shadow hover:bg-blue-700 transition"
      >
        Add Brand
      </button>
    </div>

    <div v-if="loading" class="text-center py-8 text-blue-600 font-semibold">Loading...</div>
    <div v-else-if="error" class="text-center py-8 text-red-500 font-semibold">{{ error }}</div>
    <div v-else>
      <table class="min-w-full bg-white rounded-lg shadow overflow-hidden">
        <thead class="bg-blue-600 text-white">
          <tr>
            <th class="py-2 px-3">Name</th>
            <th class="py-2 px-3">Website URL</th>
            <th class="py-2 px-3">Status</th>
            <th class="py-2 px-3">Country of Origin</th>
            <th class="py-2 px-3">CreateOn</th>
            <th class="py-2 px-3">UpdateOn</th>
            <th class="py-2 px-3">Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="brand in brands" :key="brand.id" class="hover:bg-blue-50 transition">
            <td class="py-2 px-3">{{ brand.name }}</td>
            <td class="py-2 px-3">{{ brand.websiteUrl }}</td>
            <td class="py-2 px-3">{{ brand.isActive ? 'Active' : 'Inactive' }}</td>
            <td class="py-2 px-3">{{ brand.countryOfOrigin }}</td>
            <td class="py-2 px-3">{{ brand.createdOn }}</td>
            <td class="py-2 px-3">{{ brand.updatedOn }}</td>
            <td class="py-2 px-3 flex gap-2 justify-center">
              <button class="bg-yellow-400 hover:bg-yellow-500 text-white px-2 py-1 rounded">E</button>
              <button class="bg-red-500 hover:bg-red-600 text-white px-2 py-1 rounded">D</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="brands.length === 0" class="text-center text-gray-400 py-8">No brands found.</div>
    </div>

    <!-- Add Brand Modal -->
    <BrandForm v-if="showForm" @submit="addBrand" @cancel="showForm = false" />
  </div>
</template>
