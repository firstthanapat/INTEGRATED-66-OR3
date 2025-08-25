<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import LoadingSpinner from '@/components/common/LoadingSpinner.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';

const router = useRouter();
const route = useRoute();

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

const isFormValid = computed(() => {
  return form.value.brand && 
         form.value.model && 
         form.value.price !== '' && 
         form.value.description &&
         form.value.quantity !== '' &&
         !Object.values(errors.value).some(error => error !== '');
});

const isFormChanged = computed(() => {
  // For new items, form is changed if there are files uploaded or form data is filled
  const formDataChanged = form.value.brand || form.value.model || form.value.price !== '' || 
                         form.value.description || form.value.ramGb !== '' || 
                         form.value.screenSizeInch !== '' || form.value.storageGb !== '' || 
                         form.value.color || form.value.quantity !== '1';
  
  const filesChanged = uploadedFiles.value.length > 0;
  
  return formDataChanged || filesChanged;
});

// PBI 15: Upload Pictures functionality
const uploadedFiles = ref([]);
const warningMessage = ref('');
const fileInputRef = ref(null);

const MAX_FILES = 4;
const MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB in bytes

const isUploadSystemReady = computed(() => {
  return uploadedFiles.value !== null && uploadedFiles.value !== undefined;
});

// Create array of 4 slots (null for empty slots)
const imageSlots = computed(() => {
  const slots = new Array(MAX_FILES).fill(null);
  
  // Fill slots with files in their original positions (including deleted ones)
  uploadedFiles.value.forEach((file, index) => {
    if (index < MAX_FILES) {
      slots[index] = file; // Keep original position, even if deleted
    }
  });
  
  return slots;
});

// Count available slots (null or deleted slots)
const availableSlots = computed(() => {
  return imageSlots.value.filter(slot => slot === null || slot.deleted).length;
});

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
    const files = Array.from(event.target.files);
    warningMessage.value = '';
    
    // Check if we have enough available slots
    if (files.length > availableSlots.value) {
      warningMessage.value = `Only ${availableSlots.value} slot(s) available. Uploading ${availableSlots.value} file(s) only.`;
      // Only take the files that would fit
      files.splice(availableSlots.value);
    }
    
    // Check for duplicate files
    const duplicateFiles = [];
    const validFiles = files.filter(file => {
      // Check file size
      if (file.size > MAX_FILE_SIZE) {
        warningMessage.value = `File "${file.name}" exceeds 2MB limit.`;
        return false;
      }
      
      // Check for duplicate files by content (using file hash for better accuracy)
      const isDuplicate = uploadedFiles.value.some(existingFile => {
        if (existingFile.deleted) return false;
        
        // For now, use size + type + name as a reasonable compromise
        // In a production system, you'd want to use file hashing (MD5/SHA1)
        const existingSize = existingFile.size;
        const newSize = `${(file.size / 1024).toFixed(1)} KB`;
        const existingType = existingFile.file ? existingFile.file.type : '';
        const newType = file.type;
        
        // Debug logging
        console.log('Checking duplicate:', {
          fileName: file.name,
          existingFile: existingFile.name,
          existingSize: existingSize,
          newSize: newSize,
          existingType: existingType,
          newType: newType,
          sizeMatch: existingSize === newSize,
          typeMatch: existingType === newType
        });
        
        // Check if files have same size, type, AND name (more conservative approach)
        // This prevents false positives from different images with same size
        if (typeof existingSize === 'string') {
          const sizeMatch = existingSize === newSize;
          const typeMatch = existingType === newType;
          const nameMatch = existingFile.name === file.name;
          // Only consider duplicate if size AND type AND name match
          return sizeMatch && typeMatch && nameMatch;
        }
        
        // If existing size is a number, convert and compare
        if (typeof existingSize === 'number') {
          const sizeMatch = existingSize === file.size;
          const typeMatch = existingType === newType;
          const nameMatch = existingFile.name === file.name;
          return sizeMatch && typeMatch && nameMatch;
        }
        
        return false;
      });
      
      if (isDuplicate) {
        duplicateFiles.push(file.name);
        return false;
      }
      
      return true;
    });
    
    // Show warning for duplicate files
    if (duplicateFiles.length > 0) {
      const duplicateMessage = duplicateFiles.length === 1 
        ? `File "${duplicateFiles[0]}" has already been uploaded.`
        : `Files "${duplicateFiles.join('", "')}" have already been uploaded.`;
      warningMessage.value = duplicateMessage;
    }
    
    if (validFiles.length === 0) return;
    
    // Find available slots and place files there
    const slots = imageSlots.value;
    let fileIndex = 0;
    
    for (let i = 0; i < slots.length && fileIndex < validFiles.length; i++) {
      if (slots[i] === null || slots[i].deleted) {
        const file = validFiles[fileIndex];
        
        // If there's a deleted file in this slot, replace it
        if (slots[i] && slots[i].deleted) {
          const existingIndex = uploadedFiles.value.findIndex(f => f.id === slots[i].id);
          if (existingIndex !== -1) {
            uploadedFiles.value[existingIndex] = {
              id: slots[i].id,
              name: file.name,
              size: `${(file.size / 1024).toFixed(1)} KB`,
              file: file,
              deleted: false
            };
          }
        } else {
          // Add new file to this slot
          const newId = uploadedFiles.value.length + 1;
          uploadedFiles.value.push({
            id: newId,
            name: file.name,
            size: `${(file.size / 1024).toFixed(1)} KB`,
            file: file,
            deleted: false
          });
        }
        fileIndex++;
      }
    }
    
    event.target.value = '';
  } catch (error) {
    console.error('Error in handleFileUpload:', error);
    warningMessage.value = 'Error uploading files. Please try again.';
  }
};

