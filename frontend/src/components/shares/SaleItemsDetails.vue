<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const route = useRoute();
const router = useRouter();
const item = ref(null);
const error = ref(null);
const notFound = ref(false);
const showDeleteConfirm = ref(false);
const successMessage = ref(null);

const showTemporaryMessage = (message) => {
  successMessage.value = message;
  setTimeout(() => {
    successMessage.value = null;
  }, 3000); // หายไปหลังจาก 3 วินาที
};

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

onMounted(() => {
  if (route.query.message) {
    showTemporaryMessage(route.query.message);
    router.replace({ query: { ...route.query, message: undefined } });
  }
  fetchItemById();
});

const formatPrice = (price) => {
  if (!price) return '-';
  return price.toLocaleString();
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

</script>

<template>
  <div class="relative">
    <!-- Delete Confirmation Dialog -->
    <div v-if="showDeleteConfirm" class="fixed inset-0 flex items-center justify-center z-[9999]">
      <!-- Overlay -->
      <div class="absolute inset-0 bg-black/50"></div>
      <!-- Modal -->
      <div class="bg-white rounded-lg shadow-lg w-[400px] p-6 relative z-10">
        <h3 class="text-lg font-medium text-center mb-4">Confirm Delete</h3>
        <p class="text-gray-600 text-center mb-3 itbms-message ">Do you want to delete this sale item?</p>
        <div class="bg-blue-50 p-3 rounded-md mb-6">
          <p class="text-blue-800 font-medium text-center">{{ item?.brandName }} - {{ item?.model }}</p>
        </div>
        <div class="flex justify-center gap-4">
            <button @click="confirmDelete"
            class="px-6 py-2 bg-red-500 text-white rounded-md hover:bg-red-600 transition-colors itbms-confirm-button">
            Delete
          </button>
          <button @click="cancelDelete" 
            class="px-6 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 transition-colors itbms-cancel-button">
            Cancel
          </button>
        </div>
      </div>
    </div>

    <div class="container mx-auto px-4">
      <!-- Success Message -->
      <div v-if="successMessage" class="fixed top-4 right-4 z-50 animate-fade-in-down">
        <div class="bg-white rounded-lg shadow-lg border-l-4 border-blue-500 p-4 flex items-center">
          <div class="flex-shrink-0">
            <svg class="h-6 w-6 text-blue-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"></path>
            </svg>
          </div>
          <div class="ml-3">
            <p class="text-sm font-medium text-gray-900 itbms-message ">{{ successMessage }}</p>
          </div>
          <div class="ml-auto pl-3">
            <div class="-mx-1.5 -my-1.5">
              <button @click="successMessage = null" class="inline-flex rounded-md p-1.5 text-gray-400 hover:text-gray-500 focus:outline-none">
                <span class="sr-only">ปิด</span>
                <svg class="h-5 w-5" viewBox="0 0 20 20" fill="currentColor">
                  <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
                </svg>
              </button>
            </div>
          </div>
        </div>
      </div>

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

      <nav v-if="!notFound" class="text-sm py-4">
        <router-link to="/sale-items" class="text-blue-600 itbms-home-button">Home</router-link>
        <span class="mx-2">></span>
        <span>{{ item?.brandName }} {{ item?.model }} {{ item?.ramGb }}/{{ item?.storageGb }}GB {{ item?.color }}</span>
      </nav>

      <div v-if="error" class="itbms-message  text-center text-red-500 text-xl py-20">
        {{ error }}
      </div>

      <div v-if="!notFound && !item && !error" class="text-center text-gray-400 text-xl py-20">
        loading...
      </div>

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
              <button class="inline-flex items-center px-4 py-2.5 text-sm font-medium rounded-lg text-white bg-blue-600 hover:bg-blue-700 shadow-md hover:shadow-lg transition-all duration-200 itbms-ed-button">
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
