<script setup>
import { ref, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import SaleItemForm from '@/components/shared/SaleItemForm.vue';

const router = useRouter();
const route = useRoute();

const brands = ref([]);
const loading = ref(false);
const error = ref(null);

const fetchBrands = async () => {
  try {
    loading.value = true;
    error.value = null;
    const data = await fetcher.saleitems.getBrands();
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

const handleAdd = async (formData) => {
  try {
    loading.value = true;
    error.value = null;
    const payload = {
      model: formData.model.trim(),
      description: formData.description.trim(),
      color: formData.color.trim(),
      price: parseInt(formData.price),
      ramGb: formData.ramGb ? parseInt(formData.ramGb) : null,
      screenSizeInch: formData.screenSizeInch ? Number(formData.screenSizeInch) : null,
      storageGb: formData.storageGb ? parseInt(formData.storageGb) : null,
      quantity: formData.quantity ? parseInt(formData.quantity) : 1,
      brand: { id: parseInt(formData.brand) }
    };
    await fetcher.saleitems.addSaleItem(payload);
    router.push({ name: 'sale-items-gallery', query: { message: 'The sale item has been successfully added.' } });
  } catch (err) {
    error.value = 'Error adding sale item';
    console.error(error.value, err);
  } finally {
    loading.value = false;
  }
};

const handleCancel = () => {
  if (route.query.from === 'list') {
    router.push({ name: 'sale-items-list' });
  } else {
    router.push({ name: 'sale-items-gallery' });
  }
};

onMounted(fetchBrands);
</script>

<template>
  <div class="max-w-5xl mx-auto p-6">
    <div class="flex items-center space-x-2 text-gray-700 mb-4">
      <button class="itbms-home-button text-blue-500 underline" @click="handleCancel">
        {{ route.query.from === 'list' ? 'Sale Items List' : 'Home' }}
      </button>
      <span>&gt;</span>
      <span>New Sale Item</span>
    </div>
    <div v-if="error" class="text-red-500 text-center mb-4 itbms-message">{{ error }}</div>
    <SaleItemForm :mode="'add'" :isAdmin="false" :brands="brands" @submit="handleAdd" @cancel="handleCancel" />
  </div>
</template>

