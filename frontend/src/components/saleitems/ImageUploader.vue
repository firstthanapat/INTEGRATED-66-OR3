<script setup>
import { ref, computed } from 'vue';

const props = defineProps({
  images: {
    type: Array,
    default: () => []
  },
  maxImages: {
    type: Number,
    default: 4
  },
  disabled: {
    type: Boolean,
    default: false
  },
  saleItemId: {
    type: Number,
    required: true
  }
});

const emit = defineEmits(['update:images', 'error']);

const fileInput = ref(null);
const uploading = ref(false);

const uploadedImages = computed({
  get: () => props.images,
  set: (value) => emit('update:images', value)
});

const handleFileUpload = async (event) => {
  const files = Array.from(event.target.files);
  const imageFiles = files.filter(file => file.type.startsWith('image/'));
  
  // Validate file size (2MB max)
  const validFiles = imageFiles.filter(file => file.size <= 2 * 1024 * 1024);
  
  if (validFiles.length !== imageFiles.length) {
    emit('error', 'Some files exceed 2MB limit');
    return;
  }
  
  if (uploadedImages.value.length + validFiles.length > props.maxImages) {
    emit('error', 'Maximum 4 pictures are allowed.');
    return;
  }
  
  try {
    uploading.value = true;
    const response = await SaleItemImageAPI.uploadImages(props.saleItemId, validFiles);
    emit('update:images', response);
  } catch (error) {
    console.error('Upload error:', error);
    emit('error', error.response?.data?.message || 'Failed to upload images');
  } finally {
    uploading.value = false;
    event.target.value = '';
  }
};

const removeImage = async (imageId) => {
  try {
    await SaleItemImageAPI.deleteImage(imageId);
    const newImages = uploadedImages.value.filter(img => img.id !== imageId);
    emit('update:images', newImages);
  } catch (error) {
    console.error('Delete error:', error);
    emit('error', 'Failed to delete image');
  }
};

const moveImage = async (imageId, direction) => {
  try {
    await SaleItemImageAPI.moveImage(imageId, direction);
    // Refresh images after move
    const response = await SaleItemImageAPI.getImages(props.saleItemId);
    emit('update:images', response);
  } catch (error) {
    console.error('Move error:', error);
    emit('error', 'Failed to move image');
  }
};

const triggerFileInput = () => {
  fileInput.value.click();
};

const canUploadMore = computed(() => {
  return uploadedImages.value.length < props.maxImages && !props.disabled && !uploading.value;
});

const buttonText = computed(() => {
  if (uploading.value) {
    return 'Uploading...';
  }
  if (uploadedImages.value.length >= props.maxImages) {
    return `Maximum ${props.maxImages} images`;
  }
  return 'Upload Pictures';
});
</script>

<template>
  <div class="image-uploader">
    <!-- Main image display -->
    <div v-if="uploadedImages.length > 0" class="w-full aspect-square bg-gray-200 flex items-center justify-center mb-4">
      <img :src="uploadedImages[0].presignedUrl" alt="Main image" class="w-full h-full object-contain" />
    </div>
    <div v-else class="w-full aspect-square bg-gray-200 flex items-center justify-center text-gray-500 mb-4">
      <span>No Picture</span>
    </div>
    
    <!-- Thumbnail images (top row) -->
    <div class="flex justify-center gap-4 mb-4">
      <div v-for="(image, index) in uploadedImages" :key="image.id" class="w-20 h-20 bg-gray-200 flex items-center justify-center border-2 border-gray-300 rounded">
        <img 
          :src="image.presignedUrl" 
          class="w-full h-full object-contain" 
        />
      </div>
      <div v-for="n in (maxImages - uploadedImages.length)" :key="`empty-${n}`" class="w-20 h-20 bg-gray-100 flex items-center justify-center text-xs text-gray-500 border-2 border-dashed border-gray-300 rounded">
        No Picture
      </div>
    </div>
    
    <!-- Upload button -->
    <div class="mb-4">
      <input 
        ref="fileInput"
        type="file" 
        accept="image/*" 
        multiple 
        @change="handleFileUpload"
        class="hidden"
      />
      <button 
        type="button"
        @click="triggerFileInput"
        class="itbms-upload-button w-full px-4 py-2 bg-orange-500 text-white rounded-md hover:bg-orange-600 focus:outline-none focus:ring-2 focus:ring-orange-500 focus:ring-offset-2 transition-colors disabled:bg-gray-300 disabled:cursor-not-allowed"
        :disabled="!canUploadMore"
      >
        {{ buttonText }}
      </button>
    </div>
    
    <!-- File list -->
    <div class="space-y-2">
      <div v-for="(image, index) in uploadedImages" :key="image.id" class="flex items-center justify-between p-2 bg-gray-50 rounded border">
        <span class="itbms-picture-file" :class="`itbms-picture-file${index + 1}`">
          {{ image.originalFileName }}
        </span>
        <div class="flex items-center space-x-2">
          <button 
            @click="removeImage(image.id)"
            class="itbms-picture-file-clear text-red-500 hover:text-red-700 text-sm"
            :class="`itbms-picture-file${index + 1}-clear`"
          >
            ×
          </button>
          <div class="flex flex-col space-y-1">
            <button 
              v-if="index > 0"
              @click="moveImage(image.id, 'up')"
              class="itbms-picture-file-up text-gray-500 hover:text-gray-700 text-xs"
              :class="`itbms-picture-file${index + 1}-up`"
            >
              ↑
            </button>
            <button 
              v-if="index < uploadedImages.length - 1"
              @click="moveImage(image.id, 'down')"
              class="itbms-picture-file-down text-gray-500 hover:text-gray-700 text-xs"
              :class="`itbms-picture-file${index + 1}-down`"
            >
              ↓
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template> 