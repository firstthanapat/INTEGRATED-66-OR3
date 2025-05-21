<script setup>
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const route = useRoute();
const brands = ref([]);
const loading = ref(false);
const error = ref(null);
const successMessage = ref(null);
const errorMessage = ref(null);
const selectedBrand = ref(null);
const showDeleteModal = ref(false);
const checkDelete = ref(false);
const canDelete = ref(false);
const cannotDelete = ref(false);

const showTemporaryMessage = (message) => {
  successMessage.value = message;
  setTimeout(() => {
    successMessage.value = null;
  }, 3000);
};

const showTemporaryError = (message) => {
  errorMessage.value = message;
  setTimeout(() => {
    errorMessage.value = null;
  }, 4000);
  
};

const fetchBrands = async () => {
  try {
    loading.value = true;
    error.value = null;
    brands.value = await fetcher.brands.getBrands();
  } catch (err) {
    error.value = 'Failed to load brands';
    console.error('Error loading brands:', err);
  } finally {
    loading.value = false;
  }
};

const handleAddNew = () => {
  router.push(`/brands/add`);
};

const handleEdit = (id) => {
  router.push(`/brands/${id}/edit`);
};

const handeDelete = async (brand) => {
  selectedBrand.value = brand;
  try {
    const brandDetails = await fetcher.brands.getBrandById(brand.id);
    if (brandDetails.noOfSaleItems > 0) {
      cannotDelete.value = true;
    } else {
      canDelete.value = true;
      showDeleteModal.value = true;
    }
  } catch (err) {
    showTemporaryError('can not find branddetail');
  }
};

