<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();

const form = ref({
  name: '',
  websiteUrl: '',
  countryOfOrigin: '',
  isActive: true
});

const submit = async () => {
  if (!form.value.name.trim()) {
    alert("Brand name is required");
    return;
  }

  try {
    await fetcher.brands.createBrand(form.value);
    alert('Brand added successfully!');
    router.push('/sale-items/list/brand');
  } catch (err) {
    alert('Failed to add brand');
    console.error(err);
  }
};

const goBack = () => {
  router.push('/sale-items/list/brand');
};
</script>
<template>
  <div class="min-h-screen bg-blue-50 flex items-center justify-center p-4">
    <div class="w-full max-w-lg bg-white p-8 rounded-xl shadow-lg border border-blue-200">
      <h2 class="text-2xl font-bold text-blue-700 mb-6">Add New Brand</h2>
      <form @submit.prevent="submit">
        <div class="space-y-5">

          <!-- Brand Name -->
          <div>
            <label class="block text-sm font-medium text-blue-800 mb-1">Brand Name<span class="text-red-500">*</span></label>
            <input
              v-model="form.name"
              required
              placeholder="e.g. Samsung"
              class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>

          <!-- Website URL -->
          <div>
            <label class="block text-sm font-medium text-blue-800 mb-1">Website URL</label>
            <input
              v-model="form.websiteUrl"
              placeholder="https://example.com"
              class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>

          <!-- Country of Origin -->
          <div>
            <label class="block text-sm font-medium text-blue-800 mb-1">Country of Origin</label>
            <input
              v-model="form.countryOfOrigin"
              placeholder="e.g. South Korea"
              class="w-full px-4 py-2 border border-blue-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
          </div>

          <!-- Is Active -->
          <div class="flex items-center space-x-2">
            <input type="checkbox" v-model="form.isActive" id="isActive" class="accent-blue-600" />
            <label for="isActive" class="text-sm text-blue-800">Is Active</label>
          </div>
        </div>

        <!-- Buttons -->
        <div class="flex justify-end space-x-3 mt-8">
          <button
            type="button"
            @click="goBack"
            class="px-5 py-2 bg-gray-300 text-gray-700 rounded-lg hover:bg-gray-400 transition"
          >
            Cancel
          </button>
          <button
            type="submit"
            class="px-5 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition"
          >
            Save
          </button>
        </div>
      </form>
    </div>
  </div>
</template>


