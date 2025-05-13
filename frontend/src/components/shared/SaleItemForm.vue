<script setup>
import { ref, watch, computed } from 'vue';
const props = defineProps({
  mode: { type: String, default: 'add' },
  isAdmin: { type: Boolean, default: false },
  brands: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  item: { type: Object, default: null }
});
const emit = defineEmits(['submit', 'cancel']);

const form = ref({
  brand: '',
  model: '',
  price: '',
  description: '',
  ramGb: '',
  screenSizeInch: '',
  storageGb: '',
  color: '',
  quantity: 1,
});

watch(() => props.item, (val) => {
  if (val) form.value = { ...val };
}, { immediate: true });

const isFormValid = computed(() => {
  return form.value.brand && form.value.model && form.value.price && form.value.description;
});

const handleBlur = (field) => {
  if (field === 'quantity') {
    form.value[field] = form.value[field] ? parseInt(form.value[field]) : 1;
  } else if (typeof form.value[field] === 'string') {
    form.value[field] = form.value[field].trim();
  }
};

const handleKeyDown = (event, nextField) => {
  if (event.key === 'Enter') {
    event.preventDefault();
    const nextElement = document.querySelector(`.itbms-${nextField}`);
    if (nextElement) nextElement.focus();
  }
};

const handleSubmit = () => {
  if (isFormValid.value) emit('submit', { ...form.value });
};
const handleCancel = () => emit('cancel');
</script>

<template>
  <form class="col-span-2 grid grid-cols-2 gap-4" @submit.prevent="handleSubmit">
    <div>
      <label class="block text-sm font-medium text-gray-700 mb-1" for="brand">Brand <span class="text-red-500">*</span></label>
      <select
        class="itbms-brand w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 disabled:bg-gray-100 disabled:cursor-not-allowed"
        v-model="form.brand"
        required
        :disabled="props.loading"
        @blur="handleBlur('brand')"
        @keydown="handleKeyDown($event, 'model')"
      >
        <option value="">Select</option>
        <option v-for="brand in props.brands" :key="brand.id" :value="brand.id.toString()">
          {{ brand.name }}
        </option>
      </select>
      <div v-if="props.loading" class="mt-1 text-sm text-gray-500">Loading brands...</div>
    </div>
    <div>
      <label class="block text-sm font-medium text-gray-700 mb-1" for="model">Model <span class="text-red-500">*</span></label>
      <input
        class="itbms-model w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        v-model="form.model"
        type="text"
        required
        maxlength="60"
        @blur="handleBlur('model')"
        @keydown="handleKeyDown($event, 'price')"
      />
    </div>
    <div>
      <label class="block text-sm font-medium text-gray-700 mb-1" for="price">Price (Baht) <span class="text-red-500">*</span></label>
      <input
        class="itbms-price w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        v-model="form.price"
        type="number"
        min="0"
        required
        @blur="handleBlur('price')"
        @keydown="handleKeyDown($event, 'description')"
      />
    </div>
    <div class="col-span-2">
      <label class="block text-sm font-medium text-gray-700 mb-1" for="description">Description <span class="text-red-500">*</span></label>
      <textarea
        class="itbms-description w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 resize-none"
        v-model="form.description"
        rows="3"
        required
        @blur="handleBlur('description')"
        @keydown="handleKeyDown($event, 'ramGb')"
      ></textarea>
    </div>
    <div>
      <label class="block text-sm font-medium text-gray-700 mb-1" for="ramGb">Ram (GB)</label>
      <input
        class="itbms-ramGb w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        v-model="form.ramGb"
        type="number"
        min="0"
        @blur="handleBlur('ramGb')"
        @keydown="handleKeyDown($event, 'screenSizeInch')"
      />
    </div>
    <div>
      <label class="block text-sm font-medium text-gray-700 mb-1" for="screenSizeInch">Screen Size (Inches)</label>
      <input
        class="itbms-screenSizeInch w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        v-model="form.screenSizeInch"
        type="number"
        step="0.01"
        min="0"
        @blur="handleBlur('screenSizeInch')"
        @keydown="handleKeyDown($event, 'storageGb')"
      />
    </div>
    <div>
      <label class="block text-sm font-medium text-gray-700 mb-1" for="storageGb">Storage (GB)</label>
      <input
        class="itbms-storageGb w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        v-model="form.storageGb"
        type="number"
        min="0"
        @blur="handleBlur('storageGb')"
        @keydown="handleKeyDown($event, 'color')"
      />
    </div>
    <div>
      <label class="block text-sm font-medium text-gray-700 mb-1" for="color">Color</label>
      <input
        class="itbms-color w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        v-model="form.color"
        type="text"
        @blur="handleBlur('color')"
        @keydown="handleKeyDown($event, 'quantity')"
      />
    </div>
    <div>
      <label class="block text-sm font-medium text-gray-700 mb-1" for="quantity">Quantity <span class="text-red-500">*</span></label>
      <input
        class="itbms-quantity w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
        v-model="form.quantity"
        type="number"
        min="0"
        required
        @blur="handleBlur('quantity')"
        @keydown="handleKeyDown($event, 'save-button')"
      />
    </div>
    <div class="col-span-2 flex justify-end space-x-4 mt-4">
      <button
        class="itbms-save-button px-6 py-2 rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 transition-colors"
        type="submit"
        :disabled="!isFormValid || props.loading"
        :class="[
          !isFormValid
            ? 'bg-blue-300 text-white cursor-not-allowed disabled'
            : 'bg-blue-500 text-white hover:bg-blue-600 focus:ring-blue-500'
        ]"
      >
        {{ props.mode === 'edit' ? 'Save' : 'Save' }}
      </button>
      <button
        class="itbms-cancel-button px-6 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition-colors"
        type="button"
        @click="handleCancel"
      >
        Cancel
      </button>
    </div>
  </form>
</template> 