const confirmDelete = async () => {
  if (!selectedBrand.value) return;
  try {
    await fetcher.brands.delete(selectedBrand.value.id);
    brands.value = brands.value.filter(b => b.id !== selectedBrand.value.id);
    showTemporaryMessage('The brand has been deleted.');
    canDelete.value = false;
  } catch (err) {
    showTemporaryError('An error has occurred, the brand does not exist.');
  } finally {
    showDeleteModal.value = false;
    selectedBrand.value = null;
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
  <div class="relative max-w-6xl mx-auto mt-8 bg-[#e0f7fa] p-6 rounded-lg shadow-md">
    
   
    <div v-if="canDelete === true" class="fixed inset-0 z-50 flex items-center justify-center">
      <div class="absolute inset-0 bg-black/20 backdrop-blur-sm z-0"></div>
      <div class="relative z-10 bg-white p-6 rounded-lg shadow-lg w-[400px] text-center">
        <h3 class="text-lg font-bold text-gray-800 mb-2">Confirm Delete</h3>
        <!-- <p class="text-gray-700 mb-4 itbms-message">Are you sure you want to delete this brand?</p> -->
        <div class="bg-blue-50 text-blue-700 font-medium py-2 px-4 rounded mb-4 ">
         <p class="itbms-message text-gray-700 mb-4 ">Do you want to delete <strong>{{ selectedBrand?.name }}</strong> brand?</p>
        </div>
        <div class="flex justify-center gap-4">
          <button @click="confirmDelete"
                  class="bg-red-600 hover:bg-red-700 text-white font-medium py-2 px-4 rounded itbms-confirm-button">
            Delete
          </button>
          <button @click="canDelete = false"
                  class="bg-gray-300 hover:bg-gray-400 text-gray-800 font-medium py-2 px-4 rounded itbms-cancel-button">
            Cancel
          </button>
        </div>
      </div>
    </div>

    <!-- Not Allowed Modal -->
<div v-if="cannotDelete === true" class="fixed inset-0 z-50 flex items-center justify-center">
  <div class="absolute inset-0 bg-black/20 backdrop-blur-sm z-0"></div>
  <div class="relative z-10 bg-white p-6 rounded-lg shadow-lg w-[400px] text-center">
    <div class="flex flex-col items-center mb-4">
      <div class="bg-red-100 rounded-full p-3 mb-2">
        <svg class="h-8 w-8 text-red-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01M21 12c0 4.97-4.03 9-9 9s-9-4.03-9-9 4.03-9 9-9 9 4.03 9 9z" />
        </svg>
      </div>
      <h3 class="text-xl font-bold text-gray-800 mb-2">Not Allowed</h3>
      <p class="itbms-message text-gray-600 mb-4">Delete {{selectedBrand.name}} is not allowed. There are sale items with {{selectedBrand.name}} brand.</p>
    </div>
    <button @click="cannotDelete = false" class="itbms-cancel-button bg-gray-300 hover:bg-gray-400 text-gray-800 font-medium py-2 px-4 rounded">
      Cancel
    </button>
  </div>
</div>

    
    <div v-if="successMessage" class="fixed top-4 right-4 z-50 animate-fade-in-down">
      <div class="bg-white rounded-lg shadow-lg border-l-4 border-blue-500 p-4 flex items-center">
        <svg class="h-6 w-6 text-blue-500 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
        </svg>
        <p class="text-sm font-medium text-gray-900  itbms-message">{{ successMessage }}</p>
        <button @click="successMessage = null" class="ml-auto text-gray-400 hover:text-gray-600">
          <svg class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
          </svg>
        </button>
      </div>
    </div>

    
    <div v-if="errorMessage" class="fixed top-4 right-4 z-50 animate-fade-in-down">
      <div class="bg-white rounded-lg shadow-lg border-l-4 border-red-500 p-4 flex items-center">
        <svg class="h-6 w-6 text-red-500 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
        </svg>
        <p class="text-sm font-medium text-gray-900 itbms-message">{{ errorMessage }}</p>
        <button @click="errorMessage = null" class="ml-auto text-gray-400 hover:text-gray-600">
          <svg class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
          </svg>
        </button>
      </div>
    </div>

    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
      <p class="text-xl font-bold text-black">
        <router-link to="/sale-items/list" class="text-blue-700 hover:underline itbms-list-button">Sale Items List</router-link> &gt; Brand Management
      </p>
      <button
        @click="handleAddNew"
        class="bg-blue-600 text-white px-4 py-2 rounded shadow hover:bg-blue-700 transition itbms-add-button"
      >
        Add Brand
      </button>
    </div>

    <!-- Loading/Error/Table -->
    <div v-if="loading" class="text-center py-8 text-blue-600 font-semibold">Loading...</div>
    <div v-else-if="error" class="text-center py-8 text-red-500 font-semibold">{{ error }}</div>
    <div v-else>
      <table class="min-w-full bg-white rounded-lg shadow overflow-hidden">
        <thead class="bg-blue-600 text-white">
          <tr>
            <th class="py-2 px-3">ID</th>
            <th class="py-2 px-3">Name</th>
            <th class="py-2 px-3">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="brand in brands" :key="brand.id" class="hover:bg-blue-50 transition text-black itbms-row">
            <td class="py-2 px-3 text-center itbms-id">{{ brand.id }}</td>
            <td class="py-2 px-3 text-center itbms-name">{{ brand.name }}</td>
            <td class="py-2 px-3 flex gap-2 justify-center">
              <button 
                @click="handleEdit(brand.id)"
                class="itbms-edit-button inline-flex items-center px-4 py-2 text-sm font-medium rounded-md text-white bg-blue-500 hover:bg-blue-600 shadow-md transition-all duration-200 ">
                Edit
              </button>
              <button 
                @click="handeDelete(brand)"
                class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md text-white bg-red-500 hover:bg-red-600 shadow-md transition-all duration-200 itbms-delete-button">
                Delete
              </button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="brands.length === 0" class="text-center text-gray-400 py-8">No brands found.</div>
    </div>
  </div>
</template>

<style scoped>
@keyframes fade-in-down {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.animate-fade-in-down {
  animation: fade-in-down 0.3s ease-out;
}
</style>