const removeFile = (id) => {
  const fileIndex = uploadedFiles.value.findIndex(file => file.id === id);
  if (fileIndex !== -1) {
    // Mark as deleted instead of removing
    uploadedFiles.value[fileIndex].deleted = true;
  }
  warningMessage.value = '';
};

const moveFile = (id, direction) => {
  // Find the file in the slots to get its current position
  const currentSlotIndex = imageSlots.value.findIndex(slot => slot && slot.id === id && !slot.deleted);
  if (currentSlotIndex === -1) return;
  
  let newSlotIndex;
  if (direction === 'up' && currentSlotIndex > 0) {
    newSlotIndex = currentSlotIndex - 1;
  } else if (direction === 'down' && currentSlotIndex < MAX_FILES - 1) {
    newSlotIndex = currentSlotIndex + 1;
  } else {
    return;
  }
  
  // Check if the target slot is empty or has a deleted file
  const targetSlot = imageSlots.value[newSlotIndex];
  if (targetSlot && !targetSlot.deleted) {
    // Swap with existing file
    const currentFile = imageSlots.value[currentSlotIndex];
    const targetFile = imageSlots.value[newSlotIndex];
    
    // Find the actual indices in uploadedFiles array
    const currentFileIndex = uploadedFiles.value.findIndex(file => file.id === currentFile.id);
    const targetFileIndex = uploadedFiles.value.findIndex(file => file.id === targetFile.id);
    
    if (currentFileIndex !== -1 && targetFileIndex !== -1) {
      // Swap files in the uploadedFiles array
      [uploadedFiles.value[currentFileIndex], uploadedFiles.value[targetFileIndex]] = 
      [uploadedFiles.value[targetFileIndex], uploadedFiles.value[currentFileIndex]];
    }
  } else {
    // Move to empty slot
    const currentFile = imageSlots.value[currentSlotIndex];
    const currentFileIndex = uploadedFiles.value.findIndex(file => file.id === currentFile.id);
    
    if (currentFileIndex !== -1) {
      // Remove from current position and insert at new position
      const [movedFile] = uploadedFiles.value.splice(currentFileIndex, 1);
      uploadedFiles.value.splice(newSlotIndex, 0, movedFile);
    }
  }
};

const openFileDialog = () => {
  try {
    if (availableSlots.value === 0) {
      warningMessage.value = 'No available slots. Please delete some pictures first.';
      return;
    }
    fileInputRef.value.click();
  } catch (error) {
    console.error('Error opening file dialog:', error);
    warningMessage.value = 'Error opening file dialog. Please try again.';
  }
};

// Get files that are not deleted
const activeFiles = computed(() => {
  return uploadedFiles.value.filter(file => !file.deleted);
});

// Get the position of a file in the image slots
const getFileSlotPosition = (fileId) => {
  return imageSlots.value.findIndex(slot => slot && slot.id === fileId && !slot.deleted);
};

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

const handleGoBack = () => {
  if (route.query.from === 'list') {
    router.push('/sale-items/list');
  } else {
    router.push('/sale-items');
  }
};

const addSaleItem = async (payload, filesToUpload) => {
  try {
    const response = await fetcher.saleitems.addSaleItemWithImages(payload, filesToUpload);
    if (response && response.id) {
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
        id: parseInt(form.value.brand),
        name: brands.value.find(b => b.id.toString() === form.value.brand)?.name || ''
      }
    };

    // Prepare files for upload - remove deleted files and reorder them
    const filesToUpload = [];
    const activeFilesList = activeFiles.value;
    
    // Reorder files to remove gaps (files that are not deleted)
    activeFilesList.forEach((file, index) => {
      if (!file.deleted) {
        filesToUpload.push({
          ...file,
          // Update the order to be consecutive (1, 2, 3, 4)
          order: index + 1
        });
      }
    });

    await addSaleItem(payload, filesToUpload);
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
  
  items.push({ text: 'New Sale Item' });
  
  return items;
});

