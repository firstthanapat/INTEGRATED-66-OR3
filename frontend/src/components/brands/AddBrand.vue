<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';
import BrandForm from './BrandForm.vue';

const router = useRouter();
const loading = ref(false);
const error = ref(null);

const formData = ref({
  name: '',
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
      query: { message: 'The brand has been added.' }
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
        <router-link to="/sale-items/list" class="text-blue-600 hover:underline  Itbms-item-list">Sale Item List</router-link>
        <span class="mx-2">&gt;</span>
        <router-link to="/sale-items/list/brands" class="text-blue-600 hover:underline  itbms-manage-brand">Brands</router-link>
        <span class="mx-2">&gt;</span>
        <span class="text-blue-800">Add New Brand</span>
      </nav>

      <!-- Page Title -->
      <h1 class="text-2xl font-bold text-blue-800 mb-8">Add New Brand</h1>

      <!-- Brand Form -->
      <BrandForm
        v-model:formData="formData"
        :isLoading="loading"
        :error="error"
        @submit="handleSubmit"
        @cancel="handleCancel"
      />
    </div>
  </div>
</template>


