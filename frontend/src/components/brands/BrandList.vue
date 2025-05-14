<script setup>
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import BrandForm from '@/components/brands/BrandForm.vue';

const router = useRouter();
const route = useRoute();
const brands = ref([]);
const loading = ref(false);
const error = ref(null);
const showForm = ref(false);
const successMessage = ref(null);

const showTemporaryMessage = (message) => {
  successMessage.value = message;
  setTimeout(() => {
    successMessage.value = null;
  }, 3000);
};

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
    showTemporaryMessage('Brand has been successfully added.');
  } catch (err) {
    console.error('Failed to create brand:', err);
    error.value = 'Failed to create brand';
  }
};

onMounted(() => {
  if (route.query.message) {
    showTemporaryMessage(route.query.message);
    router.replace({ query: {} });
  }
  fetchBrands();
});
</script>

<template>
  <div class="max-w-6xl mx-auto mt-8">
    <!-- Success Message -->
    <div v-if="successMessage" class="fixed top-4 right-4 z-50 animate-fade-in-down">
      <div class="bg-white rounded-lg shadow-lg border-l-4 border-blue-500 p-4 flex items-center">
        <div class="flex-shrink-0">
          <svg class="h-6 w-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
          </svg>
        </div>
        <div class="ml-3">
          <p class="text-sm font-medium text-gray-900">{{ successMessage }}</p>
        </div>
        <div class="ml-auto pl-3">
          <div class="-mx-1.5 -my-1.5">
            <button @click="successMessage = null" class="inline-flex rounded-md p-1.5 text-gray-400 hover:text-gray-500 focus:outline-none">
              <span class="sr-only">ปิด</span>
              <svg class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="flex items-center justify-between mb-6">
      <p class="text-xl font-bold text-gray-800">
        <router-link to="/sale-items/list" class="text-blue-600 hover:underline">Sale Items List</router-link>&gt;Brand Management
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
              <button class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md text-white bg-blue-500 hover:bg-blue-600 shadow-md hover:shadow-lg transition-all duration-200">
                <svg class="h-4 w-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                </svg>
                Edit
              </button>
              <button class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md text-white bg-red-500 hover:bg-red-600 shadow-md hover:shadow-lg transition-all duration-200">
                <svg class="h-4 w-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                </svg>
                Delete
              </button>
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

<style scoped>
@keyframes fade-in-down {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.animate-fade-in-down {
  animation: fade-in-down 0.2s ease-out;
}
</style>
