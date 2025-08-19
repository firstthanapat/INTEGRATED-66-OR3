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
const selectedImageIndex = ref(0);

const fetchItemById = async () => {
  try {
    error.value = null;
    notFound.value = false;
    const id = route.params.id;
    
    if (!id) {
      throw new Error('No item ID provided');
    }

    const result = await fetcher.saleitems.getSaleItemByIdV2(id);
    
    if (!result) {
      throw new Error('Item not found');
    }

    if (Object.keys(result).length === 0) {
      notFound.value = true;
    } else {
      const addCacheBust = (url) => {
        if (!url) return url;
        const sep = url.includes('?') ? '&' : '?';
        return `${url}${sep}v=${Date.now()}`;
      };

      // cache-bust image urls so UI reflects the latest after re-order/overwrite
      item.value = {
        ...result,
        saleItemImages: (result.saleItemImages || []).map(img => ({
          ...img,
          imageUrl: addCacheBust(img.imageUrl)
        }))
      };
      
      // Reset selected image index if it's out of bounds
      if (result.saleItemImages && result.saleItemImages.length > 0) {
        if (selectedImageIndex.value >= result.saleItemImages.length) {
          selectedImageIndex.value = 0;
        }
      }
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
        const response = await fetcher.saleitems.deleteSaleItemV2(route.params.id);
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

// Image handling functions
const selectMainImage = (index) => {
  selectedImageIndex.value = index;
};

const handleImageError = (event) => {
  // Replace broken image with placeholder
  event.target.style.display = 'none';
  const parent = event.target.parentElement;
  if (parent) {
    parent.innerHTML = `
      <div class="text-gray-400 text-center">
        <svg class="w-8 h-8 mx-auto mb-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
        </svg>
        <p class="text-xs">Image Error</p>
      </div>
    `;
  }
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
          <!-- Main Image -->
          <div class="w-full aspect-square bg-gray-100 flex items-center justify-center border border-gray-200 rounded">
            <img 
              v-if="item.saleItemImages && item.saleItemImages.length > 0 && selectedImageIndex < item.saleItemImages.length" 
              :src="item.saleItemImages[selectedImageIndex].imageUrl" 
              :alt="item.model" 
              class="w-full h-full object-cover rounded"
              @error="handleImageError"
            />
            <div v-else class="text-gray-500 text-center">
              <svg class="w-16 h-16 mx-auto mb-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
              </svg>
              <p>No Image Available</p>
            </div>
          </div>
          
          <!-- Thumbnails -->
          <div class="flex justify-center gap-4 mt-4">
            <div 
              v-for="(image, index) in item.saleItemImages" 
              :key="index"
              :class="[
                'w-20 h-20 bg-gray-100 flex items-center justify-center border rounded cursor-pointer transition-colors',
                selectedImageIndex === index 
                  ? 'border-blue-500 ring-2 ring-blue-200' 
                  : 'border-gray-200 hover:border-blue-300'
              ]"
              @click="selectMainImage(index)"
            >
              <img 
                :src="image.imageUrl" 
                :alt="`${item.model} - Image ${index + 1}`"
                class="w-full h-full object-cover rounded"
                @error="handleImageError"
              />
            </div>
            <!-- Empty thumbnails for remaining slots -->
            <div 
              v-for="i in Math.max(0, 4 - (item.saleItemImages ? item.saleItemImages.length : 0))" 
              :key="`empty-${i}`"
              class="w-20 h-20 bg-gray-100 flex items-center justify-center border border-gray-200 rounded"
            >
              <div class="text-gray-400 text-xs">No Image</div>
            </div>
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