<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';
import SuccessMessage from '@/components/common/SuccessMessage.vue';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import DeleteConfirmationModal from '@/components/common/DeleteConfirmationModal.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';
import { formatPrice } from '@/utils/format.js';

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

const item = ref(null);
const error = ref(null);
const notFound = ref(false);
const showDeleteConfirm = ref(false);

const fetchItemById = async () => {
  try {
    error.value = null;
    notFound.value = false;
    const id = route.params.id;
    
    if (!id) {
      throw new Error('No item ID provided');
    }

    const result = await fetcher.saleitems.getSaleItemById(id);
    
    if (!result) {
      throw new Error('Item not found');
    }

    if (Object.keys(result).length === 0) {
      notFound.value = true;
    } else {
      item.value = result;
    }
  } catch (err) {
    console.error('Error fetching item:', err);
    notFound.value = true;
    error.value = 'Failed to load item details. Please try again.';
  }
};

const handleClose = () => {
  router.push('/sale-items');
};

// handle delete
const deleteItem = async () => {
  showDeleteConfirm.value = true;
};

const confirmDelete = async () => {
  try {
    const response = await fetcher.saleitems.deleteSaleItem(route.params.id);
    if (response && response.success) {
      showDeleteConfirm.value = false;
      router.push({
        path: '/sale-items',
        query: { message: 'The sale item has been deleted.' }
      });
    } else {
      throw new Error('Delete operation failed');
    }
  } catch (err) {
    console.error('fail to delete:', err);
    if (err.message.includes('404') || err.message.includes('not found')) {
      error.value = 'The requested sale item does not exist.';
      notFound.value = true;
    } else {
      error.value = 'Failed to delete item. Please try again.';
    }
    showDeleteConfirm.value = false;
  }
};

const cancelDelete = () => {
  showDeleteConfirm.value = false;
};

onMounted(() => {
  setMessageFromQuery();
  fetchItemById();
});

const breadcrumbItems = computed(() => [
  { text: 'Home', route: '/sale-items' },
  { text: `${item.value?.brandName} ${item.value?.model} ${item.value?.ramGb}/${item.value?.storageGb}GB ${item.value?.color}` }
]);
</script>

<template>
  <div class="relative">
    <!-- Success Message -->
    <SuccessMessage 
      :message="successMessage" 
      @close="clearMessage"
    />

    <!-- Delete Confirmation Dialog -->
    <DeleteConfirmationModal
      :visible="showDeleteConfirm"
      :item-name="item ? `${item.brandName} - ${item.model}` : ''"
      @confirm="confirmDelete"
      @cancel="cancelDelete"
    />

    <div class="container mx-auto px-4">
      <div v-if="notFound" class="fixed inset-0 flex items-center justify-center bg-white bg-opacity-70 backdrop-blur-sm z-50">
        <div class="bg-[#e9d6ce] border border-black p-8 rounded shadow-lg flex flex-col items-center">
          <div class="itbms-message text-2xl text-blue-700 mb-4 text-center">
            The requested sale item does not exist.
          </div>
          <button
            class="itbms-button text-blue-700 bg-[#bfc2c7] px-8 py-2 rounded text-xl border border-blue-700 hover:bg-blue-200"
            @click="handleClose"
          >
            ok
          </button>
        </div>
      </div>

      <!-- Breadcrumb -->
      <BreadcrumbNavigation v-if="!notFound" :items="breadcrumbItems" />

      <!-- Error -->
      <ErrorDisplay v-if="error" :error="error" />

      <!-- Loading -->
      <div v-if="!notFound && !item && !error" class="text-center text-gray-400 text-xl py-20">
        loading...
      </div>

      <!-- Content -->
      <div v-if="!notFound && item" class="grid grid-cols-1 md:grid-cols-2 gap-8">
        <!-- Left: Image -->
        <div class="itbms-row">
          <img src="/images/iphone15promax.png" :alt="item.model" class="w-full object-contain" />
          <div class="flex justify-center gap-4 mt-4">
            <img v-for="i in 4" :key="i" src="/images/iphone15promax.png" class="w-20 h-20 object-contain cursor-pointer" />
          </div>
        </div>

        <div class="itbms-row space-y-4">
          <div>
            <span class="font-semibold">Brand : </span>
            <span class="itbms-brand">{{ item.brandName || '-' }}</span>
          </div>

          <div>
            <span class="font-semibold">Model : </span>
            <span class="itbms-model">{{ item.model || '-' }}</span>
          </div>

          <div>
            <span class="font-semibold">Price : </span>
            <span class="itbms-price">{{ formatPrice(item.price) }}</span>
            <span class="itbms-price-unit"> Baht</span>
          </div>

          <div>
            <span class="font-semibold">Description : </span>
            <span class="itbms-description">{{ item.description || '-' }}</span>
          </div>

          <div>
            <span class="font-semibold">Ram : </span>
            <span class="itbms-ramGb">{{ item.ramGb ?? '-' }}</span>
            <span v-if="item.ramGb" class="itbms-ramGb-unit"> GB</span>
          </div>

          <div>
            <span class="font-semibold">Screen Size : </span>
            <span class="itbms-screenSizeInch">{{ item.screenSizeInch ?? '-' }}</span>
            <span v-if="item.screenSizeInch" class="itbms-screenSizeInch-unit"> Inches</span>
          </div>

          <div>
            <span class="font-semibold">Storage : </span>
            <span class="itbms-storageGb">{{ item.storageGb ?? '-' }}</span>
            <span v-if="item.storageGb" class="itbms-storageGb-unit"> GB</span>
          </div>

          <div>
            <span class="font-semibold">Color : </span>
            <span class="itbms-color">{{ item.color || '-' }}</span>
          </div>

          <div>
            <span class="font-semibold">Available quantity : </span>
            <span class="itbms-quantity">{{ item.quantity ?? '-' }}</span>
            <span v-if="item.quantity" class="itbms-quantity-unit"> units</span>
          </div>

          <div class="flex gap-4 pt-4">
            <router-link :to="`/sale-items/${item.id}/edit`">
              <button class="inline-flex items-center px-4 py-2.5 text-sm font-medium rounded-lg text-white bg-blue-600 hover:bg-blue-700 shadow-md hover:shadow-lg transition-all duration-200 itbms-edit-button">
                <svg class="h-4 w-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                </svg>
                Edit
              </button>
            </router-link>
            <button @click="deleteItem" 
              class="inline-flex items-center px-4 py-2.5 text-sm font-medium rounded-lg text-white bg-red-600 hover:bg-red-700 shadow-md hover:shadow-lg transition-all duration-200 itbms-delete-button">
              <svg class="h-4 w-4 mr-1.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
              </svg>
              Delete
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template> 