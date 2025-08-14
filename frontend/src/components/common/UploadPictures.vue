<script setup>
import { ref, computed } from 'vue';

const isUploading = ref(false);
const uploadedFiles = ref([]);
const warningMessage = ref('');

const MAX_FILES = 4;
const MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB in bytes

const handleFileUpload = (event) => {
  const files = Array.from(event.target.files);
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
  
  if (validFiles.length === 0) return;
  
  isUploading.value = true;
  
  // Simulate upload process
  setTimeout(() => {
    console.log('Files selected:', validFiles);
    
    // Add new files to the list
    validFiles.forEach((file, index) => {
      const newId = uploadedFiles.value.length + 1;
      uploadedFiles.value.push({
        id: newId,
        name: file.name,
        size: `${(file.size / 1024).toFixed(1)} KB`,
        file: file
      });
    });
    
    isUploading.value = false;
  }, 1000);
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
  if (uploadedFiles.value.length >= MAX_FILES) {
    warningMessage.value = 'Maximum 4 pictures are allowed.';
    return;
  }
  document.getElementById('fileInput').click();
};

const canUploadMore = computed(() => {
  return uploadedFiles.value.length < MAX_FILES;
});
</script>

<template>
  <div class="w-full">
    <!-- Image Placeholders -->
    <div class="grid grid-cols-4 gap-2 mb-4">
      <div 
        v-for="n in 4" 
        :key="n" 
        class="aspect-square bg-gray-100 flex items-center justify-center text-xs text-gray-500 border border-gray-200 rounded"
      >
        No Picture
      </div>
    </div>

    <!-- Upload Button -->
    <button
      @click="openFileDialog"
      :disabled="isUploading || !canUploadMore"
      id="itbms-upload-button"
      class="w-full bg-orange-500 hover:bg-orange-600 disabled:bg-gray-400 text-white font-medium py-2 px-4 rounded-lg transition-colors flex items-center justify-center mb-4"
    >
      <svg v-if="!isUploading" class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 16a4 4 0 01-.88-7.903A5 5 0 1115.9 6L16 6a5 5 0 011 9.9M15 13l-3-3m0 0l-3 3m3-3v12" />
      </svg>
      <svg v-else class="animate-spin w-5 h-5 mr-2" fill="none" viewBox="0 0 24 24">
        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
      </svg>
      {{ isUploading ? 'Uploading...' : 'Upload Pictures' }}
    </button>

    <!-- Warning Message -->
    <div v-if="warningMessage" class="mb-4 p-2 bg-yellow-100 border border-yellow-400 text-yellow-700 rounded text-sm">
      {{ warningMessage }}
    </div>

    <!-- Hidden File Input -->
    <input
      id="fileInput"
      type="file"
      multiple
      accept="image/*"
      @change="handleFileUpload"
      class="hidden"
    />

    <!-- Uploaded Files List -->
    <div v-if="uploadedFiles.length > 0" class="space-y-2">
      <div 
        v-for="file in uploadedFiles" 
        :key="file.id"
        :id="`itbms-picture-file${file.id}`"
        class="flex items-center justify-between bg-gray-100 p-2 rounded border border-gray-200"
      >
        <!-- File Info -->
        <div class="flex-1">
          <div class="text-sm font-medium text-gray-700">{{ file.name }}</div>
          <div class="text-xs text-gray-500">{{ file.size }}</div>
        </div>
        
        <!-- Remove Button -->
        <button
          @click="removeFile(file.id)"
          :id="`itbms-picture-file${file.id}-clear`"
          class="ml-2 text-red-500 hover:text-red-700 p-1"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>
        
        <!-- Reorder Buttons -->
        <div class="flex ml-2">
          <!-- Up Arrow - Only show if not first file -->
          <button
            v-if="file.id > 1"
            @click="moveFile(file.id, 'up')"
            :id="`itbms-picture-file${file.id}-up`"
            class="text-gray-500 hover:text-gray-700 p-1"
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
            class="text-gray-500 hover:text-gray-700 p-1"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
            </svg>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
