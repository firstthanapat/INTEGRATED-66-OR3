<script setup>
import { ref, computed } from 'vue';

const isUploading = ref(false);
const uploadedFiles = ref([]);
const warningMessage = ref('');

const MAX_FILES = 4;
const MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB in bytes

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

const handleFileUpload = (event) => {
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
  
  isUploading.value = true;
  
  // Simulate upload process
  setTimeout(() => {
    console.log('Files selected:', validFiles);
    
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
  if (uploadedFiles.value.length >= MAX_FILES) {
    warningMessage.value = 'Maximum 4 pictures are allowed.';
    return;
  }
  document.getElementById('fileInput').click();
};

const canUploadMore = computed(() => {
  return uploadedFiles.value.length < MAX_FILES;
});

// Get the position of a file in the image slots
const getFileSlotPosition = (fileId) => {
  return imageSlots.value.findIndex(slot => slot && slot.id === fileId && !slot.deleted);
};
</script>

<template>
  <div class="w-full">
    <!-- Main image display (first slot) -->
    <div class="w-full aspect-square bg-gray-100 flex items-center justify-center text-gray-500 border border-gray-200 rounded relative mb-4">
      <div v-if="imageSlots[0] && !imageSlots[0].deleted" class="w-full h-full">
        <img 
          :src="imageSlots[0].file ? URL.createObjectURL(imageSlots[0].file) : ''" 
          :alt="imageSlots[0].name || 'Thumbnail'"
          class="w-full h-full object-cover rounded"
          @error="console.error('Failed to load thumbnail')"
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
    <div class="grid grid-cols-4 gap-2 mb-4">
      <div 
        v-for="(slot, index) in imageSlots" 
        :key="index" 
        class="aspect-square bg-gray-100 flex items-center justify-center text-xs text-gray-500 border border-gray-200 rounded relative"
      >
        <div v-if="slot && !slot.deleted" class="w-full h-full">
          <img 
            :src="slot.file ? URL.createObjectURL(slot.file) : ''" 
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
          <!-- Up Arrow - Only show if not first slot -->
          <button
            v-if="getFileSlotPosition(file.id) > 0"
            @click="moveFile(file.id, 'up')"
            :id="`itbms-picture-file${file.id}-up`"
            class="text-gray-500 hover:text-gray-700 p-1"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
            </svg>
          </button>
          
          <!-- Down Arrow - Only show if not last slot -->
          <button
            v-if="getFileSlotPosition(file.id) < MAX_FILES - 1"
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
