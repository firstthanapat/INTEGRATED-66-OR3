<script setup>
import { ref, onMounted, computed} from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import LoadingSpinner from '@/components/common/LoadingSpinner.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';
import ImageUploader from '@/components/saleitems/ImageUploader.vue';

const router = useRouter();
const route = useRoute();

const isEditMode = computed(() => !!route.params.id);

const brands = ref([]);
const loading = ref(false);
const error = ref(null);
const images = ref([]);
const selectedImageIndex = ref(0);

const first = ref(1)

const form = ref({
  brand: '',
  model: '',
  price: '',
  description: '',
  ramGb: '',
  screenSizeInch: '',
  storageGb: '',
  color: '',
  quantity: '1',
});

const errors = ref({
  brand: '',
  model: '',
  price: '',
  description: '',
  ramGb: '',
  screenSizeInch: '',
  storageGb: '',
  color: '',
  quantity: '',
});

const originalForm = ref(null);

const isFormValid = computed(() => {
  return form.value.brand && 
         form.value.model && 
         form.value.price !== '' && 
         form.value.description &&
         form.value.quantity !== '' &&
         !Object.values(errors.value).some(error => error !== '');
});

const normalizeForm = (form) => ({
  brand: form.brand,
  model: form.model,
  description: form.description,
  color: form.color,
  price: form.price !== '' ? parseInt(form.price) : null,
  ramGb: form.ramGb !== '' ? parseInt(form.ramGb) : null,
  screenSizeInch: form.screenSizeInch !== '' ? parseFloat(form.screenSizeInch) : null,
  storageGb: form.storageGb !== '' ? parseInt(form.storageGb) : null,
  quantity: form.quantity !== '' ? parseInt(form.quantity) : 1,
});

const isFormChanged = computed(() => {
  if (!originalForm.value) return !isEditMode.value;

  const current = normalizeForm(form.value);
  const original = normalizeForm(originalForm.value);

  return JSON.stringify(current) !== JSON.stringify(original);
});

