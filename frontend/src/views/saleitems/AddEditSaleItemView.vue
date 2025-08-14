<script setup>
import { ref, onMounted, computed} from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import LoadingSpinner from '@/components/common/LoadingSpinner.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';

const router = useRouter();
const route = useRoute();

const isEditMode = computed(() => !!route.params.id);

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

  // Check if form data has been modified
  const formDataChanged = JSON.stringify(current) !== JSON.stringify(original);
  
  // For PBI 15: Save button is enabled when form data has been modified by seller
  // If modified data is identical to backend data, Save button remains disabled
  return formDataChanged;
});

// PBI 15: Upload Pictures functionality
const uploadedFiles = ref([]);
const warningMessage = ref('');
const fileInputRef = ref(null);

const MAX_FILES = 4;
const MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB in bytes

// Computed property to safely check if uploadedFiles is available
const isUploadSystemReady = computed(() => {
  return uploadedFiles.value !== null && uploadedFiles.value !== undefined;
});

// Safe function to create object URLs
const createSafeObjectURL = (file) => {
  try {
    if (file && typeof file === 'object' && file.file) {
      return URL.createObjectURL(file.file);
    }
    return null;
  } catch (error) {
    console.error('Error creating object URL:', error);
    return null;
  }
};

const handleFileUpload = (event) => {
  try {
    console.log('handleFileUpload called with event:', event);
    const files = Array.from(event.target.files);
    console.log('Files selected:', files);
    warningMessage.value = '';
    
    // Check if total files would exceed limit
    if (uploadedFiles.value.length + files.length > MAX_FILES) {
      warningMessage.value = 'Maximum 4 pictures are allowed.';
      // Only take the first files that would fit
      const remainingSlots = MAX_FILES - uploadedFiles.value.length;
      files.splice(remainingSlots);
    }
    
    // Validate each file
    const validFiles = files.filter(file => {
      if (file.size > MAX_FILE_SIZE) {
        warningMessage.value = `File "${file.name}" exceeds 2MB limit.`;
        return false;
      }
      return true;
    });
    
    if (validFiles.length === 0) {
      console.log('No valid files to upload');
      return;
    }
    
    // Add new files to the list
    validFiles.forEach((file, index) => {
      const newId = uploadedFiles.value.length + 1;
      const fileInfo = {
        id: newId,
        name: file.name,
        size: `${(file.size / 1024).toFixed(1)} KB`,
        file: file
      };
      uploadedFiles.value.push(fileInfo);
      console.log('Added file:', fileInfo);
    });
    
    // Clear the input value to allow selecting the same file again
    event.target.value = '';
    
    console.log('Files uploaded successfully. Total files:', uploadedFiles.value.length);
    console.log('Uploaded files:', uploadedFiles.value);
  } catch (error) {
    console.error('Error in handleFileUpload:', error);
    warningMessage.value = 'Error uploading files. Please try again.';
  }
};

const removeFile = (id) => {
  uploadedFiles.value = uploadedFiles.value.filter(file => file.id !== id);
  // Reorder IDs
  uploadedFiles.value.forEach((file, index) => {
    file.id = index + 1;
  });
  warningMessage.value = '';
};

const moveFile = (id, direction) => {
  const currentIndex = uploadedFiles.value.findIndex(file => file.id === id);
  if (currentIndex === -1) return;
  
  let newIndex;
  if (direction === 'up' && currentIndex > 0) {
    newIndex = currentIndex - 1;
  } else if (direction === 'down' && currentIndex < uploadedFiles.value.length - 1) {
    newIndex = currentIndex + 1;
  } else {
    return;
  }
  
  // Swap files
  [uploadedFiles.value[currentIndex], uploadedFiles.value[newIndex]] = 
  [uploadedFiles.value[newIndex], uploadedFiles.value[currentIndex]];
  
  // Update IDs
  uploadedFiles.value.forEach((file, index) => {
    file.id = index + 1;
  });
};

const openFileDialog = () => {
  try {
    console.log('openFileDialog called');
    console.log('Current uploaded files count:', uploadedFiles.value ? uploadedFiles.value.length : 0);
    console.log('MAX_FILES:', MAX_FILES);
    
    if (!uploadedFiles.value) {
      console.error('uploadedFiles is undefined');
      warningMessage.value = 'Error: File system not initialized. Please refresh the page.';
      return;
    }
    
    if (uploadedFiles.value.length >= MAX_FILES) {
      warningMessage.value = 'Maximum 4 pictures are allowed.';
      console.log('Maximum files reached, cannot upload more');
      return;
    }
    
    console.log('Opening file dialog...');
    if (fileInputRef.value) {
      console.log('File input ref found, clicking...');
      fileInputRef.value.click();
    } else {
      console.error('File input ref not found!');
      warningMessage.value = 'Error: File input not available. Please refresh the page.';
    }
  } catch (error) {
    console.error('Error in openFileDialog:', error);
    warningMessage.value = 'Error opening file dialog. Please refresh the page.';
  }
};

