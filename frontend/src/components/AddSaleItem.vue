<template>
  <div class="max-w-5xl mx-auto p-6">
    <!-- Logo -->
    <div class="text-center text-3xl font-bold text-black-600 mb-6">ITB MShop</div>

    <!-- Breadcrumb -->
    <div class="flex items-center space-x-2 text-gray-700 mb-4">
      <button id="itbms-home-button" @click="goToSaleItems" class="text-blue-500 underline">Home</button>
      <span>&gt;</span>
      <span>New Sale Item</span>
    </div>

    <div class="grid grid-cols-3 gap-6">
      <!-- Main image area -->
      <div class="col-span-1 flex flex-col items-center">
        <div class="w-full aspect-square bg-gray-200 flex items-center justify-center text-gray-500">
          <span>No Picture</span>
        </div>
        <div class="flex justify-between mt-4 w-full space-x-2">
          <div v-for="n in 4" :key="n" class="flex-1 aspect-square bg-gray-100 flex items-center justify-center text-xs text-gray-500">
            No Picture
          </div>
        </div>
      </div>

      <!-- Form -->
      <form class="col-span-2 grid grid-cols-2 gap-4" @submit.prevent="handleSave">
        <div>
          <label for="itbms-brand">Brand</label>
          <select id="itbms-brand" v-model="form.brand" class="border rounded w-full p-2" required>
            <option value="">Select</option>
            <option v-for="b in brands" :key="b" :value="b">{{ b }}</option>
          </select>
        </div>

        <div>
          <label for="itbms-model">Model</label>
          <input id="itbms-model" v-model="form.model" type="text" class="border rounded w-full p-2" required />
        </div>

         <div>
          <label for="itbms-price">Price (Baht)</label>
          <input id="itbms-price" v-model="form.price" type="number" class="border rounded w-full p-2" required />
        </div>

        <div class="col-span-2">
          <label for="itbms-description">Description</label>
          <textarea id="itbms-description" v-model="form.description" rows="3" class="border rounded w-full p-2" required></textarea>
        </div>

        <div>
          <label for="itbms-ramGb">Ram (GB)</label>
          <input id="itbms-ramGb" v-model="form.ramGb" type="number" class="border rounded w-full p-2" />
        </div>

        <div>
          <label for="itbms-screenSizeInch">Screen Size (Inches)</label>
          <input id="itbms-screenSizeInch" v-model="form.screenSizeInch" type="number" step="0.1" class="border rounded w-full p-2" />
        </div>

        <div>
          <label for="itbms-storageGb">Storage (GB)</label>
          <input id="itbms-storageGb" v-model="form.storageGb" type="number" class="border rounded w-full p-2" />
        </div>

        <div>
          <label for="itbms-color">Color</label>
          <input id="itbms-color" v-model="form.color" type="text" class="border rounded w-full p-2" />
        </div>

        <div>
          <label for="itbms-quantity">Quantity</label>
          <input id="itbms-quantity" v-model="form.quantity" type="number" class="border rounded w-full p-2" required />
        </div>

        <!-- Buttons -->
        <div class="col-span-2 flex justify-end space-x-4 mt-4">
          <button id="itbms-save-button" type="submit" class="bg-blue-600 text-white px-6 py-2 rounded hover:bg-blue-700">
            Save
          </button>
          <button id="itbms-cancel-button" type="button" @click="goToSaleItems" class="bg-gray-300 px-6 py-2 rounded hover:bg-gray-400">
            Cancel
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue';
import { useRouter } from 'vue-router';

export default {
  name: 'AddSaleItem',
  setup() {
    const router = useRouter();
    const brands = ['Samsung', 'Apple', 'Xiaomi']; // ตัวอย่างแบรนด์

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

    const goToSaleItems = () => {
      router.push('/sale-items');
    };

    const handleSave = () => {
      alert('Sale item added!\n\n' + JSON.stringify(form.value, null, 2));
      // TODO: เชื่อม API POST ไป /v1/sale-items ที่ backend
      goToSaleItems();
    };

    return {
      form,
      brands,
      goToSaleItems,
      handleSave,
    };
  },
};
</script>

<style scoped>
.aspect-square {
  aspect-ratio: 1 / 1;
}
</style>