onMounted(async () => {
  try {
    if (!uploadedFiles.value) {
      uploadedFiles.value = [];
    }
    warningMessage.value = '';
    
    if (!brands.value) brands.value = [];
    if (!loading.value) loading.value = false;
    if (!error.value) error.value = null;
    
    await fetchBrands();
    form.value.quantity = '1';
  } catch (error) {
    console.error('Error in onMounted:', error);
    error.value = 'Failed to initialize component. Please refresh the page.';
  }
});
</script>

<template>
  <div>
    <div class="max-w-5xl mx-auto p-6">
      <BreadcrumbNavigation :items="breadcrumbItems" />

      <div v-if="error" class="text-red-500 text-center mb-4 itbms-message">{{ error }}</div>

      <div v-if="!isUploadSystemReady" class="text-red-500 text-center mb-4">
        Error: Component not properly initialized. Please refresh the page.
      </div>

      <div v-else class="grid grid-cols-3 gap-6">
        <div class="col-span-1">
          <div class="itbms-row">
            <!-- Main image display (first slot) -->
            <div class="w-full aspect-square bg-gray-100 flex items-center justify-center text-gray-500 border border-gray-200 rounded relative">
              <div v-if="imageSlots[0] && !imageSlots[0].deleted" class="w-full h-full">
                <img 
                  :src="createSafeObjectURL(imageSlots[0])" 
                  :alt="imageSlots[0].name || 'Uploaded image'"
                  class="w-full h-full object-cover rounded"
                  @error="console.error('Failed to load image')"
                />
                <!-- Delete button overlay -->
                <button
                  @click="removeFile(imageSlots[0].id)"
                  :id="`itbms-picture-slot1-clear`"
                  class="absolute top-2 right-2 bg-red-500 hover:bg-red-600 text-white rounded-full w-6 h-6 flex items-center justify-center text-xs"
                  title="ลบรูป"
                >
                  ×
                </button>
              </div>
              <div v-else class="text-gray-500">No Picture</div>
            </div>
            
            <!-- Thumbnail grid - show all 4 slots -->
            <div class="flex justify-center gap-4 mt-4">
              <div 
                v-for="(slot, index) in imageSlots" 
                :key="index" 
                class="w-20 h-20 bg-gray-100 flex items-center justify-center text-xs text-gray-500 border border-gray-200 rounded relative"
              >
                <div v-if="slot && !slot.deleted" class="w-full h-full">
                  <img 
                    :src="createSafeObjectURL(slot)" 
                    :alt="slot.name || 'Thumbnail'"
                    class="w-full h-full object-cover rounded"
                    @error="console.error('Failed to load thumbnail')"
                  />
                  <!-- Delete button overlay -->
                  <button
                    @click="removeFile(slot.id)"
                    :id="`itbms-picture-slot${index + 1}-clear`"
                    class="absolute top-1 right-1 bg-red-500 hover:bg-red-600 text-white rounded-full w-4 h-4 flex items-center justify-center text-xs"
                    title="ลบรูป"
                  >
                    ×
                  </button>
                </div>
                <div v-else class="text-gray-500">No Picture</div>
              </div>
            </div>
            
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
            
            <div class="mt-4">
              <div v-if="warningMessage && warningMessage.length > 0" class="mb-4 p-2 bg-yellow-100 border border-yellow-400 text-yellow-700 rounded text-sm">
                {{ warningMessage }}
              </div>

              <div v-if="activeFiles && activeFiles.length > 0" class="max-h-40 overflow-y-auto space-y-2 border border-gray-200 rounded p-2">
                <div 
                  v-for="file in activeFiles" 
                  :key="file.id"
                  :id="`itbms-picture-file${file.id}`"
                  class="flex items-center justify-between bg-gray-100 p-2 rounded border border-gray-200"
                >
                  <div class="flex-1 min-w-0">
                    <div class="text-sm font-medium text-gray-700 truncate">{{ file.name || 'Unknown file' }}</div>
                    <div class="text-xs text-gray-500">{{ file.size || 'Unknown size' }}</div>
                  </div>
                  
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
                  
                  <div class="flex ml-2 space-x-1">
                    <button
                      v-if="getFileSlotPosition(file.id) > 0"
                      @click="moveFile(file.id, 'up')"
                      :id="`itbms-picture-file${file.id}-up`"
                      class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100"
                      title="เลื่อนขึ้น"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
                      </svg>
                    </button>
                    
                    <button
                      v-if="getFileSlotPosition(file.id) < MAX_FILES - 1"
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

        <input
          ref="fileInputRef"
          type="file"
          multiple
          accept="image/*"
          @change="handleFileUpload"
          class="hidden"
        />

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

          <div class="col-span-2 flex justify-end space-x-4 mt-4">
            <button 
              class="itbms-save-button px-6 py-2 rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 transition-colors"
              type="submit" 
              :disabled="!isFormValid || loading"
              :class="[
                !isFormValid
                  ? 'bg-blue-300 text-white cursor-not-allowed disabled'
                  : 'bg-blue-500 text-white hover:bg-blue-600 focus:ring-blue-500'
              ]"
            >
              Save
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
