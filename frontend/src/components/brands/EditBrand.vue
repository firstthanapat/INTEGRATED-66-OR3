<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';
import BrandForm from './BrandForm.vue';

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
      throw new Error('The brand does not exist.');
    }

    if (Object.keys(result).length === 0) {
      notFound.value = true;
    } else {
      brand.value = result;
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
    error.value = 'The brand does not exist.';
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
      path: '/brands',
      query: { message: 'The brand has been updated.' }
    });
  } catch (err) {
    console.error('Error updating brand:', err);
    error.value = 'Failed to update brand. Please try again.';
  } finally {
    isLoading.value = false;
  }
};

const handleCancel = () => {
  router.push('/brands');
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
        <router-link to="/sale-items/list" class="text-blue-600 hover:underline  Itbms-item-list">Sale Item List</router-link>
        <span class="mx-2">&gt;</span>
        <router-link to="/brands" class="text-blue-600 hover:underline">Brands</router-link>
        <span class="mx-2">&gt;</span>
        <span class="text-blue-800">Edit Brand: {{ brand?.name }}</span>
      </nav>

      <!-- Page Title -->
      <h1 class="text-2xl font-bold text-blue-800 mb-8">Edit Brand</h1>

      <!-- Not Found Message -->
      <div v-if="notFound" class="fixed inset-0 flex items-center justify-center bg-white bg-opacity-70 backdrop-blur-sm z-50">
        <div class="bg-[#e9d6ce] border border-black p-8 rounded shadow-lg flex flex-col items-center">
          <div class="text-2xl text-blue-700 mb-4 text-center itbms-message">
            The brand does not exist.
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
      <div v-if="isLoading && !notFound" class="text-center text-gray-400 text-xl py-20">
        Loading...
      </div>

      <!-- Brand Form -->
      <BrandForm
        v-if="!notFound && !isLoading"
        v-model:formData="formData"
        :isLoading="isLoading"
        :error="error"
        @submit="handleSubmit"
        @cancel="handleCancel"
      />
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
