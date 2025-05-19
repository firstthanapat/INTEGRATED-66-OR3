<script setup>
import { defineProps, defineEmits } from 'vue';
import { computed, ref, watch, onMounted } from 'vue';

const props = defineProps({
  formData: {
    type: Object,
    required: true
  },
  isLoading: {
    type: Boolean,
    default: false
  },
  error: {
    type: String,
    default: null
  }
});

const emit = defineEmits(['update:formData', 'submit', 'cancel']);

// Store original values
const originalValues = ref(null);

// Initialize original values when component is mounted
onMounted(() => {
  originalValues.value = {
    name: props.formData.name,
    websiteUrl: props.formData.websiteUrl,
    countryOfOrigin: props.formData.countryOfOrigin,
    isActive: props.formData.isActive
  };
});

const hasChanges = computed(() => {
  if (!originalValues.value) return false;
  
  return (
    props.formData.name !== originalValues.value.name ||
    props.formData.websiteUrl !== originalValues.value.websiteUrl ||
    props.formData.countryOfOrigin !== originalValues.value.countryOfOrigin ||
    props.formData.isActive !== originalValues.value.isActive
  );
});

const isFormValid = computed(() => {
  return props.formData.name && props.formData.name.trim() !== '' && hasChanges.value;
});

const updateFormData = (field, value) => {
  emit('update:formData', { ...props.formData, [field]: value });
};

const handleBlur = (field) => {
  const trimmedValue = props.formData[field]?.trim() || '';
  updateFormData(field, trimmedValue);
};

const handleSubmit = () => {
  // Trim all text fields before submitting
  const trimmedFormData = {
    ...props.formData,
    name: props.formData.name?.trim() || '',
    websiteUrl: props.formData.websiteUrl?.trim() || '',
    countryOfOrigin: props.formData.countryOfOrigin?.trim() || '',
    isActive: props.formData.isActive
  };
  emit('update:formData', trimmedFormData);
  emit('submit');
};

const handleCancel = () => {
  emit('cancel');
};
</script>

<template>
  <!-- Error Message -->
  <div v-if="error" class="mb-6 bg-red-50 border-l-4 border-red-500 p-4">
    <div class="flex">
      <div class="flex-shrink-0">
        <svg class="h-5 w-5 text-red-400" viewBox="0 0 20 20" fill="currentColor">
          <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd" />
        </svg>
      </div>
      <div class="ml-3">
        <p class="text-sm text-red-700 itbms-message">{{ error }}</p>
      </div>
    </div>
  </div>

  <!-- Form -->
  <form @submit.prevent="handleSubmit">
    <div class="bg-white p-8 rounded-xl shadow-lg border border-blue-200">
      <div class="space-y-6">
        <div>
          <label for="name" class="block text-sm font-medium text-blue-800 mb-1">
            Brand Name<span class="text-red-500">*</span>
          </label>
          <input
            type="text"
            id="name"
            :value="formData.name"
            @input="updateFormData('name', $event.target.value)"
            @blur="handleBlur('name')"
            required
            class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400 itbms-name"
            placeholder="e.g. Samsung"
          >
        </div>

        <div>
          <label for="websiteUrl" class="block text-sm font-medium text-blue-800 mb-1">Website URL</label>
          <input
            type="url"
            id="websiteUrl"
            :value="formData.websiteUrl"
            @input="updateFormData('websiteUrl', $event.target.value)"
            @blur="handleBlur('websiteUrl')"
            class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400  itbms-websiteUrl"
            placeholder="https://example.com"
          >
        </div>

        <div>
          <label for="countryOfOrigin" class="block text-sm font-medium text-blue-800 mb-1">Country of Origin</label>
          <input
            type="text"
            id="countryOfOrigin"
            :value="formData.countryOfOrigin"
            @input="updateFormData('countryOfOrigin', $event.target.value)"
            @blur="handleBlur('countryOfOrigin')"
            class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400  itbms-countryOfOrigin"
            placeholder="e.g. South Korea"
          >
        </div>

        <div class="flex items-center space-x-2">
          <input 
            type="checkbox" 
            id="isActive" 
            :checked="formData.isActive"
            @change="updateFormData('isActive', $event.target.checked)"
            class="w-4 h-4 accent-blue-600 itbms-isActive" 
          >
          <label for="isActive" class="text-sm text-blue-800">Is Active</label>
        </div>
      </div>

      <div class="flex justify-end space-x-3 mt-8">
        <button
          type="submit"
          class="px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition itbms-save-button disabled:opacity-50 disabled:cursor-not-allowed"
          :disabled="isLoading || !isFormValid"
        >
          {{ isLoading ? 'Saving...' : 'Save' }}
        </button>
        <button
          type="button"
          @click="handleCancel"
          class="px-5 py-2 bg-gray-300 text-gray-700 rounded-lg hover:bg-gray-400 transition  itbms-cancel-button"
          :disabled="isLoading"
        >
          Cancel
        </button>
      </div>
    </div>
  </form>
</template> 