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
  <div>
    <div class="container mx-auto px-4">
      <!-- Success Message -->
      <div v-if="successMessage" class="mb-4 p-4 bg-green-100 border border-green-400 text-green-700 rounded itbms-message">
        {{ successMessage }}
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

      <!-- Delete Confirmation Dialog -->
      <div v-if="showDeleteConfirm" 
       class="fixed top-1/4 left-1/2 transform -translate-x-1/2 bg-[#e9d6ce] border border-black p-8 rounded shadow-lg z-50">
    <h2 class="text-lg font-semibold mb-4 text-center itbms-message">Do you want to delete this sale item?</h2>
    <div class="flex justify-center gap-4">
      <button @click="confirmDelete" class="bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded itbms-confirm-button">Confirm</button>
      <button @click="cancelDelete" class="bg-red-500 hover:bg-red-600 text-white px-4 py-2 rounded itbms-cancel-button">Cancel</button>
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
          <img :src="'/images/iphone15promax.png'" :alt="item.model" class="w-full object-contain" />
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
              <button class="itbms-edit-button bg-blue-500 text-white px-4 py-2 rounded hover:bg-blue-600">
                Edit
              </button>
            </router-link>
            <button @click="deleteItem" class="itbms-delete-button bg-red-500 text-white px-4 py-2 rounded hover:bg-red-600">
              Delete
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>
