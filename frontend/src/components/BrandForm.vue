<template>
  <div class="fixed inset-0 bg-black bg-opacity-40 flex items-center justify-center z-50">
    <div class="bg-white rounded-xl shadow-xl w-full max-w-md p-6 animate-fade-in border-4 border-blue-100">
      <h2 class="text-2xl font-bold text-blue-600 mb-4">
        {{ isEdit ? 'Edit Brand' : 'Add New Brand' }}
      </h2>
      <form @submit.prevent="submit">
        <div class="space-y-4">

          <!-- Brand Name -->
          <div>
            <label class="block text-sm font-medium text-blue-700 mb-1">Brand Name<span class="text-red-500">*</span></label>
            <input
              v-model="form.name"
              required
              placeholder="e.g. Samsung"
              class="w-full p-2 border border-blue-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>

          <!-- Website URL -->
          <div>
            <label class="block text-sm font-medium text-blue-700 mb-1">Website URL</label>
            <input
              v-model="form.websiteUrl"
              placeholder="https://example.com"
              class="w-full p-2 border border-blue-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>

          <!-- Country of Origin -->
          <div>
            <label class="block text-sm font-medium text-blue-700 mb-1">Country of Origin</label>
            <input
              v-model="form.countryOfOrigin"
              placeholder="e.g. South Korea"
              class="w-full p-2 border border-blue-300 rounded focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>

          <!-- Is Active -->
          <div class="flex items-center gap-2">
            <input type="checkbox" v-model="form.isActive" id="active" class="accent-blue-600" />
            <label for="active" class="text-sm text-blue-700">Is Active</label>
          </div>
        </div>

        <!-- Buttons -->
        <div class="flex justify-end gap-2 mt-6">
          <button
            type="button"
            @click="$emit('cancel')"
            class="px-4 py-2 bg-gray-300 text-gray-700 rounded hover:bg-gray-400"
          >
            Cancel
          </button>
          <button
            type="submit"
            class="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700"
          >
            Save
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue';

const props = defineProps({
  brand: {
    type: Object,
    default: null
  }
});
const emit = defineEmits(['submit', 'cancel']);

const isEdit = computed(() => !!props.brand);

const form = ref({
  name: '',
  websiteUrl: '',
  countryOfOrigin: '',
  isActive: true
});

// เมื่อรับข้อมูล brand เข้ามา ให้เติมลง form
watch(
  () => props.brand,
  (val) => {
    if (val) {
      form.value = {
        name: val.name || '',
        websiteUrl: val.websiteUrl || '',
        countryOfOrigin: val.countryOfOrigin || '',
        isActive: val.isActive ?? true
      };
    }
  },
  { immediate: true }
);

const submit = () => {
  if (!form.value.name.trim()) {
    alert('Brand name is required');
    return;
  }

  emit('submit', {
    name: form.value.name.trim(),
    websiteUrl: form.value.websiteUrl?.trim() || '',
    countryOfOrigin: form.value.countryOfOrigin?.trim() || '',
    isActive: form.value.isActive
  });
};
</script>

<style scoped>
@keyframes fade-in {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}
.animate-fade-in {
  animation: fade-in 0.2s ease-out;
}
</style>