const canUploadMore = computed(() => {
  return uploadedFiles.value.length < MAX_FILES;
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
      },
      // PBI 15: Include uploaded files in the payload
      uploadedFiles: uploadedFiles.value
    };

    // For PBI 15: Send data and upload files to backend when Save button is clicked
    if (isEditMode.value) {
      await updateSaleItem(route.params.id, payload);
    } else {
      await addSaleItem(payload);
    }
    
    // PBI 15: Files are now included in the payload for backend processing
    console.log('Form data and files saved successfully:', payload);
    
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
  try {
    // Initialize uploadedFiles array with explicit null check
    if (!uploadedFiles.value) {
      uploadedFiles.value = [];
    }
    warningMessage.value = '';
    
    // Ensure all reactive variables are properly initialized
    if (!brands.value) brands.value = [];
    if (!loading.value) loading.value = false;
    if (!error.value) error.value = null;
    
    await fetchBrands();
    if (isEditMode.value) {
      await fetchSaleItem();
    } else {
      form.value.quantity = '1';
    }
    
    console.log('Component mounted successfully');
    console.log('uploadedFiles initialized:', uploadedFiles.value);
  } catch (error) {
    console.error('Error in onMounted:', error);
    error.value = 'Failed to initialize component. Please refresh the page.';
  }
});
</script>