const fetchBrands = async () => {
  try {
    loading.value = true;
    error.value = null;
    const data = await fetcher.brands.getBrands();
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

const fetchSaleItemImages = async (saleitemId) => {
  try {
    console.log('Fetching images for saleitemId:', saleitemId);
    const data = await fetcher.saleitems.getSaleItemImages(saleitemId);
    console.log('Received images data:', data);
    images.value = data.sort((a, b) => a.sortOrder - b.sortOrder);
    console.log('Sorted images:', images.value);
    // Set primary image as selected
    const primaryIndex = images.value.findIndex(img => img.isPrimary);
    selectedImageIndex.value = primaryIndex >= 0 ? primaryIndex : 0;
    console.log('Selected image index:', selectedImageIndex.value);
  } catch (err) {
    console.error('Error loading images:', err);
    images.value = [];
    selectedImageIndex.value = 0;
  }
};

const fetchSaleItem = async () => {
  if (!isEditMode.value) return;
  try {
    loading.value = true;
    error.value = null;
    
    // รอให้ brands ถูกโหลดเสร็จก่อน
    if (brands.value.length === 0) {
      await fetchBrands();
    }
    
    const data = await fetcher.saleitems.getSaleItemById(route.params.id);
    if (!data) {
      throw new Error('Item not found');
    }

    // Find brand id from brandName
    let brandId = '';
    if (data.brandName && brands.value.length > 0) {
      const found = brands.value.find(b => b.name === data.brandName);
      if (found) {
        brandId = found.id.toString();
      } else {
        console.warn('Brand not found:', data.brandName);
      }
    }

    form.value = {
      brand: brandId,
      model: data.model || '',
      price: data.price?.toString() || '',
      description: data.description || '',
      ramGb: data.ramGb?.toString() || '',
      screenSizeInch: data.screenSizeInch?.toString() || '',
      storageGb: data.storageGb?.toString() || '',
      color: data.color || '',
      quantity: data.quantity ? data.quantity.toString() : '',
    };
    originalForm.value = { ...form.value };

    // Fetch images for this sale item
    await fetchSaleItemImages(route.params.id);
  } catch (err) {
    console.error('Error fetching sale item:', err);
    error.value = 'Failed to load sale item. Please try again.';
    router.push({ name: 'sale-items', query: { message: 'The requested sale item does not exist.' } });
  } finally {
    loading.value = false;
  }
};

const handleGoBack = () => {
  if (route.query.from === 'list') {
    router.push('/sale-items/list');
  } else {
    if (isEditMode.value) {
      goToSaleItemDetails();
    } else {
      router.push('/sale-items');
    }
  }
};

const goToSaleItemDetails = () => {
  router.push({ name: 'sale-item-details', params: { id: route.params.id } });
};

const addSaleItem = async (payload) => {
     try {
       const response = await fetcher.saleitems.addSaleItem(payload);
       if (response && response.id) {
         // เช็คว่ามี query from=list มาจากหน้า list หรือไม่
         if (route.query.from === 'list') {
           router.push({ 
             path: '/sale-items/list', 
             query: { message: 'The sale item has been successfully added.' } 
           });
         } else {
           router.push({ 
             name: 'sale-items', 
             query: { message: 'The sale item has been successfully added.' } 
           });
         }
       } else {
         throw new Error('No item ID returned from server');
       }
     } catch (err) {
       throw new Error('Error adding sale item');
     }
   };

const updateSaleItem = async (id, payload) => {
  try {
    await fetcher.saleitems.updateSaleItem(id, payload);
    // เช็คว่ามี query from=list มาจากหน้า list หรือไม่
    if (route.query.from === 'list') {
      router.push({ 
        path: '/sale-items/list', 
        query: { message: 'The sale item has been updated.' } 
      });
    } else {
      router.push({ 
        name: 'sale-item-details', 
        params: { id }, 
        query: { message: 'The sale item has been updated.' } 
      });
    }
  } catch (err) {
    throw new Error('Error updating sale item');
  }
};

const handleSave = async () => {
  try {
    loading.value = true;
    error.value = null;

    const payload = {
      model: form.value.model.trim(),
      description: form.value.description.trim(),
      color: form.value.color.trim(),
      price: parseInt(form.value.price),
      ramGb: form.value.ramGb ? parseInt(form.value.ramGb) : null,
      screenSizeInch: form.value.screenSizeInch ? Number(form.value.screenSizeInch) : null,
      storageGb: form.value.storageGb ? parseInt(form.value.storageGb) : null,
      quantity: form.value.quantity === '' ? 1 : parseInt(form.value.quantity),
      brand: {
        id: parseInt(form.value.brand)
      }
    };

    if (isEditMode.value) {
      await updateSaleItem(route.params.id, payload);
    } else {
      await addSaleItem(payload);
    }
  } catch (err) {
    error.value = err.message;
    console.error(error.value, err);
  } finally {
    loading.value = false;
  }
};

const handleFocus = (field) => {
  if (field === 'quantity') {
    form.value[field] = '';
  }
};

const validateField = (field, value) => {
  switch (field) {
    case 'brand':
      errors.value.brand = !value ? 'Brand must be selected.' : '';
      break;
    case 'model':
      const trimmedModel = value.trim();
      errors.value.model = !trimmedModel ? 'Model must be 1-60 characters long.' : 
                          trimmedModel.length > 60 ? 'Model must be 1-60 characters long.' : '';
      break;
    case 'description':
      const trimmedDesc = value.trim();
      errors.value.description = !trimmedDesc ? 'Description must be 1-16,384 characters long.' :
                                trimmedDesc.length > 16384 ? 'Description must be 1-16,384 characters long.' : '';
      break;
    case 'price':
      errors.value.price = value === '' ? 'Price must be non-negative integer.' :
                          parseInt(value) < 0 ? 'Price must be non-negative integer.' : '';
      break;
    case 'ramGb':
      if (value === '') {
        errors.value.ramGb = '';
      } else {
        const num = parseInt(value);
        errors.value.ramGb = num <= 0 ? 'RAM size must be positive integer or not specified.' : '';
      }
      break;
    case 'screenSizeInch':
      if (value === '') {
        errors.value.screenSizeInch = '';
      } else {
        const num = parseFloat(value);
        const hasValidDecimals = /^\d+(\.\d{1,2})?$/.test(value);
        errors.value.screenSizeInch = num <= 0 || !hasValidDecimals ? 
          'Screen size must be positive number with at most 2 decimal points or not specified.' : '';
      }
      break;
    case 'storageGb':
      if (value === '') {
        errors.value.storageGb = '';
      } else {
        const num = parseInt(value);
        errors.value.storageGb = num <= 0 ? 'Storage size must be positive integer or not specified.' : '';
      }
      break;
    case 'color':
      if (value === '') {
        errors.value.color = '';
      } else {
        const trimmedColor = value.trim();
        errors.value.color = trimmedColor.length > 40 ? 'Color must be 1-40 characters long or not specified.' : '';
      }
      break;
    case 'quantity':
      if (value === '') {
        errors.value.quantity = '';
      } else {
        errors.value.quantity = parseInt(value) < 0 ? 'Quantity must be non-negative integer.' : '';
      }
      break;
  }
};

const handleInput = (field) => {
  validateField(field, form.value[field]);
};

const handleBlur = (field) => {
  if (field === 'quantity') {
    if (form.value[field] === '') {
      form.value[field] = '1';
    }
  } else if (typeof form.value[field] === 'string') {
    form.value[field] = form.value[field].trim();
  }
  validateField(field, form.value[field]);
};

const handleKeyDown = (event, nextField) => {
  if (event.key === 'Enter') {
    event.preventDefault();
    const nextElement = document.querySelector(`.itbms-${nextField}`);
    if (nextElement) {
      nextElement.focus();
    }
  }
};

const selectImage = (index) => {
  selectedImageIndex.value = index;
};

const handleFileUpload = async (event) => {
  const file = event.target.files[0];
  if (!file) return;

  try {
    loading.value = true;
    error.value = null;
    
    // Check if this is the first image (make it primary)
    const isPrimary = images.value.length === 0;
    
    await fetcher.saleitems.uploadSaleItemImage(route.params.id, file, isPrimary);
    
    // Refresh images
    await fetchSaleItemImages(route.params.id);
    
    // Clear file input
    event.target.value = '';
  } catch (err) {
    error.value = 'Failed to upload image. Please try again.';
    console.error('Error uploading image:', err);
  } finally {
    loading.value = false;
  }
};

const handleDeleteImage = async (imageId) => {
  if (!confirm('Are you sure you want to delete this image?')) return;
  
  try {
    loading.value = true;
    error.value = null;
    
    await fetcher.saleitems.deleteSaleItemImage(imageId);
    
    // Refresh images
    await fetchSaleItemImages(route.params.id);
  } catch (err) {
    error.value = 'Failed to delete image. Please try again.';
    console.error('Error deleting image:', err);
  } finally {
    loading.value = false;
  }
};

const breadcrumbItems = computed(() => {
  const items = [
    { 
      text: route.query.from === 'list' ? 'Sale Items List' : 'Home', 
      route: route.query.from === 'list' ? '/sale-items/list' : '/sale-items' 
    }
  ];
  
  if (isEditMode.value) {
    items.push({
      text: `${form.value.brand ? brands.value.find(b => b.id.toString() === form.value.brand)?.name : ''} ${form.value.model} ${form.value.ramGb}/${form.value.storageGb}GB ${form.value.color}`,
      route: `/sale-items/${route.params.id}`
    });
  } else {
    items.push({ text: 'New Sale Item' });
  }
  
  return items;
});

onMounted(async () => {
  await fetchBrands();
  if (isEditMode.value) {
    await fetchSaleItem();
  } else {
    form.value.quantity = '1';
  }
});
</script>

<template>
  <div>
    <div class="max-w-5xl mx-auto p-6">
      <!-- Breadcrumb -->
      <BreadcrumbNavigation :items="breadcrumbItems" />

      <div v-if="error" class="text-red-500 text-center mb-4 itbms-message">{{ error }}</div>

      <div class="grid grid-cols-3 gap-6">
        <!-- Main image area -->
        <div v-if="isEditMode" class="col-span-1">
          <div class="itbms-row">
            <!-- Main image display -->
            <!-- <div v-if="images.length > 0" class="w-full aspect-square bg-gray-100 flex items-center justify-center">
              <img 
                :src="fetcher.saleitems.getImageUrl(images[selectedImageIndex]?.id)" 
                :alt="form.model" 
                class="w-full h-full object-contain"
                @error="$event.target.style.display='none'"
              />
            </div> -->
            <div v-if="first === 1">
            <ImageUploader 
              v-model:images="uploadedImages"
              :max-images="4"
              :disabled="loading"
              :sale-item-id="isEditMode ? parseInt(route.params.id) : 0"
              @error="imageError = $event"
            />
          </div>
            <div v-else class="w-full aspect-square bg-gray-200 flex items-center justify-center text-gray-500">
              <span>No Picture</span>
            </div>
            
            <!-- Thumbnail images -->
            <div class="flex justify-center gap-4 mt-4">
              <div 
                v-for="(image, index) in images.slice(0, 4)" 
                :key="image.id"
                class="relative w-20 h-20 border-2 cursor-pointer transition-all group"
                :class="selectedImageIndex === index ? 'border-blue-500' : 'border-gray-300'"
                @click="selectImage(index)"
              >
                <img 
                  :src="fetcher.saleitems.getImageUrl(image.id)" 
                  :alt="`${form.model} - Image ${index + 1}`"
                  class="w-full h-full object-contain"
                  @error="$event.target.style.display='none'"
                />
                <!-- Delete button -->
                <button
                  @click.stop="handleDeleteImage(image.id)"
                  class="absolute -top-2 -right-2 bg-red-500 text-white rounded-full w-6 h-6 flex items-center justify-center text-xs opacity-0 group-hover:opacity-100 transition-opacity hover:bg-red-600"
                  :disabled="loading"
                >
                  ×
                </button>
              </div>
              <!-- Fill remaining slots with placeholder or upload button -->
              <div 
                v-for="i in Math.max(0, 4 - images.length)" 
                :key="`placeholder-${i}`"
                class="w-20 h-20 bg-gray-100 flex items-center justify-center text-xs text-gray-500 border-2 border-gray-300"
              >
                <label v-if="i === 0" class="cursor-pointer hover:text-blue-500">
                  <input 
                    type="file" 
                    accept="image/*" 
                    class="hidden" 
                    @change="handleFileUpload"
                    :disabled="loading"
                  />
                  Upload
                </label>
                <span v-else>No Picture</span>
              </div>
            </div>
            
            <!-- Upload button below thumbnails -->
            <div class="flex justify-center mt-4">
              <label class="cursor-pointer bg-blue-500 text-white px-4 py-2 rounded-md hover:bg-blue-600 transition-colors">
                <input 
                  type="file" 
                  accept="image/*" 
                  class="hidden" 
                  @change="handleFileUpload"
                  :disabled="loading"
                />
                Upload New Image
              </label>
            </div>
          </div>
        </div>
        <div v-else class="col-span-1 flex flex-col items-center">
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
              :class="{ 'border-red-500': errors.brand }"
              v-model="form.brand" 
              required
              :disabled="loading"
              @change="handleInput('brand')"
              @blur="handleBlur('brand')"
              @keydown="handleKeyDown($event, 'model')"
            >
              <option value="">Select</option>
              <option v-for="brand in brands" :key="brand.id" :value="brand.id.toString()">
                {{ brand.name }}
              </option>
            </select>
            <div v-if="errors.brand" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.brand }}</div>
            <div v-if="loading" class="mt-1 text-sm text-gray-500">Loading brands...</div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="model">Model <span class="text-red-500">*</span></label>
            <input 
              class="itbms-model w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
              :class="{ 'border-red-500': errors.model }"
              v-model="form.model" 
              type="text" 
              required 
              @input="handleInput('model')"
              @blur="handleBlur('model')"
              @keydown="handleKeyDown($event, 'price')"
            />
            <div v-if="errors.model" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.model }}</div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="price">Price (Baht) <span class="text-red-500">*</span></label>
            <input 
              class="itbms-price w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
              :class="{ 'border-red-500': errors.price }"
              v-model="form.price" 
              type="number" 
              min="0"
              required 
              @input="handleInput('price')"
              @blur="handleBlur('price')"
              @keydown="handleKeyDown($event, 'description')"
            />
            <div v-if="errors.price" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.price }}</div>
          </div>

          <div class="col-span-2">
            <label class="block text-sm font-medium text-gray-700 mb-1" for="description">Description <span class="text-red-500">*</span></label>
            <textarea 
              class="itbms-description w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 resize-none" 
              :class="{ 'border-red-500': errors.description }"
              v-model="form.description" 
              rows="3" 
              required
              @input="handleInput('description')"
              @blur="handleBlur('description')"
              @keydown="handleKeyDown($event, 'ramGb')"
            ></textarea>
            <div v-if="errors.description" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.description }}</div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="ramGb">Ram (GB)</label>
            <input 
              class="itbms-ramGb w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
              :class="{ 'border-red-500': errors.ramGb }"
              v-model="form.ramGb" 
              type="number" 
              min="1"
              @input="handleInput('ramGb')"
              @blur="handleBlur('ramGb')"
              @keydown="handleKeyDown($event, 'screenSizeInch')"
            />
            <div v-if="errors.ramGb" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.ramGb }}</div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="screenSizeInch">Screen Size (Inches)</label>
            <input 
              class="itbms-screenSizeInch w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
              :class="{ 'border-red-500': errors.screenSizeInch }"
              v-model="form.screenSizeInch" 
              type="number" 
              step="0.01" 
              min="0.01"
              @input="handleInput('screenSizeInch')"
              @blur="handleBlur('screenSizeInch')"
              @keydown="handleKeyDown($event, 'storageGb')"
            />
            <div v-if="errors.screenSizeInch" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.screenSizeInch }}</div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="storageGb">Storage (GB)</label>
            <input 
              class="itbms-storageGb w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
              :class="{ 'border-red-500': errors.storageGb }"
              v-model="form.storageGb" 
              type="number" 
              min="1"
              @input="handleInput('storageGb')"
              @blur="handleBlur('storageGb')"
              @keydown="handleKeyDown($event, 'color')"
            />
            <div v-if="errors.storageGb" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.storageGb }}</div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="color">Color</label>
            <input 
              class="itbms-color w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
              :class="{ 'border-red-500': errors.color }"
              v-model="form.color" 
              type="text" 
              @input="handleInput('color')"
              @blur="handleBlur('color')"
              @keydown="handleKeyDown($event, 'quantity')"
            />
            <div v-if="errors.color" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.color }}</div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="quantity">Quantity <span class="text-red-500">*</span></label>
            <input 
              class="itbms-quantity w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500" 
              :class="{ 'border-red-500': errors.quantity }"
              v-model="form.quantity" 
              type="number" 
              min="0"
              required 
              @input="handleInput('quantity')"
              @focus="handleFocus('quantity')"
              @blur="handleBlur('quantity')"
              @keydown="handleKeyDown($event, 'save-button')"
            />
            <div v-if="errors.quantity" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.quantity }}</div>
          </div>

          <!-- Buttons -->
          <div class="col-span-2 flex justify-end space-x-4 mt-4">
            <button 
              class="itbms-save-button px-6 py-2 rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 transition-colors"
              type="submit" 
              :disabled="!isFormValid || loading || (isEditMode ? !isFormChanged : false)"
              :class="[
                !isFormValid || (isEditMode && !isFormChanged)
                  ? 'bg-blue-300 text-white cursor-not-allowed disabled'
                  : 'bg-blue-500 text-white hover:bg-blue-600 focus:ring-blue-500'
              ]"
            >
              {{ isEditMode ? 'Save' : 'Save' }}
            </button>
            <button 
              class="itbms-cancel-button px-6 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition-colors" 
              type="button" 
              @click="handleGoBack"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template> 