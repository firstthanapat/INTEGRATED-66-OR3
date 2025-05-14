<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const loading = ref(false);
const error = ref(null);

const formData = ref({
  name: '',
  description: '',
  websiteUrl: '',
  countryOfOrigin: '',
  isActive: true
});

const handleSubmit = async () => {
  try {
    loading.value = true;
    error.value = null;
    
    await fetcher.brands.createBrand(formData.value);
    
    router.push({
      path: '/sale-items/list/brands',
      query: { message: 'Brand has been successfully created.' }
    });
  } catch (err) {
    console.error('Error creating brand:', err);
    error.value = 'Failed to create brand. Please try again.';
  } finally {
    loading.value = false;
  }
};

const handleCancel = () => {
  router.push('/sale-items/list/brands');
};
</script>

<template>
  <div class="min-h-screen bg-blue-50 p-6">
    <div class="max-w-7xl mx-auto">
      <!-- Navigation -->
      <nav class="text-sm mb-6">
        <router-link to="/sale-items/brands" class="text-blue-600 hover:underline">Brands</router-link>
        <span class="mx-2">&gt;</span>
        <span class="text-blue-800">Add New Brand</span>
      </nav>

      <!-- Page Title -->
      <h1 class="text-2xl font-bold text-blue-800 mb-8">Add New Brand</h1>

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

      <!-- Form -->
      <form @submit.prevent="handleSubmit" class="space-y-8 divide-y divide-gray-200">
        <div class="space-y-6">
          <div class="bg-white p-8 rounded-xl shadow-lg border border-blue-200">
            <div class="space-y-6">
              <div>
                <label for="name" class="block text-sm font-medium text-blue-800 mb-1">Brand Name<span class="text-red-500">*</span></label>
                <input
                  type="text"
                  id="name"
                  v-model="formData.name"
                  required
                  class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                  placeholder="e.g. Samsung"
                />
              </div>

              <div>
                <label for="description" class="block text-sm font-medium text-blue-800 mb-1">Description</label>
                <textarea
                  id="description"
                  v-model="formData.description"
                  rows="3"
                  class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                  placeholder="Enter brand description"
                ></textarea>
              </div>

              <div>
                <label for="websiteUrl" class="block text-sm font-medium text-blue-800 mb-1">Website URL</label>
                <input
                  type="url"
                  id="websiteUrl"
                  v-model="formData.websiteUrl"
                  class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                  placeholder="https://example.com"
                />
              </div>

              <div>
                <label for="countryOfOrigin" class="block text-sm font-medium text-blue-800 mb-1">Country of Origin</label>
                <input
                  type="text"
                  id="countryOfOrigin"
                  v-model="formData.countryOfOrigin"
                  class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
                  placeholder="e.g. South Korea"
                />
              </div>

              <div class="flex items-center space-x-2">
                <input
                  type="checkbox"
                  id="isActive"
                  v-model="formData.isActive"
                  class="w-4 h-4 accent-blue-600"
                />
                <label for="isActive" class="text-sm text-blue-800">Is Active</label>
              </div>
            </div>
          </div>
        </div>

        <div class="pt-5">
          <div class="flex justify-end space-x-3">
            <button
              type="button"
              @click="handleCancel"
              class="px-5 py-2 bg-gray-300 text-gray-700 rounded-lg hover:bg-gray-400 transition"
              :disabled="loading"
            >
              Cancel
            </button>
            <button
              type="submit"
              class="px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
              :disabled="loading"
            >
              {{ loading ? 'Saving...' : 'Save' }}
            </button>
          </div>
        </div>
      </form>
    </div>
  </div>
</template>


