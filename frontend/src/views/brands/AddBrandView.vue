<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import BrandForm from '@/components/brands/BrandForm.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';
import { useBrands } from '@/composables/useBrands.js';

const router = useRouter();
const { loading, error, createBrand } = useBrands();

const formData = ref({
  name: '',
  websiteUrl: '',
  countryOfOrigin: '',
  isActive: true
});

const handleSubmit = async () => {
  try {
    await createBrand(formData.value);
    
    router.push({
      path: '/brands',
      query: { message: 'The brand has been added.' }
    });
  } catch (err) {
    console.error('Error creating brand:', err);
  }
};

const handleCancel = () => {
  router.push('/brands');
};

const breadcrumbItems = [
  { text: 'Sale Item List', route: '/sale-items/list' },
  { text: 'Brands', route: '/brands' },
  { text: 'Add New Brand' }
];
</script>

<template>
  <div class="min-h-screen bg-blue-50 p-6">
    <div class="max-w-7xl mx-auto">
      <!-- Breadcrumb -->
      <BreadcrumbNavigation :items="breadcrumbItems" />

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