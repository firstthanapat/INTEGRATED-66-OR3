<script setup>
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import SuccessMessage from '@/components/common/SuccessMessage.vue';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import LoadingSpinner from '@/components/common/LoadingSpinner.vue';
import DeleteConfirmationModal from '@/components/common/DeleteConfirmationModal.vue';
import ErrorModal from '@/components/common/ErrorModal.vue';
import BrandTable from '@/components/brands/BrandTable.vue';
import { useBrands } from '@/composables/useBrands.js';

const router = useRouter();
const route = useRoute();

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

const { brands, loading, error, fetchBrands, deleteBrand } = useBrands();

const selectedBrand = ref(null);
const showDeleteModal = ref(false);
const canDelete = ref(false);
const cannotDelete = ref(false);

const handleAddNew = () => {
  router.push(`/brands/add`);
};

const handleDelete = async (brand) => {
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
    error.value = 'Cannot find brand details';
  }
};

const confirmDelete = async () => {
  if (!selectedBrand.value) return;
  try {
    await deleteBrand(selectedBrand.value.id);
    brands.value = brands.value.filter(b => b.id !== selectedBrand.value.id);
    successMessage.value = 'The brand has been deleted.';
    canDelete.value = false;
  } catch (err) {
    error.value = 'An error has occurred, the brand does not exist.';
  } finally {
    showDeleteModal.value = false;
    selectedBrand.value = null;
  }
};

const cancelDelete = () => {
  canDelete.value = false;
  showDeleteModal.value = false;
  selectedBrand.value = null;
};

const closeErrorModal = () => {
  cannotDelete.value = false;
  selectedBrand.value = null;
};

onMounted(() => {
  setMessageFromQuery();
  fetchBrands();
});
</script>

<template>
  <div class="relative max-w-6xl mx-auto mt-8 bg-[#e0f7fa] p-6 rounded-lg shadow-md">
    <!-- Success Message -->
    <SuccessMessage 
      :message="successMessage" 
      @close="clearMessage"
    />

    <!-- Delete Confirmation Dialog -->
    <DeleteConfirmationModal
      :visible="showDeleteModal"
      :item-name="selectedBrand ? selectedBrand.name : ''"
      :message="`Do you want to delete ${selectedBrand?.name} brand?`"
      @confirm="confirmDelete"
      @cancel="cancelDelete"
    />

    <!-- Not Allowed Modal -->
    <ErrorModal
      :visible="cannotDelete"
      title="Not Allowed"
      :message="`Delete ${selectedBrand?.name} is not allowed. There are sale items with ${selectedBrand?.name} brand.`"
      @close="closeErrorModal"
    />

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
    <LoadingSpinner v-if="loading" />
    <ErrorDisplay v-else-if="error" :error="error" />
    <div v-else>
      <BrandTable 
        :brands="brands" 
        @delete="handleDelete"
      />
      <div v-if="brands.length === 0" class="text-center text-gray-400 py-8">No brands found.</div>
    </div>
  </div>
</template> 