<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import BrandForm from '@/components/brands/BrandForm.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';
import NotFoundModal from '@/components/common/NotFoundModal.vue';
import LoadingSpinner from '@/components/common/LoadingSpinner.vue';
import SuccessMessage from '@/components/common/SuccessMessage.vue';
import { useBrands } from '@/composables/useBrands.js';

const route = useRoute();
const router = useRouter();

// ย้าย logic ของ useMessage กลับมา
const successMessage = ref('');

const setMessage = (msg) => {
  successMessage.value = msg;
};

const clearMessage = () => {
  successMessage.value = '';
};

const setMessageFromQuery = () => {
  if (route.query.message) {
    successMessage.value = route.query.message;
    // ลบ message จาก query เพื่อไม่ให้แสดงซ้ำ
    router.replace({ query: { ...route.query, message: undefined } });
  }
};

const { loading, error, fetchBrandById, updateBrand } = useBrands();

const brand = ref(null);
const notFound = ref(false);

const formData = ref({
  name: '',
  websiteUrl: '',
  countryOfOrigin: '',
  isActive: true
});

const fetchBrand = async () => {
  try {
    notFound.value = false;
    const id = route.params.id;
    
    if (!id) {
      throw new Error('Brand ID not found');
    }

    const result = await fetchBrandById(id);
    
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
  }
};

const handleSubmit = async () => {
  try {
    await updateBrand(route.params.id, formData.value);
    
    router.push({
      path: '/brands',
      query: { message: 'The brand has been updated.' }
    });
  } catch (err) {
    console.error('Error updating brand:', err);
  }
};

const handleCancel = () => {
  router.push('/brands');
};

const closeNotFoundModal = () => {
  handleCancel();
};

const breadcrumbItems = computed(() => [
  { text: 'Sale Item List', route: '/sale-items/list' },
  { text: 'Brands', route: '/brands' },
  { text: `Edit Brand: ${brand.value?.name || ''}` }
]);

onMounted(() => {
  setMessageFromQuery();
  fetchBrand();
});
</script>

<template>
  <div class="min-h-screen bg-blue-50 p-6">
    <div class="max-w-7xl mx-auto">
      <!-- Success Message -->
      <SuccessMessage 
        :message="successMessage" 
        @close="clearMessage"
      />

      <!-- Not Found Modal -->
      <NotFoundModal
        :visible="notFound"
        message="The brand does not exist."
        @close="closeNotFoundModal"
      />

      <!-- Breadcrumb -->
      <BreadcrumbNavigation :items="breadcrumbItems" />

      <!-- Page Title -->
      <h1 class="text-2xl font-bold text-blue-800 mb-8">Edit Brand</h1>

      <!-- Loading State -->
      <LoadingSpinner v-if="loading && !notFound" />

      <!-- Brand Form -->
      <BrandForm
        v-if="!notFound && !loading"
        v-model:formData="formData"
        :isLoading="loading"
        :error="error"
        @submit="handleSubmit"
        @cancel="handleCancel"
      />
    </div>
  </div>
</template> 