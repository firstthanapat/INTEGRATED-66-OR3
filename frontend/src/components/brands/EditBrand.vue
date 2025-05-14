<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const route = useRoute();
const router = useRouter();
const brand = ref(null);
const error = ref(null);
const notFound = ref(false);
const successMessage = ref(null);
const isLoading = ref(false);

const formData = ref({
  name: '',
  websiteUrl: '',
  countryOfOrigin: '',
  isActive: true
});

const showTemporaryMessage = (message) => {
  successMessage.value = message;
  setTimeout(() => {
    successMessage.value = null;
  }, 3000);
};

const fetchBrandById = async () => {
  try {
    error.value = null;
    notFound.value = false;
    isLoading.value = true;
    const id = route.params.id;
    
    if (!id) {
      throw new Error('Brand ID not found');
    }

    const result = await fetcher.brands.getBrandById(id);
    
    if (!result) {
      throw new Error('Brand not found');
    }

    if (Object.keys(result).length === 0) {
      notFound.value = true;
    } else {
      brand.value = result;
      // นำข้อมูลเดิมใส่ในฟอร์ม
      formData.value = {
        name: result.name || '',
        websiteUrl: result.websiteUrl || '',
        countryOfOrigin: result.countryOfOrigin || '',
        isActive: result.isActive ?? true
      };
    }
  } catch (err) {
    console.error('Error fetching brand:', err);
    notFound.value = true;
    error.value = 'Failed to load brand data. Please try again.';
  } finally {
    isLoading.value = false;
  }
};

const handleSubmit = async () => {
  try {
    isLoading.value = true;
    error.value = null;
    
    await fetcher.brands.updateBrand(route.params.id, formData.value);
    
    router.push({
      path: '/sale-items/list/brands',
      query: { message: 'Brand updated successfully' }
    });
  } catch (err) {
    console.error('Error updating brand:', err);
    error.value = 'Failed to update brand. Please try again.';
  } finally {
    isLoading.value = false;
  }
};

const handleCancel = () => {
  router.push('/sale-items/list/brands');
};

onMounted(() => {
  if (route.query.message) {
    showTemporaryMessage(route.query.message);
    router.replace({ query: { ...route.query, message: undefined } });
  }
  fetchBrandById();
});
</script>

<template>
  <div class="min-h-screen bg-blue-50 p-6">
    <div class="max-w-7xl mx-auto">
      <!-- Navigation -->
      <nav class="text-sm mb-6">
        <router-link to="/sale-items/list/brands" class="text-blue-600 hover:underline">Brands</router-link>
        <span class="mx-2">&gt;</span>
        <span class="text-blue-800">Edit Brand: {{ brand?.name }}</span>
      </nav>

      <!-- Page Title -->
      <h1 class="text-2xl font-bold text-blue-800 mb-8">Edit Brand</h1>

      <!-- Error Message -->
      <div v-if="error" class="mb-6 bg-red-50 border-l-4 border-red-500 p-4">
        <div class="flex">
          <div class="flex-shrink-0">
            <svg class="h-5 w-5 text-red-400" viewBox="0 0 20 20" fill="currentColor">
              <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd" />
            </svg>
          </div>
          <div class="ml-3">
            <p class="text-sm text-red-700">{{ error }}</p>
          </div>
        </div>
      </div>

      <!-- Not Found Message -->
      <div v-if="notFound" class="fixed inset-0 flex items-center justify-center bg-white bg-opacity-70 backdrop-blur-sm z-50">
        <div class="bg-[#e9d6ce] border border-black p-8 rounded shadow-lg flex flex-col items-center">
          <div class="text-2xl text-blue-700 mb-4 text-center">
            Brand not found
          </div>
          <button
            class="text-blue-700 bg-[#bfc2c7] px-8 py-2 rounded text-xl border border-blue-700 hover:bg-blue-200"
            @click="handleCancel"
          >
            OK
          </button>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="isLoading" class="text-center text-gray-400 text-xl py-20">
        Loading...
      </div>

      <!-- Form -->
      <form v-if="!notFound && !isLoading" @submit.prevent="handleSubmit">
        <div class="bg-white p-8 rounded-xl shadow-lg border border-blue-200">
          <div class="space-y-6">
            <div>
              <label for="name" class="block text-sm font-medium text-blue-800 mb-1">
                Brand Name<span class="text-red-500">*</span>
              </label>
              <input
                type="text"
                id="name"
                v-model="formData.name"
                required
                class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                placeholder="e.g. Samsung"
              >
            </div>

            <div>
              <label for="websiteUrl" class="block text-sm font-medium text-blue-800 mb-1">Website URL</label>
              <input
                type="url"
                id="websiteUrl"
                v-model="formData.websiteUrl"
                class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                placeholder="https://example.com"
              >
            </div>

            <div>
              <label for="countryOfOrigin" class="block text-sm font-medium text-blue-800 mb-1">Country of Origin</label>
              <input
                type="text"
                id="countryOfOrigin"
                v-model="formData.countryOfOrigin"
                class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                placeholder="e.g. South Korea"
              >
            </div>

            <div class="flex items-center space-x-2">
              <input 
                type="checkbox" 
                id="isActive" 
                v-model="formData.isActive"
                class="w-4 h-4 accent-blue-600" 
              >
              <label for="isActive" class="text-sm text-blue-800">Is Active</label>
            </div>
          </div>

          <div class="flex justify-end space-x-3 mt-8">
            <button
              type="button"
              @click="handleCancel"
              class="px-5 py-2 bg-gray-300 text-gray-700 rounded-lg hover:bg-gray-400 transition"
              :disabled="isLoading"
            >
              Cancel
            </button>
            <button
              type="submit"
              class="px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
              :disabled="isLoading"
            >
              {{ isLoading ? 'Saving...' : 'Save' }}
            </button>
          </div>
        </div>
      </form>
    </div>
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
