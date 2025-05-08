<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();

const brands = ref([]);
const loading = ref(false);
const error = ref(null);

const form = ref({
  brand: '',
  model: '',
  price: '',
  description: '',
  ramGb: '',
  screenSizeInch: '',
  storageGb: '',
  color: '',
  quantity: 1,
});

const isFormValid = computed(() => {
  return form.value.brand && 
         form.value.model && 
         form.value.price && 
         form.value.description && 
         form.value.quantity > 0;
});

const fetchBrands = async () => {
  try {
    loading.value = true;
    error.value = null;
    const data = await fetcher.saleitems.getBrands();
    brands.value = data.sort((a, b) =>
      a.name.localeCompare(b.name, undefined, { sensitivity: 'base' })
    );
  } catch (err) {
    error.value = 'Failed to load brands';
    console.error('Error loading brands:', err);
  } finally {
    loading.value = false;
  }
};

const goToSaleItems = () => {
  router.push('/sale-items');
};

const handleSave = async () => {
  if (!isFormValid.value) return;

  try {
    loading.value = true;
    error.value = null;

    const trimmedData = {
      model: form.value.model?.trim(),
      description: form.value.description?.trim(),
      color: form.value.color?.trim(),
      price: parseInt(form.value.price),
      ramGb: form.value.ramGb ? parseInt(form.value.ramGb) : null,
      screenSizeInch: form.value.screenSizeInch ? parseFloat(form.value.screenSizeInch) : null,
      storageGb: form.value.storageGb ? parseInt(form.value.storageGb) : null,
      quantity: parseInt(form.value.quantity),
      brand: {
        id: parseInt(form.value.brand)
      }
    };

    await fetcher.saleitems.addSaleItem(trimmedData);
    router.push({name: 'sale-items',query: {message: 'Sale item added successfully!'}});
  } catch (err) {
    error.value = 'Error adding sale item';
    console.error('Error adding sale item:', err);
  } finally {
    loading.value = false;
  }
};

onMounted(fetchBrands);
</script>


<template>
  <div class="max-w-5xl mx-auto p-6">
    <!-- Logo -->
    <div class="text-center text-3xl font-bold text-black-600 mb-6">ITB MShop</div>

    <!-- Breadcrumb -->
    <div class="flex items-center space-x-2 text-gray-700 mb-4">
      <button class="itbms-home-button text-blue-500 underline" @click="goToSaleItems">Home</button>
      <span>&gt;</span>
      <span>New Sale Item</span>
    </div>

    <div v-if="error" class="text-red-500 text-center mb-4">{{ error }}</div>

    <div class="grid grid-cols-3 gap-6">
      <!-- Main image area -->
      <div class="col-span-1 flex flex-col items-center">
        <div class="w-full aspect-square bg-gray-200 flex items-center justify-center text-gray-500">
          <span>No Picture</span>
        </div>
        <div class="flex justify-between mt-4 w-full space-x-2">
          <div v-for="n in 4" :key="n" class="flex-1 aspect-square bg-gray-100 flex items-center justify-center text-xs text-gray-500">
            No Picture
          </div>
        </div>
      </div>

      <!-- Form -->
      <form class="col-span-2 grid grid-cols-2 gap-4" @submit.prevent="handleSave">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1" for="brand">Brand <span class="text-red-500">*</span></label>
          <select 
            class="itbms-brand w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 disabled:bg-gray-100 disabled:cursor-not-allowed" 
            v-model="form.brand" 
            required
            :disabled="loading"
          >
            <option value="">Select</option>
            <option v-for="brand in brands" :key="brand.id" :value="brand.id">
              {{ brand.name }}
            </option>
          </select>
          <div v-if="loading" class="mt-1 text-sm text-gray-500">Loading brands...</div>
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1" for="model">Model <span class="text-red-500">*</span></label>
          <input 
            class="itbms-model w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
            v-model="form.model" 
            type="text" 
            required 
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1" for="price">Price (Baht) <span class="text-red-500">*</span></label>
          <input 
            class="itbms-price w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
            v-model="form.price" 
            type="number" 
            min="0"
            required 
          />
        </div>

        <div class="col-span-2">
          <label class="block text-sm font-medium text-gray-700 mb-1" for="description">Description <span class="text-red-500">*</span></label>
          <textarea 
            class="itbms-description w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 resize-none" 
            v-model="form.description" 
            rows="3" 
            required
          ></textarea>
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1" for="ramGb">Ram (GB)</label>
          <input 
            class="itbms-ramGb w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
            v-model="form.ramGb" 
            type="number" 
            min="0"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1" for="screenSizeInch">Screen Size (Inches)</label>
          <input 
            class="itbms-screenSizeInch w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
            v-model="form.screenSizeInch" 
            type="number" 
            step="0.1" 
            min="0"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1" for="storageGb">Storage (GB)</label>
          <input 
            class="itbms-storageGb w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
            v-model="form.storageGb" 
            type="number" 
            min="0"
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1" for="color">Color</label>
          <input 
            class="itbms-color w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
            v-model="form.color" 
            type="text" 
          />
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1" for="quantity">Quantity <span class="text-red-500">*</span></label>
          <input 
            class="itbms-quantity w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
            v-model="form.quantity" 
            type="number" 
            min="1"
            required 
          />
        </div>

        <!-- Buttons -->
        <div class="col-span-2 flex justify-end space-x-4 mt-4">
          <button 
            class="itbms-save-button px-6 py-2 rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 transition-colors"
            type="submit" 
            :disabled="!isFormValid"
            :class="[isFormValid 
              ? 'bg-blue-600 text-white hover:bg-blue-700 focus:ring-blue-500' 
              : 'bg-blue-300 text-white cursor-not-allowed']"
          >
            Save
          </button>
          <button 
            class="itbms-cancel-button px-6 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition-colors" 
            type="button" 
            @click="goToSaleItems"
          >
            Cancel
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

