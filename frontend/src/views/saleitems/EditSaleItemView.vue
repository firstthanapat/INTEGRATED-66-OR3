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

const originalForm = ref(null);
const originalImages = ref([]);

// Image management
const uploadedFiles = ref([]);
const warningMessage = ref('');
const fileInputRef = ref(null);

// Combined images for display and reordering
const combinedImages = ref([]);

// Track deleted original images
const deletedOriginalImages = ref([]);

// Create array of 4 slots (null for empty slots)
const imageSlots = computed(() => {
  const slots = new Array(MAX_FILES).fill(null);
  
  // Fill slots with original images in their original positions (including deleted ones)
  originalImages.value.forEach((img, index) => {
    if (index < MAX_FILES) {
      if (deletedOriginalImages.value.includes(img.fileName)) {
        // Mark as deleted but keep position
        slots[index] = {
          ...img,
          type: 'original',
          id: `original-${img.fileName}`,
          deleted: true
        };
      } else {
        slots[index] = {
          ...img,
          type: 'original',
          id: `original-${img.fileName}`,
          deleted: false
        };
      }
    }
  });
  
  // Fill remaining slots with uploaded files in their original positions (including deleted ones)
  uploadedFiles.value.forEach((file, index) => {
    const slotIndex = originalImages.value.length + index;
    if (slotIndex < MAX_FILES) {
      slots[slotIndex] = {
        ...file,
        type: 'uploaded',
        deleted: file.deleted || false
      };
    }
  });
  
  return slots;
});

// Count available slots (null or deleted slots)
const availableSlots = computed(() => {
  return imageSlots.value.filter(slot => slot === null || slot.deleted).length;
});

// Drag and drop state
const draggedItem = ref(null);
const dragOverItem = ref(null);

const MAX_FILES = 4;
const MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB in bytes