<template>
  <div>
    <div class="max-w-5xl mx-auto p-6">
      <!-- Breadcrumb -->
      <BreadcrumbNavigation :items="breadcrumbItems" />

      <div v-if="error" class="text-red-500 text-center mb-4 itbms-message">{{ error }}</div>

      <!-- Error Boundary -->
      <div v-if="!isUploadSystemReady" class="text-red-500 text-center mb-4">
        Error: Component not properly initialized. Please refresh the page.
      </div>

      <div v-else class="grid grid-cols-3 gap-6">
        <!-- Main image area -->
        <div v-if="isEditMode" class="col-span-1">
          <div class="itbms-row">
            <!-- Main image placeholder -->
            <div class="w-full aspect-square bg-gray-100 flex items-center justify-center text-gray-500 border border-gray-200 rounded">
              <div v-if="uploadedFiles && uploadedFiles.length > 0 && uploadedFiles[0] && uploadedFiles[0].file" class="w-full h-full">
                <img 
                  :src="createSafeObjectURL(uploadedFiles[0])" 
                  :alt="uploadedFiles[0].name || 'Uploaded image'"
                  class="w-full h-full object-cover rounded"
                  @error="console.error('Failed to load image')"
                />
              </div>
              <div v-else class="text-gray-500">No Picture</div>
            </div>
            <!-- Thumbnail placeholders -->
            <div class="flex justify-center gap-4 mt-4">
              <div v-for="i in 4" :key="i" class="w-20 h-20 bg-gray-100 flex items-center justify-center text-xs text-gray-500 border border-gray-200 rounded">
                <div v-if="uploadedFiles && uploadedFiles[i-1] && uploadedFiles[i-1].file" class="w-full h-full">
                  <img 
                    :src="createSafeObjectURL(uploadedFiles[i-1])" 
                    :alt="uploadedFiles[i-1].name || 'Thumbnail'"
                    class="w-full h-full object-cover rounded"
                    @error="console.error('Failed to load thumbnail')"
                  />
                </div>
                <div v-else class="text-gray-500">No Picture</div>
              </div>
            </div>
            
            <!-- Upload Pictures Button -->
            <div class="mt-4">
              <button
                @click="openFileDialog"
                id="itbms-upload-button"
                class="w-full bg-orange-500 hover:bg-orange-600 text-white font-medium py-2 px-4 rounded-lg transition-colors flex items-center justify-center"
              >
                <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m3-3v12" />
                </svg>
                Upload Pictures
              </button>
            </div>
            
            <!-- PBI 15: Upload UI (always shown) -->
            <div class="mt-4">
              <!-- Warning Message -->
              <div v-if="warningMessage && warningMessage.length > 0" class="mb-4 p-2 bg-yellow-100 border border-yellow-400 text-yellow-700 rounded text-sm">
                {{ warningMessage }}
              </div>

              <!-- Uploaded Files List with Scroll -->
              <div v-if="uploadedFiles && uploadedFiles.length > 0" class="max-h-40 overflow-y-auto space-y-2 border border-gray-200 rounded p-2">
                <div 
                  v-for="file in uploadedFiles" 
                  :key="file.id"
                  :id="`itbms-picture-file${file.id}`"
                  class="flex items-center justify-between bg-gray-100 p-2 rounded border border-gray-200"
                >
                  <!-- File Info -->
                  <div class="flex-1 min-w-0">
                    <div class="text-sm font-medium text-gray-700 truncate">{{ file.name || 'Unknown file' }}</div>
                    <div class="text-xs text-gray-500">{{ file.size || 'Unknown size' }}</div>
                  </div>
                  
                  <!-- Remove Button (X) -->
                  <button
                    @click="removeFile(file.id)"
                    :id="`itbms-picture-file${file.id}-clear`"
                    class="ml-2 text-red-500 hover:text-red-700 p-1 rounded-full hover:bg-red-100"
                    title="ลบไฟล์"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                  
                  <!-- Reorder Buttons -->
                  <div class="flex ml-2 space-x-1">
                    <!-- Up Arrow - Only show if not first file -->
                    <button
                      v-if="file.id > 1"
                      @click="moveFile(file.id, 'up')"
                      :id="`itbms-picture-file${file.id}-up`"
                      class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100"
                      title="เลื่อนขึ้น"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
                      </svg>
                    </button>
                    
                    <!-- Down Arrow - Only show if not last file -->
                    <button
                      v-if="file.id < uploadedFiles.length"
                      @click="moveFile(file.id, 'down')"
                      :id="`itbms-picture-file${file.id}-down`"
                      class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100"
                      title="เลื่อนลง"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                      </svg>
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div v-else class="col-span-1">
          <div class="itbms-row">
            <!-- Main image placeholder -->
            <div class="w-full aspect-square bg-gray-100 flex items-center justify-center text-gray-500 border border-gray-200 rounded">
              <div v-if="uploadedFiles && uploadedFiles.length > 0 && uploadedFiles[0] && uploadedFiles[0].file" class="w-full h-full">
                <img 
                  :src="createSafeObjectURL(uploadedFiles[0])" 
                  :alt="uploadedFiles[0].name || 'Uploaded image'"
                  class="w-full h-full object-cover rounded"
                  @error="console.error('Failed to load image')"
                />
              </div>
              <div v-else class="text-gray-500">No Picture</div>
            </div>
            <!-- Thumbnail placeholders -->
            <div class="flex justify-center gap-4 mt-4">
              <div v-for="i in 4" :key="i" class="w-20 h-20 bg-gray-100 flex items-center justify-center text-xs text-gray-500 border border-gray-200 rounded">
                <div v-if="uploadedFiles && uploadedFiles[i-1] && uploadedFiles[i-1].file" class="w-full h-full">
                  <img 
                    :src="createSafeObjectURL(uploadedFiles[i-1])" 
                    :alt="uploadedFiles[i-1].name || 'Thumbnail'"
                    class="w-full h-full object-cover rounded"
                    @error="console.error('Failed to load thumbnail')"
                  />
                </div>
                <div v-else class="text-gray-500">No Picture</div>
              </div>
            </div>
            
            <!-- Upload Pictures Button -->
            <div class="mt-4">
              <button
                @click="openFileDialog"
                id="itbms-upload-button"
                class="w-full bg-orange-500 hover:bg-orange-600 text-white font-medium py-2 px-4 rounded-lg transition-colors flex items-center justify-center"
              >
                <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m3-3v12" />
                </svg>
                Upload Pictures
              </button>
            </div>
            
            <!-- PBI 15: Upload UI (always shown) -->
            <div class="mt-4">
              <!-- Warning Message -->
              <div v-if="warningMessage && warningMessage.length > 0" class="mb-4 p-2 bg-yellow-100 border border-yellow-400 text-yellow-700 rounded text-sm">
                {{ warningMessage }}
              </div>

              <!-- Uploaded Files List with Scroll -->
              <div v-if="uploadedFiles && uploadedFiles.length > 0" class="max-h-40 overflow-y-auto space-y-2 border border-gray-200 rounded p-2">
                <div 
                  v-for="file in uploadedFiles" 
                  :key="file.id"
                  :id="`itbms-picture-file${file.id}`"
                  class="flex items-center justify-between bg-gray-100 p-2 rounded border border-gray-200"
                >
                  <!-- File Info -->
                  <div class="flex-1 min-w-0">
                    <div class="text-sm font-medium text-gray-700 truncate">{{ file.name || 'Unknown file' }}</div>
                    <div class="text-xs text-gray-500">{{ file.size || 'Unknown size' }}</div>
                  </div>
                  
                  <!-- Remove Button (X) -->
                  <button
                    @click="removeFile(file.id)"
                    :id="`itbms-picture-file${file.id}-clear`"
                    class="ml-2 text-red-500 hover:text-red-700 p-1 rounded-full hover:bg-red-100"
                    title="ลบไฟล์"
                  >
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                  </button>
                  
                  <!-- Reorder Buttons -->
                  <div class="flex ml-2 space-x-1">
                    <!-- Up Arrow - Only show if not first file -->
                    <button
                      v-if="file.id > 1"
                      @click="moveFile(file.id, 'up')"
                      :id="`itbms-picture-file${file.id}-up`"
                      class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100"
                      title="เลื่อนขึ้น"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
                      </svg>
                    </button>
                    
                    <!-- Down Arrow - Only show if not last file -->
                    <button
                      v-if="file.id < uploadedFiles.length"
                      @click="moveFile(file.id, 'down')"
                      :id="`itbms-picture-file${file.id}-down`"
                      class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100"
                      title="เลื่อนลง"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                      </svg>
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Hidden File Input (single instance) -->
        <input
          ref="fileInputRef"
          type="file"
          multiple
          accept="image/*"
          @change="handleFileUpload"
          class="hidden"
        />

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