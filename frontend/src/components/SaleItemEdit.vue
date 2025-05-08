<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const route = useRoute();
const router = useRouter();
const form = ref({
  model: '',
  brandId: '',
  description: '',
  price: null,
  ramGb: null,
  screenSizeInch: null,
  storageGb: null,
  color: '',
  quantity: null
});
const brands = ref([]);
const itemName = ref('');
const error = ref(null);

onMounted(async () => {
  try {
    const id = route.params.id;
    const data = await fetcher.saleitems.getSaleItemById(id);
    if (!data) {
      router.push('/sale-items');
      return;
    }

    form.value = {
      model: data.model,
      brandId: data.brandId?.toString() ?? '',
      description: data.description,
      price: data.price,
      ramGb: data.ramGb,
      screenSizeInch: data.screenSizeInch,
      storageGb: data.storageGb,
      color: data.color,
      quantity: data.quantity
    };

    itemName.value = `${data.model} ${data.ramGb ?? ''}GB/${data.storageGb ?? ''} ${data.color ?? ''}`;
    const result = await fetcher.brands.getAllBrands();
    brands.value = result.map((b) => ({ id: b.id.toString(), name: b.name }));
  } catch (err) {
    error.value = 'Failed to load item';
  }
});

const updateItem = async () => {
  try {
    const trimmed = {
      ...form.value,
      model: form.value.model.trim(),
      description: form.value.description.trim(),
      color: form.value.color.trim()
    };
    await fetcher.saleitems.updateSaleItemById(route.params.id, trimmed);
    alert('The sale item has been updated');
    router.push(`/sale-items/${route.params.id}`);
  } catch (err) {
    alert('Failed to update');
  }
};

const goBack = () => router.push(`/sale-items/${route.params.id}`);
const goHome = () => router.push('/sale-items');
</script>

<template>
  <div class="container mx-auto px-4 max-w-[1200px]">
    <h1 class="text-3xl font-bold mt-6 mb-4 text-center">ITB MShop</h1>

    <!-- Breadcrumb -->
    <nav class="text-sm py-2 mb-4">
      <button class="text-blue-600 itbms-home-button" @click="goHome">Home</button>
      <span class="mx-2">></span>
      <span class="text-gray-600">{{ itemName }}</span>
    </nav>

    <!-- Grid layout -->
    <div class="grid grid-cols-1 md:grid-cols-[40%_60%] gap-10 items-start">
      <!-- Image Section -->
      <div class="flex flex-col items-center">
        <img src="/images/iphone15promax.png" class="w-full max-w-xs object-contain" />
        <div class="flex justify-center gap-2 mt-4">
          <img v-for="i in 4" :key="i" src="/images/iphone15promax.png" class="w-16 h-16 object-contain cursor-pointer" />
        </div>
      </div>

      <!-- Form Section -->
      <form @submit.prevent="updateItem" class="space-y-4">
        <div>
          <label class="font-semibold block mb-1">Brand</label>
          <select v-model="form.brandId" class="itbms-brand w-full p-2 border rounded" required>
            <option disabled value="">-- Select Brand --</option>
            <option v-for="b in brands" :key="b.id" :value="b.id">{{ b.name }}</option>
          </select>
        </div>

        <div>
          <label class="font-semibold block mb-1">Model</label>
          <input v-model="form.model" class="itbms-model w-full p-2 border rounded" required />
        </div>

        <div>
          <label class="font-semibold block mb-1">Price (Baht)</label>
          <input type="number" v-model="form.price" class="itbms-price w-full p-2 border rounded" required />
        </div>

        <div>
          <label class="font-semibold block mb-1">Description</label>
          <textarea v-model="form.description" class="itbms-description w-full p-2 border rounded" required rows="3"></textarea>
        </div>

        <div class="grid grid-cols-2 gap-4">
          <div>
            <label class="font-semibold block mb-1">Ram (GB)</label>
            <input type="number" v-model="form.ramGb" class="itbms-ramGb w-full p-2 border rounded" />
          </div>

          <div>
            <label class="font-semibold block mb-1">Screen Size (Inches)</label>
            <input type="number" step="0.1" v-model="form.screenSizeInch" class="itbms-screenSizeInch w-full p-2 border rounded" />
          </div>

          <div>
            <label class="font-semibold block mb-1">Storage (GB)</label>
            <input type="number" v-model="form.storageGb" class="itbms-storageGb w-full p-2 border rounded" />
          </div>

          <div>
            <label class="font-semibold block mb-1">Color</label>
            <input v-model="form.color" class="itbms-color w-full p-2 border rounded" />
          </div>
        </div>

        <div>
          <label class="font-semibold block mb-1">Quantity</label>
          <input type="number" v-model="form.quantity" class="itbms-quantity w-full p-2 border rounded" />
        </div>

         <!-- Buttons centered -->
        <div class="flex justify-center gap-4 mt-8">
          <button type="submit" class="itbms-save-button bg-blue-500 text-white px-6 py-2 rounded hover:bg-blue-600">
            Save
          </button>
          <button type="button" @click="cancel" class="itbms-cancel-button bg-red-400 text-white px-6 py-2 rounded hover:bg-red-500">
            Cancel
          </button>
        </div>
      </form>
    </div>
  </div>
</template>