const isUploadSystemReady = computed(() => {
  return uploadedFiles.value !== null && uploadedFiles.value !== undefined;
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
    
    const validFiles = files.filter(file => {
      if (file.size > MAX_FILE_SIZE) {
        warningMessage.value = `File "${file.name}" exceeds 2MB limit.`;
        return false;
      }
      return true;
    });
    
    if (validFiles.length === 0) return;
    
    // Find available slots and place files there
    const slots = imageSlots.value;
    let fileIndex = 0;
    
    for (let i = 0; i < slots.length && fileIndex < validFiles.length; i++) {
      if (slots[i] === null || slots[i].deleted) {
        const file = validFiles[fileIndex];
        
        // If there's a deleted file in this slot, replace it
        if (slots[i] && slots[i].deleted) {
          if (slots[i].type === 'original') {
            // Remove from deletedOriginalImages
            const fileNameIndex = deletedOriginalImages.value.indexOf(slots[i].fileName);
            if (fileNameIndex !== -1) {
              deletedOriginalImages.value.splice(fileNameIndex, 1);
            }
          } else if (slots[i].type === 'uploaded') {
            // Replace in uploadedFiles
            const existingIndex = uploadedFiles.value.findIndex(f => f.id === slots[i].id);
            if (existingIndex !== -1) {
              uploadedFiles.value[existingIndex] = {
                id: slots[i].id,
                name: file.name,
                size: `${(file.size / 1024).toFixed(1)} KB`,
                file: file,
                status: 'NEW',
                deleted: false
              };
            }
          }
        } else {
          // Add new file to this slot
          const newId = uploadedFiles.value.length + 1;
          uploadedFiles.value.push({
            id: newId,
            name: file.name,
            size: `${(file.size / 1024).toFixed(1)} KB`,
            file: file,
            status: 'NEW',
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

const removeFile = (fileId) => {
  const fileIndex = uploadedFiles.value.findIndex(f => f.id === fileId);
  if (fileIndex !== -1) {
    uploadedFiles.value[fileIndex].deleted = true;
  }
};

const removeOriginalImage = (fileName) => {
  if (!deletedOriginalImages.value.includes(fileName)) {
    deletedOriginalImages.value.push(fileName);
  }
};

const moveImage = (displayId, direction) => {
  const currentIndex = combinedImages.value.findIndex(img => img.displayId === displayId);
  if (currentIndex === -1) return;
  
  let newIndex;
  if (direction === 'up' && currentIndex > 0) {
    newIndex = currentIndex - 1;
  } else if (direction === 'down' && currentIndex < combinedImages.value.length - 1) {
    newIndex = currentIndex + 1;
  } else {
    return;
  }
  
  // Swap items
  [combinedImages.value[currentIndex], combinedImages.value[newIndex]] = 
  [combinedImages.value[newIndex], combinedImages.value[currentIndex]];
  
  // Update display IDs
  combinedImages.value.forEach((img, index) => {
    img.displayId = index + 1;
  });
  
  // Update original arrays based on combined order
  updateOriginalArraysFromCombined();
  
  // Force reactivity update
  combinedImages.value = [...combinedImages.value];
};

const updateOriginalArraysFromCombined = () => {
  const originalImages = [];
  const uploadedFiles = [];
  
  combinedImages.value.forEach((img, index) => {
    if (img.type === 'original') {
      originalImages.push({
        ...img,
        sortOrder: index + 1,
        displayId: index + 1
      });
    } else if (img.type === 'uploaded') {
      uploadedFiles.push({
        ...img,
        id: uploadedFiles.length + 1,
        displayId: index + 1
      });
    }
  });
  
  // Update the original arrays
  originalImages.value = originalImages;
  uploadedFiles.value = uploadedFiles;
};

const updateCombinedImages = () => {
  const combined = [];
  
  // Add original images (excluding deleted ones)
  originalImages.value.forEach((img, index) => {
    if (!deletedOriginalImages.value.includes(img.fileName)) {
      combined.push({
        ...img,
        type: 'original',
        displayId: combined.length + 1
      });
    }
  });
  
  // Add new uploaded files
  uploadedFiles.value.forEach((file, index) => {
    if (!file.deleted) {
      combined.push({
        ...file,
        type: 'uploaded',
        displayId: combined.length + 1
      });
    }
  });
  
  combinedImages.value = combined;
};

// Drag and drop functions
const handleDragStart = (event, item) => {
  draggedItem.value = item;
  event.dataTransfer.effectAllowed = 'move';
  event.target.style.opacity = '0.5';
};

const handleDragEnd = (event) => {
  event.target.style.opacity = '1';
  draggedItem.value = null;
  dragOverItem.value = null;
};

const handleDragOver = (event, item) => {
  event.preventDefault();
  event.dataTransfer.dropEffect = 'move';
  
  if (draggedItem.value !== item) {
    dragOverItem.value = item;
  }
};

const handleDrop = (event, targetItem) => {
  event.preventDefault();
  
  if (!draggedItem.value || draggedItem.value === targetItem) return;
  
  const draggedIndex = combinedImages.value.findIndex(img => img.displayId === draggedItem.value.displayId);
  const targetIndex = combinedImages.value.findIndex(img => img.displayId === targetItem.displayId);
  
  if (draggedIndex !== -1 && targetIndex !== -1 && draggedIndex !== targetIndex) {
    // Move the dragged item to target position
    const [draggedImage] = combinedImages.value.splice(draggedIndex, 1);
    combinedImages.value.splice(targetIndex, 0, draggedImage);
    
    // Update display IDs
    combinedImages.value.forEach((img, index) => {
      img.displayId = index + 1;
    });
    
    // Update original arrays based on combined order
    updateOriginalArraysFromCombined();
    
    // Force reactivity update
    combinedImages.value = [...combinedImages.value];
  }
  
  // Clear drag state
  dragOverItem.value = null;
};

// Get active files (not deleted)
const activeFiles = computed(() => {
  return uploadedFiles.value.filter(file => !file.deleted);
});

// Get active original images (not deleted)
const activeOriginalImages = computed(() => {
  return originalImages.value.filter(img => !deletedOriginalImages.value.includes(img.fileName));
});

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
  if (!originalForm.value) return false;

  const current = normalizeForm(form.value);
  const original = normalizeForm(originalForm.value);

  // Check if form data has been modified
  const formDataChanged = JSON.stringify(current) !== JSON.stringify(original);
  
  // Check if images have been modified (including reordering, adding, removing)
  const imagesChanged = uploadedFiles.value.length > 0 || 
                       deletedOriginalImages.value.length > 0 ||
                       combinedImages.value.some((img, index) => {
                         if (img.type === 'original') {
                           // Check if original image order has changed
                           const originalIndex = originalForm.value._originalImagesOrder?.indexOf(img.fileName) || index;
                           return originalIndex !== index;
                         }
                         return false;
                       });
  
  return formDataChanged || imagesChanged;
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
  try {
    loading.value = true;
    error.value = null;
    
    // รอให้ brands ถูกโหลดเสร็จก่อน
    if (brands.value.length === 0) {
      await fetchBrands();
    }
    
    const data = await fetcher.saleitems.getSaleItemByIdV2(route.params.id);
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

    // Load existing images
    if (data.saleItemImages && data.saleItemImages.length > 0) {
      originalImages.value = data.saleItemImages.map((img, index) => ({
        fileName: img.fileName,
        imageUrl: img.imageUrl,
        sortOrder: img.sortOrder || index + 1,
        status: 'ONLINE'
      }));
      
      // Store original image count and order for change detection
      originalForm.value._originalImagesCount = originalImages.value.length;
      originalForm.value._originalImagesOrder = originalImages.value.map(img => img.fileName);
    } else {
      originalImages.value = [];
      originalForm.value._originalImagesCount = 0;
      originalForm.value._originalImagesOrder = [];
    }
    
    // Initialize deleted images list
    deletedOriginalImages.value = [];
    
    // Initialize combined images
    updateCombinedImages();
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
    goToSaleItemDetails();
  }
};

const goToSaleItemDetails = () => {
  router.push({ name: 'sale-item-details', params: { id: route.params.id } });
};

const updateSaleItem = async (id, payload, imageInfos = null, images = []) => {
  try {
    if (imageInfos || images.length > 0) {
      // Use v2 endpoint for image updates
      await fetcher.saleitems.updateSaleItemWithImagesV2(id, payload, imageInfos, images);
    } else {
      // Use v1 endpoint for data-only updates
      await fetcher.saleitems.updateSaleItem(id, payload);
    }
    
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
        id: parseInt(form.value.brand),
        name: brands.value.find(b => b.id.toString() === form.value.brand)?.name || ''
      }
    };

    // Prepare image information - remove deleted images and reorder them
    let imageInfos = [];
    let images = [];
    let orderCounter = 1;

    // Process each slot in order and remove gaps
    imageSlots.value.forEach((slot, slotIndex) => {
      if (slot && !slot.deleted) {
        if (slot.type === 'original') {
          // Original image that's still active
          imageInfos.push({
            fileName: slot.fileName,
            order: orderCounter,
            status: 'ONLINE'
          });
          orderCounter++;
        } else if (slot.type === 'uploaded') {
          // New uploaded image
          imageInfos.push({
            fileName: slot.name,
            order: orderCounter,
            status: 'NEW'
          });
          
          // Add file to images array
          if (slot.file) {
            images.push(slot.file);
          }
          orderCounter++;
        }
      }
    });
    
    // Add deleted original images with DELETE status
    deletedOriginalImages.value.forEach(fileName => {
      imageInfos.push({
        fileName: fileName,
        order: null,
        status: 'DELETE'
      });
    });

    // Only send imageInfos if there are any changes
    const finalImageInfos = imageInfos.length > 0 ? imageInfos : null;
    const finalImages = images.length > 0 ? images : [];

    await updateSaleItem(route.params.id, payload, finalImageInfos, finalImages);
    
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
  
  items.push({
    text: `${form.value.brand ? brands.value.find(b => b.id.toString() === form.value.brand)?.name : ''} ${form.value.model} ${form.value.ramGb}/${form.value.storageGb}GB ${form.value.color}`,
    route: `/sale-items/${route.params.id}`
  });
  
  return items;
});

onMounted(async () => {
  try {
    if (!uploadedFiles.value) {
      uploadedFiles.value = [];
    }
    if (!originalImages.value) {
      originalImages.value = [];
    }
    warningMessage.value = '';
    
    if (!brands.value) brands.value = [];
    if (!loading.value) loading.value = false;
    if (!error.value) error.value = null;
    
    await fetchBrands();
    await fetchSaleItem();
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
                    v-if="imageSlots[0].type === 'original'"
                    :src="imageSlots[0].imageUrl" 
                    :alt="imageSlots[0].fileName || 'Main image'"
                    class="w-full h-full object-cover rounded"
                    @error="console.error('Failed to load main image')"
                  />
                  <img 
                    v-else-if="imageSlots[0].type === 'uploaded' && imageSlots[0].file"
                    :src="createSafeObjectURL(imageSlots[0])" 
                    :alt="imageSlots[0].name || 'Main image'"
                    class="w-full h-full object-cover rounded"
                    @error="console.error('Failed to load main image')"
                  />
                  <!-- Delete button overlay -->
                  <button
                    @click="imageSlots[0].type === 'original' ? removeOriginalImage(imageSlots[0].fileName) : removeFile(imageSlots[0].id)"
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
                    v-if="slot.type === 'original'"
                    :src="slot.imageUrl" 
                    :alt="slot.fileName || 'Thumbnail'"
                    class="w-full h-full object-cover rounded"
                    @error="console.error('Failed to load thumbnail')"
                  />
                  <img 
                    v-else-if="slot.type === 'uploaded' && slot.file"
                    :src="createSafeObjectURL(slot)" 
                    :alt="slot.name || 'Thumbnail'"
                    class="w-full h-full object-cover rounded"
                    @error="console.error('Failed to load thumbnail')"
                  />
                  <!-- Delete button overlay -->
                  <button
                    @click="slot.type === 'original' ? removeOriginalImage(slot.fileName) : removeFile(slot.id)"
                    :id="`itbms-picture-slot${index + 1}-clear`"
                    class="absolute top-1 right-1 bg-red-500 hover:bg-red-600 text-white rounded-full w-4 h-4 flex items-center justify-center text-xs"
                    title="ลบรูป"
                  >
                    ×
                  </button>
                </div>
                <div v-else-if="slot && slot.deleted" class="w-full h-full relative">
                  <div class="w-full h-full bg-gray-200 flex items-center justify-center text-gray-500">
                    No Picture
                  </div>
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

              <!-- Active Images List -->
              <div v-if="(activeOriginalImages && activeOriginalImages.length > 0) || (activeFiles && activeFiles.length > 0)" class="mb-4">
                <div class="max-h-48 overflow-y-auto space-y-2 border border-gray-200 rounded p-2 bg-gray-50">
                  <!-- Original Images -->
                  <div 
                    v-for="img in activeOriginalImages" 
                    :key="`original-${img.fileName}`"
                    :id="`itbms-image-original-${img.fileName}`"
                    class="flex items-center justify-between p-3 rounded border bg-white shadow-sm"
                  >
                    <div class="flex items-center flex-1 min-w-0">
                      <!-- Thumbnail -->
                      <div class="w-12 h-12 mr-3 flex-shrink-0">
                        <img 
                          :src="img.imageUrl" 
                          :alt="img.fileName"
                          class="w-full h-full object-cover rounded border"
                          @error="console.error('Failed to load thumbnail')"
                        />
                      </div>
                      
                      <!-- File info -->
                      <div class="flex-1 min-w-0">
                        <div class="text-sm font-medium text-gray-700 truncate">
                          {{ img.fileName }}
                        </div>
                        <div class="text-xs text-gray-500">Original Image</div>
                      </div>
                    </div>
                    
                    <!-- Delete button -->
                    <button
                      @click="removeOriginalImage(img.fileName)"
                      :id="`itbms-image-original-${img.fileName}-clear`"
                      class="ml-2 text-red-500 hover:text-red-700 p-1 rounded-full hover:bg-red-100 transition-colors"
                      title="ลบรูปภาพ"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                      </svg>
                    </button>
                  </div>
                  
                  <!-- Uploaded Files -->
                  <div 
                    v-for="file in activeFiles" 
                    :key="`uploaded-${file.id}`"
                    :id="`itbms-image-uploaded-${file.id}`"
                    class="flex items-center justify-between p-3 rounded border bg-white shadow-sm"
                  >
                    <div class="flex items-center flex-1 min-w-0">
                      <!-- Thumbnail -->
                      <div class="w-12 h-12 mr-3 flex-shrink-0">
                        <img 
                          v-if="file.file"
                          :src="createSafeObjectURL(file)" 
                          :alt="file.name"
                          class="w-full h-full object-cover rounded border"
                          @error="console.error('Failed to load thumbnail')"
                        />
                        <div v-else class="w-full h-full bg-gray-200 rounded border flex items-center justify-center">
                          <svg class="w-6 h-6 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z" />
                          </svg>
                        </div>
                      </div>
                      
                      <!-- File info -->
                      <div class="flex-1 min-w-0">
                        <div class="text-sm font-medium text-gray-700 truncate">
                          {{ file.name || 'Unknown file' }}
                        </div>
                        <div class="text-xs text-gray-500">{{ file.size || 'Unknown size' }} (New)</div>
                      </div>
                    </div>
                    
                    <!-- Delete button -->
                    <button
                      @click="removeFile(file.id)"
                      :id="`itbms-image-uploaded-${file.id}-clear`"
                      class="ml-2 text-red-500 hover:text-red-700 p-1 rounded-full hover:bg-red-100 transition-colors"
                      title="ลบรูปภาพ"
                    >
                      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
                      </svg>
                    </button>
                    
                    <!-- Move buttons -->
                    <div class="flex ml-2 space-x-1">
                      <button
                        v-if="file.id > 1"
                        @click="moveFile(file.id, 'up')"
                        :id="`itbms-image-uploaded-${file.id}-up`"
                        class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100 transition-colors"
                        title="เลื่อนขึ้น"
                      >
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
                        </svg>
                      </button>
                      
                      <button
                        v-if="file.id < activeFiles.length"
                        @click="moveFile(file.id, 'down')"
                        :id="`itbms-image-uploaded-${file.id}-down`"
                        class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100 transition-colors"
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
              :disabled="!isFormValid || loading || !isFormChanged"
              :class="[
                !isFormValid || !isFormChanged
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
