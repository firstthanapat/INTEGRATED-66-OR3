<script setup>
import { ref, onMounted, computed, nextTick } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import LoadingSpinner from '@/components/common/LoadingSpinner.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';

const router = useRouter();
const route = useRoute();
const addCacheBust = (url) => {
  if (!url) return url;
  const sep = url.includes('?') ? '&' : '?';
  return `${url}${sep}v=${Date.now()}`;
};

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

// Track slot positions for original images (so originals can move between slots)
const originalSlotIndices = ref({});

// Create array of 4 slots (null for empty slots)
const imageSlots = computed(() => {
  const slots = new Array(MAX_FILES).fill(null);

  // Create a mapping of slot positions
  const slotMapping = new Array(MAX_FILES).fill(null);
  
  // First, place original images in their assigned positions (excluding deleted ones)
  originalImages.value.forEach((img, index) => {
    const assignedIndex = Number.isInteger(originalSlotIndices.value[img.fileName])
      ? originalSlotIndices.value[img.fileName]
      : index;
    if (assignedIndex < MAX_FILES) {
      const isDeleted = deletedOriginalImages.value.includes(img.fileName);
      
      // Only place non-deleted images in slots
      if (!isDeleted) {
        slotMapping[assignedIndex] = {
          ...img,
          type: 'original',
          displayId: assignedIndex + 1,
          slotIndex: assignedIndex,
          deleted: false
        };
      }
    }
  });
  
  // Then, place uploaded files in their assigned slots or available slots
  uploadedFiles.value.forEach((file) => {
    if (!file.deleted) {
      let targetSlot = file.slotIndex;
      
      // If no slot assigned, find first available slot
      if (targetSlot === undefined || targetSlot === null) {
        targetSlot = slotMapping.findIndex(slot => slot === null);
      }
      
      // If target slot is occupied, find next available
      if (targetSlot !== -1 && slotMapping[targetSlot] !== null) {
        targetSlot = slotMapping.findIndex(slot => slot === null);
      }
      
      if (targetSlot !== -1 && targetSlot < MAX_FILES) {
        slotMapping[targetSlot] = {
          ...file,
          type: 'uploaded',
          displayId: targetSlot + 1,
          deleted: false,
          replacingOriginal: file.replacingOriginal || false,
          replacingFileName: file.replacingFileName || null
        };
      }
    }
  });

  // Convert slotMapping to slots array
  slotMapping.forEach((slot, index) => {
    if (slot) {
      slots[index] = {
        ...slot,
        type: slot.type,
        id: slot.type === 'original' ? `original-${slot.fileName}` : slot.id,
        deleted: slot.deleted,
        slotIndex: index,
        displayId: index + 1
      };
    }
  });

  console.log('imageSlots computed:', slots.map(slot => slot ? `${slot.type}:${slot.type === 'original' ? slot.fileName : slot.name}` : 'null'));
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
const MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB per file (aligned with requirement)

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

    // Limit by remaining available slots
    if (files.length > availableSlots.value) {
      warningMessage.value = `Only ${availableSlots.value} slot(s) available. Uploading ${availableSlots.value} file(s) only.`;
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
       const isDuplicateInUploaded = uploadedFiles.value.some(existingFile => {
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
      
      const isDuplicateInOriginal = originalImages.value.some(originalImg => 
        !deletedOriginalImages.value.includes(originalImg.fileName) &&
        originalImg.fileName === file.name
      );
      
      if (isDuplicateInUploaded || isDuplicateInOriginal) {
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

    // Find available slots (null or deleted slots)
    const availableSlotIndices = [];
    imageSlots.value.forEach((slot, index) => {
      if (slot === null || slot.deleted) {
        availableSlotIndices.push(index);
      }
    });

    console.log('Available slots for upload:', availableSlotIndices);
    console.log('Deleted original images:', deletedOriginalImages.value);
    console.log('Original slot indices:', originalSlotIndices.value);

    // Add files to uploadedFiles array with proper slot assignment
    validFiles.forEach((file, idx) => {
      if (idx < availableSlotIndices.length) {
        const slotIndex = availableSlotIndices[idx];
        
        // Check if this slot was previously occupied by an original image (including deleted ones)
        const originalImageInSlot = originalImages.value.find(img => 
          originalSlotIndices.value[img.fileName] === slotIndex
        );
        
        // Also check if this slot corresponds to a deleted original image
        const deletedOriginalInSlot = deletedOriginalImages.value.find(fileName => {
          const originalImg = originalImages.value.find(img => img.fileName === fileName);
          return originalImg && originalSlotIndices.value[fileName] === slotIndex;
        });
        
        // Determine if this is a replacement and which original image is being replaced
        let isReplacing = false;
        let replacingFileName = null;
        
        if (originalImageInSlot && !originalImageInSlot.deleted) {
          // Replacing an active original image
          isReplacing = true;
          replacingFileName = originalImageInSlot.fileName;
        } else if (deletedOriginalInSlot) {
          // Replacing a deleted original image
          isReplacing = true;
          replacingFileName = deletedOriginalInSlot;
        }
        
        console.log(`File ${file.name} at slot ${slotIndex}:`, {
          originalImageInSlot: originalImageInSlot ? originalImageInSlot.fileName : null,
          deletedOriginalInSlot: deletedOriginalInSlot,
          isReplacing: isReplacing,
          replacingFileName: replacingFileName
        });
        
        console.log(`  Adding file to uploadedFiles:`, {
          id: (uploadedFiles.value.at(-1)?.id || 0) + 1,
          name: file.name,
          slotIndex: slotIndex,
          replacingOriginal: isReplacing,
          replacingFileName: replacingFileName
        });
        
        uploadedFiles.value.push({
          id: (uploadedFiles.value.at(-1)?.id || 0) + 1,
          name: file.name,
          size: `${(file.size / 1024).toFixed(1)} KB`,
          file: file,
          status: 'NEW',
          deleted: false,
          slotIndex: slotIndex, // Assign to specific slot
          replacingOriginal: isReplacing,
          replacingFileName: replacingFileName
        });
      }
    });

    event.target.value = '';
    updateCombinedImages();
  } catch (error) {
    console.error('Error in handleFileUpload:', error);
    warningMessage.value = 'Error uploading files. Please try again.';
  }
};

const removeFile = (fileId) => {
  const fileIndex = uploadedFiles.value.findIndex(f => f.id === fileId);
  if (fileIndex !== -1) {
    uploadedFiles.value[fileIndex].deleted = true;
    // Update combined images immediately after file removal
    updateCombinedImages();
  }
};

const removeOriginalImage = (fileName) => {
  if (!deletedOriginalImages.value.includes(fileName)) {
    deletedOriginalImages.value.push(fileName);
    // Update combined images immediately after original image removal
    updateCombinedImages();
  }
};

const moveImage = (displayId, direction) => {
  console.log('moveImage called:', { displayId, direction });
  
  // Find the current image in imageSlots (visual grid)
  const currentSlotIndex = imageSlots.value.findIndex(slot => 
    slot && !slot.deleted && slot.displayId === displayId
  );
  if (currentSlotIndex === -1) {
    console.log('Current image not found');
    return;
  }

  // Find target slot (including empty slots)
  let targetSlotIndex;
  if (direction === 'up' && currentSlotIndex > 0) {
    targetSlotIndex = currentSlotIndex - 1;
  } else if (direction === 'down' && currentSlotIndex < MAX_FILES - 1) {
    targetSlotIndex = currentSlotIndex + 1;
  } else {
    console.log('Invalid direction or boundary');
    return;
  }

  const currentImage = imageSlots.value[currentSlotIndex];
  const targetSlot = imageSlots.value[targetSlotIndex];

  console.log('Move operation:', {
    currentSlotIndex,
    targetSlotIndex,
    currentImage: currentImage ? `${currentImage.type}:${currentImage.type === 'original' ? currentImage.fileName : currentImage.name}` : 'null',
    targetSlot: targetSlot ? `${targetSlot.type}:${targetSlot.type === 'original' ? targetSlot.fileName : targetSlot.name}` : 'null'
  });

  // Helper to update uploaded file by id
  const findUploadedIdx = (id) => uploadedFiles.value.findIndex(f => f.id === id);

  if (currentImage.type === 'uploaded') {
    const a = findUploadedIdx(currentImage.id);
    if (a === -1) return;
    
    if (targetSlot && !targetSlot.deleted) {
      // Target slot is occupied, swap
      if (targetSlot.type === 'uploaded') {
        const b = findUploadedIdx(targetSlot.id);
        if (b === -1) return;
        const old = uploadedFiles.value[a].slotIndex;
        uploadedFiles.value[a].slotIndex = uploadedFiles.value[b].slotIndex;
        uploadedFiles.value[b].slotIndex = old;
        console.log('Swapped uploaded files:', { a, b, oldSlot: old, newSlot: uploadedFiles.value[a].slotIndex });
      } else if (targetSlot.type === 'original') {
        // Swap uploaded with original
        const targetOrigKey = targetSlot.fileName;
        const oldUploadedSlot = uploadedFiles.value[a].slotIndex;
        const oldOriginalSlot = originalSlotIndices.value[targetOrigKey] ?? targetSlotIndex;
        
        uploadedFiles.value[a].slotIndex = oldOriginalSlot;
        originalSlotIndices.value[targetOrigKey] = oldUploadedSlot;
        console.log('Swapped uploaded with original:', { 
          uploadedSlot: oldUploadedSlot, 
          originalSlot: oldOriginalSlot,
          targetOrigKey 
        });
      }
    } else {
      // Target slot is empty or deleted, move there
      uploadedFiles.value[a].slotIndex = targetSlotIndex;
      console.log('Moved uploaded to empty slot:', { from: currentSlotIndex, to: targetSlotIndex });
    }
  } else if (currentImage.type === 'original') {
    const currentOrigKey = currentImage.fileName;
    
    if (targetSlot && !targetSlot.deleted) {
      // Target slot is occupied, swap
      if (targetSlot.type === 'original') {
        const targetOrigKey = targetSlot.fileName;
        const old = originalSlotIndices.value[currentOrigKey] ?? currentSlotIndex;
        originalSlotIndices.value[currentOrigKey] = originalSlotIndices.value[targetOrigKey] ?? targetSlotIndex;
        originalSlotIndices.value[targetOrigKey] = old;
        console.log('Swapped original images:', { 
          currentOrigKey, 
          targetOrigKey, 
          oldSlot: old, 
          newSlot: originalSlotIndices.value[currentOrigKey] 
        });
      } else if (targetSlot.type === 'uploaded') {
        // Swap original with uploaded
        const b = findUploadedIdx(targetSlot.id);
        if (b !== -1) {
          const oldOriginalSlot = originalSlotIndices.value[currentOrigKey] ?? currentSlotIndex;
          const oldUploadedSlot = uploadedFiles.value[b].slotIndex;
          
          originalSlotIndices.value[currentOrigKey] = oldUploadedSlot;
          uploadedFiles.value[b].slotIndex = oldOriginalSlot;
          console.log('Swapped original with uploaded:', { 
            originalSlot: oldOriginalSlot, 
            uploadedSlot: oldUploadedSlot,
            currentOrigKey 
          });
        }
      }
    } else {
      // Target slot is empty or deleted, move there
      originalSlotIndices.value[currentOrigKey] = targetSlotIndex;
      console.log('Moved original to empty slot:', { from: currentSlotIndex, to: targetSlotIndex, currentOrigKey });
    }
  }

  console.log('Before updateCombinedImages:', {
    originalSlotIndices: { ...originalSlotIndices.value },
    uploadedFiles: uploadedFiles.value.map(f => ({ id: f.id, slotIndex: f.slotIndex }))
  });

  nextTick(() => {
    updateCombinedImages();
  });
};





const updateCombinedImages = () => {
  console.log('updateCombinedImages called');
  console.log('Input state:', {
    originalImages: originalImages.value.map(img => ({ fileName: img.fileName, slotIndex: originalSlotIndices.value[img.fileName] })),
    uploadedFiles: uploadedFiles.value.map(f => ({ id: f.id, slotIndex: f.slotIndex, deleted: f.deleted })),
    deletedOriginalImages: deletedOriginalImages.value
  });
  
  // Create array of 4 slots
  const slots = new Array(MAX_FILES).fill(null);
  
  // First, place original images in their assigned positions (including deleted ones)
  originalImages.value.forEach((img, index) => {
    const assignedIndex = Number.isInteger(originalSlotIndices.value[img.fileName])
      ? originalSlotIndices.value[img.fileName]
      : index;
    if (assignedIndex < MAX_FILES) {
      const isDeleted = deletedOriginalImages.value.includes(img.fileName);
      
      // Only place non-deleted images in slots
      if (!isDeleted) {
        slots[assignedIndex] = {
          ...img,
          type: 'original',
          displayId: assignedIndex + 1,
          slotIndex: assignedIndex,
          deleted: false
        };
        console.log(`Placed original ${img.fileName} at slot ${assignedIndex}`);
      } else {
        console.log(`Skipped deleted original ${img.fileName} at slot ${assignedIndex}`);
      }
    }
  });
  
  // Then, place uploaded files in their assigned slots or available slots
  uploadedFiles.value.forEach((file) => {
    if (!file.deleted) {
      let targetSlot = file.slotIndex;
      
      // If no slot assigned, find first available slot
      if (targetSlot === undefined || targetSlot === null) {
        targetSlot = slots.findIndex(slot => slot === null);
      }
      
      // If target slot is occupied, find next available
      if (targetSlot !== -1 && slots[targetSlot] !== null) {
        targetSlot = slots.findIndex(slot => slot === null);
      }
      
      if (targetSlot !== -1 && targetSlot < MAX_FILES) {
        slots[targetSlot] = {
          ...file,
          type: 'uploaded',
          displayId: targetSlot + 1,
          deleted: false,
          slotIndex: targetSlot,
          replacingOriginal: file.replacingOriginal || false,
          replacingFileName: file.replacingFileName || null
        };
        console.log(`Placed uploaded ${file.name} at slot ${targetSlot}`);
      }
    }
  });
  
  console.log('Final slots:', slots.map(slot => slot ? `${slot.type}:${slot.type === 'original' ? slot.fileName : slot.name}` : 'null'));
  
  // Convert slots array to combined array (remove null entries)
  const combined = slots.filter(slot => slot !== null);
  combinedImages.value = combined;
  
  // Force reactivity update for imageSlots computed property
  nextTick(() => {
    // Force reactivity by triggering a reactive update
    combinedImages.value = [...combinedImages.value];
  });
};

const updateOriginalArraysFromCombined = () => {
  console.log('updateOriginalArraysFromCombined called');
  console.log('Current imageSlots:', imageSlots.value.map(slot => slot ? `${slot.type}:${slot.type === 'original' ? slot.fileName : slot.name}` : 'null'));
  
  const newOriginalImages = [];
  const newUploadedFiles = [];
  
  // Get all non-deleted images from imageSlots (visual order)
  const activeImages = imageSlots.value
    .filter(slot => slot && !slot.deleted)
    .map((slot, index) => ({
      ...slot,
      displayId: index + 1
    }));
  
  console.log('Active images from imageSlots:', activeImages.map(img => `${img.type}:${img.type === 'original' ? img.fileName : img.name}`));
  
  // Preserve visual order by maintaining the sequence
  let originalIndex = 0;
  let uploadedIndex = 0;
  
  activeImages.forEach((img) => {
    if (img.type === 'original') {
      newOriginalImages.push({
        ...img,
        sortOrder: originalIndex + 1,
        displayId: originalIndex + 1
      });
      originalIndex++;
    } else if (img.type === 'uploaded') {
      newUploadedFiles.push({
        ...img,
        id: uploadedIndex + 1,
        displayId: uploadedIndex + 1,
        replacingOriginal: img.replacingOriginal || false,
        replacingFileName: img.replacingFileName || null
      });
      uploadedIndex++;
    }
  });
  
  console.log('Separated arrays:', {
    newOriginalImages: newOriginalImages.map(img => img.fileName),
    newUploadedFiles: newUploadedFiles.map(f => f.name)
  });
  
  // Update the original arrays
  originalImages.value = newOriginalImages;
  uploadedFiles.value = newUploadedFiles;
  
  // Reset slot indices to match visual order (not separated order)
  originalSlotIndices.value = {};
  uploadedFiles.value.forEach((file, idx) => {
    file.slotIndex = idx;
  });
  
  // Map original images to their visual positions
  activeImages.forEach((img, visualIndex) => {
    if (img.type === 'original') {
      originalSlotIndices.value[img.fileName] = visualIndex;
    }
  });
  
  console.log('Updated arrays:', {
    originalImages: originalImages.value.map(img => img.fileName),
    uploadedFiles: uploadedFiles.value.map(f => f.name),
    originalSlotIndices: originalSlotIndices.value
  });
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
  
  // Find the dragged and target items in imageSlots
  const draggedSlotIndex = imageSlots.value.findIndex(slot => 
    slot && !slot.deleted && slot.displayId === draggedItem.value.displayId
  );
  const targetSlotIndex = imageSlots.value.findIndex(slot => 
    slot && !slot.deleted && slot.displayId === targetItem.displayId
  );
  
  if (draggedSlotIndex !== -1 && targetSlotIndex !== -1 && draggedSlotIndex !== targetSlotIndex) {
    // Get the dragged and target images
    const draggedImage = imageSlots.value[draggedSlotIndex];
    const targetSlot = imageSlots.value[targetSlotIndex];
    
    // Helper to update uploaded file by id
    const findUploadedIdx = (id) => uploadedFiles.value.findIndex(f => f.id === id);
    
    // Handle the move/swap similar to moveImage
    if (draggedImage.type === 'original') {
      const currentOrigKey = draggedImage.fileName;
      
      if (targetSlot && !targetSlot.deleted) {
        // Target slot is occupied, swap
        if (targetSlot.type === 'original') {
          const targetOrigKey = targetSlot.fileName;
          const old = originalSlotIndices.value[currentOrigKey] ?? draggedSlotIndex;
          originalSlotIndices.value[currentOrigKey] = originalSlotIndices.value[targetOrigKey] ?? targetSlotIndex;
          originalSlotIndices.value[targetOrigKey] = old;
        } else if (targetSlot.type === 'uploaded') {
          // Swap original with uploaded
          const b = findUploadedIdx(targetSlot.id);
          if (b !== -1) {
            const oldOriginalSlot = originalSlotIndices.value[currentOrigKey] ?? draggedSlotIndex;
            const oldUploadedSlot = uploadedFiles.value[b].slotIndex;
            
            originalSlotIndices.value[currentOrigKey] = oldUploadedSlot;
            uploadedFiles.value[b].slotIndex = oldOriginalSlot;
          }
        }
      } else {
        // Target slot is empty or deleted, move there
        originalSlotIndices.value[currentOrigKey] = targetSlotIndex;
      }
    } else if (draggedImage.type === 'uploaded') {
      const a = findUploadedIdx(draggedImage.id);
      if (a === -1) return;
      
      if (targetSlot && !targetSlot.deleted) {
        // Target slot is occupied, swap
        if (targetSlot.type === 'uploaded') {
          const b = findUploadedIdx(targetSlot.id);
          if (b === -1) return;
          const old = uploadedFiles.value[a].slotIndex;
          uploadedFiles.value[a].slotIndex = uploadedFiles.value[b].slotIndex;
          uploadedFiles.value[b].slotIndex = old;
        } else if (targetSlot.type === 'original') {
          // Swap uploaded with original
          const targetOrigKey = targetSlot.fileName;
          const oldUploadedSlot = uploadedFiles.value[a].slotIndex;
          const oldOriginalSlot = originalSlotIndices.value[targetOrigKey] ?? targetSlotIndex;
          
          uploadedFiles.value[a].slotIndex = oldOriginalSlot;
          originalSlotIndices.value[targetOrigKey] = oldUploadedSlot;
        }
      } else {
        // Target slot is empty or deleted, move there
        uploadedFiles.value[a].slotIndex = targetSlotIndex;
      }
    }
    
    // Force reactivity update
    nextTick(() => {
      updateCombinedImages();
    });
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

  const formDataChanged = JSON.stringify(current) !== JSON.stringify(original);

  // Images changed if:
  // - there are any newly uploaded files (not deleted)
  // - there are any deletions of original images
  // - the order of images differs from the original order
  const hasNewUploads = uploadedFiles.value.some(f => !f.deleted);
  const hasDeletions = deletedOriginalImages.value.length > 0;
  
  // Check if order changed by comparing current visual order with original order
  let orderChanged = false;
  if (originalForm.value._originalImagesOrder && originalForm.value._originalImagesOrder.length > 0) {
    // Build current order of all images (excluding deleted)
    const currentOrder = imageSlots.value
      .filter(slot => slot && !slot.deleted)
      .map(slot => slot.type === 'original' ? slot.fileName : slot.name);
    
    // Compare with original order (only original images)
    const originalOrder = originalForm.value._originalImagesOrder;
    
    // Check if any original images are in different positions
    const originalImagesInCurrentOrder = currentOrder.filter(name => 
      originalOrder.includes(name)
    );
    
    orderChanged = JSON.stringify(originalImagesInCurrentOrder) !== JSON.stringify(originalOrder);
  }

  const imagesChanged = hasNewUploads || hasDeletions || orderChanged;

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
        imageUrl: addCacheBust(img.imageUrl),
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
    // Initialize original slot positions mapping
    originalSlotIndices.value = {};
    originalImages.value.forEach((img, idx) => {
      if (idx < MAX_FILES) originalSlotIndices.value[img.fileName] = idx;
    });
    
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
    // Data-only updates (images managed elsewhere)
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

const urlToFile = async (url, filename, mimeType) => {
  const res = await fetch(url);
  const blob = await res.blob();
  return new File([blob], filename, { type: mimeType || blob.type || 'application/octet-stream' });
};

const buildOrderedFilesIncludingOriginals = async () => {
  // First, update the arrays to remove deleted items and reorder
  updateOriginalArraysFromCombined();
  
  // Build the final images array in the correct visual order for the new backend structure
  const finalImages = [];
  
  // Debug: Log the current imageSlots state
  console.log('Current imageSlots state:', imageSlots.value.map((slot, index) => 
    slot ? `${index}: ${slot.type}:${slot.type === 'original' ? slot.fileName : slot.name} (deleted: ${slot.deleted})` : `${index}: null`
  ));
  
  // Process each slot in order (0, 1, 2, 3) to preserve actual positions
  imageSlots.value.forEach((slot, slotIndex) => {
    console.log(`Processing slot ${slotIndex}:`, slot ? `${slot.type}:${slot.type === 'original' ? slot.fileName : slot.name} (deleted: ${slot.deleted})` : 'null');
    
    if (slot && !slot.deleted) {
      const visualOrder = slotIndex + 1; // Actual slot position (1-based)
      console.log(`  Slot ${slotIndex} is active, visualOrder = ${visualOrder}`);
      
      if (slot.type === 'original') {
        // For original images, use the slot position directly
        console.log(`  Original image ${slot.fileName}: visualOrder = ${visualOrder}`);
        
        // Original images are kept as-is
        finalImages.push({
          ...slot,
          type: 'original',
          deleted: false,
          visualOrder: visualOrder,
          slotIndex: slotIndex
        });
      } else if (slot.type === 'uploaded' && slot.file) {
        console.log(`  Uploaded file ${slot.name}: visualOrder = ${visualOrder}, replacingOriginal = ${slot.replacingOriginal}, replacingFileName = ${slot.replacingFileName}`);
        
        // Uploaded files need to be included with replace information
        finalImages.push({
          ...slot,
          type: 'uploaded',
          deleted: false,
          replacingOriginal: slot.replacingOriginal || false,
          replacingFileName: slot.replacingFileName || null,
          visualOrder: visualOrder, // Use the actual slot position
          slotIndex: slotIndex
        });
      }
    } else {
      console.log(`  Slot ${slotIndex} is empty or deleted, skipping`);
    }
  });
  
  console.log('Building final images in slot order:', finalImages.map(img => `${img.type}:${img.type === 'original' ? img.fileName : img.name} at slot ${img.slotIndex} (visualOrder: ${img.visualOrder})`));
  
  console.log('Final images for backend:', finalImages.map(img => `${img.type}:${img.type === 'original' ? img.fileName : img.name} at position ${img.visualOrder}`));
  console.log('Uploaded files with replace info:', finalImages.filter(img => img.type === 'uploaded').map(img => ({
    name: img.name,
    replacingOriginal: img.replacingOriginal,
    replacingFileName: img.replacingFileName,
    visualOrder: img.visualOrder
  })));
  
  return finalImages;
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

    const orderedImages = await buildOrderedFilesIncludingOriginals();
    
    // Check if there are any changes (form data or images)
    const hasImageChanges = orderedImages.length > 0 || deletedOriginalImages.value.length > 0;
    
    if (hasImageChanges) {
      // Use the new v2 endpoint with image update requests
      await fetcher.saleitems.updateSaleItemWithImagesV2(route.params.id, payload, orderedImages, deletedOriginalImages.value);
    } else {
      // Use the old JSON-only endpoint if no image changes
      await updateSaleItem(route.params.id, payload, null, []);
    }
    
    // redirect like JSON update branch
    if (route.query.from === 'list') {
      router.push({ 
        path: '/sale-items/list', 
        query: { message: 'The sale item has been updated.' } 
      });
    } else {
      router.push({ 
        name: 'sale-item-details', 
        params: { id: route.params.id }, 
        query: { message: 'The sale item has been updated.' } 
      });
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
                    v-if="imageSlots[0].type === 'original' && !imageSlots[0].deleted"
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
                    v-if="slot.type === 'original' && !slot.deleted"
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
               <div class="mb-4">
                 <div v-if="combinedImages && combinedImages.filter(img => !img.deleted).length > 0" class="max-h-48 overflow-y-auto space-y-2 border border-gray-200 rounded p-2 bg-gray-50">
                   <!-- Combined Images List -->
                   <div 
                     v-for="img in combinedImages.filter(img => !img.deleted)" 
                     :key="`${img.type}-${img.type === 'original' ? img.fileName : img.id}`"
                     :id="`itbms-image-${img.type}-${img.type === 'original' ? img.fileName : img.id}`"
                     class="flex items-center justify-between p-3 rounded border bg-white shadow-sm"
                   >
                    <div class="flex items-center flex-1 min-w-0">
                      <!-- Thumbnail -->
                      <div class="w-12 h-12 mr-3 flex-shrink-0">
                        <img 
                          v-if="img.type === 'original'"
                          :src="img.imageUrl" 
                          :alt="img.fileName"
                          class="w-full h-full object-cover rounded border"
                          @error="console.error('Failed to load thumbnail')"
                        />
                        <img 
                          v-else-if="img.type === 'uploaded' && img.file"
                          :src="createSafeObjectURL(img)" 
                          :alt="img.name"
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
                          {{ img.type === 'original' ? img.fileName : (img.name || 'Unknown file') }}
                        </div>
                        <div class="text-xs text-gray-500">
                          {{ img.type === 'original' ? 'Original Image' : (img.size || 'Unknown size') + ' (New)' }}
                        </div>
                      </div>
                    </div>
                    
                    <!-- Delete button -->
                    <button
                      @click="img.type === 'original' ? removeOriginalImage(img.fileName) : removeFile(img.id)"
                      :id="`itbms-image-${img.type}-${img.type === 'original' ? img.fileName : img.id}-clear`"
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
                        v-if="img.displayId > 1"
                        @click="moveImage(img.displayId, 'up')"
                        :id="`itbms-image-${img.type}-${img.type === 'original' ? img.fileName : img.id}-up`"
                        class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100 transition-colors"
                        title="เลื่อนขึ้น"
                      >
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
                        </svg>
                      </button>
                      <button
                        v-else
                        class="text-gray-300 p-1 rounded cursor-not-allowed"
                        title="ไม่สามารถเลื่อนขึ้นได้"
                        disabled
                      >
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 15l7-7 7 7" />
                        </svg>
                      </button>
                      
                      <button
                        v-if="img.displayId < MAX_FILES"
                        @click="moveImage(img.displayId, 'down')"
                        :id="`itbms-image-${img.type}-${img.type === 'original' ? img.fileName : img.id}-down`"
                        class="text-gray-500 hover:text-gray-700 p-1 rounded hover:bg-gray-100 transition-colors"
                        title="เลื่อนลง"
                      >
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                        </svg>
                      </button>
                      <button
                        v-else
                        class="text-gray-300 p-1 rounded cursor-not-allowed"
                        title="ไม่สามารถเลื่อนลงได้"
                        disabled
                      >
                        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
                        </svg>
                      </button>
                    </div>
                  </div>
                </div>
                <div v-else class="text-center py-4 text-gray-500 border border-gray-200 rounded bg-gray-50">
                  ไม่มีรูปภาพที่อัพโหลด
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
