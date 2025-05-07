<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const route = useRoute();
const router = useRouter();
const item = ref(null);
const error = ref(null);
const notFound = ref(false);

// Add form validation state
const isFormValid = computed(() => {
  if (!item.value) return false;
  return (
    item.value.brandName?.trim() &&
    item.value.model?.trim() &&
    item.value.price &&
    item.value.description?.trim() &&
    item.value.quantity
  );
});

const handleSave = async () => {
  if (!isFormValid.value) return;
  try {
    // Create a trimmed copy of the item data
    const trimmedItem = {
      ...item.value,
      brandName: item.value.brandName?.trim(),
      model: item.value.model?.trim(),
      description: item.value.description?.trim(),
      color: item.value.color?.trim()
    };

    // Add your save logic here with trimmed data
    console.log('Saving trimmed item:', trimmedItem);
    // After successful save, you might want to redirect
    router.push('/sale-items');
  } catch (err) {
    error.value = 'Failed to save item';
  }
};

const fetchItemById = async () => {
  try {
    error.value = null;
    notFound.value = false;
    const id = route.params.id;
    const result = await fetcher.saleitems.getSaleItemById(id);
    if (!result || Object.keys(result).length === 0) {
      notFound.value = true;
    } else {
      item.value = result;
    }
  } catch (err) {
    notFound.value = true;
  }
};

const handleClose = () => {
  router.push('/sale-items');
};

onMounted(() => {
  fetchItemById();
});

const formatPrice = (price) => {
  if (!price) return '-'
  return price.toLocaleString()
}
</script>

<template>
  <div class="container mx-auto px-4">
    <h1 class="text-3xl font-bold mb-8 text-center">ITB MShop</h1>

    <div v-if="notFound" class="fixed inset-0 flex items-center justify-center bg-white bg-opacity-70 backdrop-blur-sm z-50">
      <div class="bg-[#e9d6ce] border border-black p-8 rounded shadow-lg flex flex-col items-center">
        <div class="itbms-message text-2xl text-blue-700 mb-4 text-center">The requested sale item does not exist.</div>
        <button class="itbms-button text-blue-700 bg-[#bfc2c7] px-8 py-2 rounded text-xl border border-blue-700 hover:bg-blue-200" @click="handleClose">ok</button>
      </div>
    </div>

    <nav v-if="!notFound" class="text-sm py-4">
      <router-link to="/sale-items" class="text-blue-600">Home</router-link>
      <span class="mx-2">></span>
      <span>{{ item?.brandName }} {{ item?.model }}</span>
    </nav>

    <div v-if="error" class="text-center text-red-500 text-xl py-20">
      {{ error }}
    </div>
    
    <div v-if="!notFound && !item && !error" class="text-center text-gray-400 text-xl py-20">
      loading...
    </div>
    
    <div v-if="!notFound && item" class="grid grid-cols-1 md:grid-cols-2 gap-8">
      <div class="itbms-row">
        <img :src="'/images/iphone15promax.png'" :alt="item.model" class="w-full object-contain" />
        <div class="flex justify-center gap-4 mt-4">
          <img v-for="i in 4" :key="i" src="/images/iphone15promax.png" class="w-20 h-20 object-contain cursor-pointer" />
        </div>
      </div>

      <div class="itbms-row space-y-4">
        <div>
          <span class="font-semibold">Brand : </span>
          <span class="itbms-brand">{{ item.brandName || '-' }}</span>
        </div>

        <div>
          <span class="font-semibold">Model : </span>
          <span class="itbms-model">{{ item.model || '-' }}</span>
        </div>

        <div>
          <span class="font-semibold">Price : </span>
          <span class="itbms-price">{{ formatPrice(item.price) }}</span>
          <span class="itbms-price-unit"> Baht</span>
        </div>

        <div>
          <span class="font-semibold">Description : </span>
          <span class="itbms-description">{{ item.description || '-' }}</span>
        </div>

        <div>
          <span class="font-semibold">Ram : </span>
          <span class="itbms-ramGb">
            <template v-if="item.ramGb">{{ item.ramGb }}</template>
            <template v-else><span class="text-gray-500">-</span></template>
          </span>
          <span v-if="item.ramGb" class="itbms-ramGb-unit"> GB</span>
        </div>

        <div>
          <span class="font-semibold">Screen Size : </span>
          <span class="itbms-screenSizeInch">
            <template v-if="item.screenSizeInch">{{ item.screenSizeInch }}</template>
            <template v-else><span class="text-gray-500">-</span></template>
          </span>
          <span v-if="item.screenSizeInch" class="itbms-screenSizeInch-unit"> Inches</span>
        </div>

        <div>
          <span class="font-semibold">Storage : </span>
          <span class="itbms-storageGb">
            <template v-if="item.storageGb">{{ item.storageGb }}</template>
            <template v-else><span class="text-gray-500">-</span></template>
          </span>
          <span v-if="item.storageGb" class="itbms-storageGb-unit"> GB</span>
        </div>

        <div>
          <span class="font-semibold">Color : </span>
          <span class="itbms-color">
            <template v-if="item.color">{{ item.color }}</template>
            <template v-else><span class="text-gray-500">-</span></template>
          </span>
        </div>

        <div>
          <span class="font-semibold">Available quantity : </span>
          <span class="itbms-quantity">
            <template v-if="item.quantity">{{ item.quantity }}</template>
            <template v-else><span class="text-gray-500">-</span></template>
          </span>
          <span v-if="item.quantity" class="itbms-quantity-unit"> units</span>
        </div>

        <div class="mt-8">
          <button 
            @click="handleSave"
            :disabled="!isFormValid"
            class="w-full py-3 px-6 rounded-lg text-white font-semibold transition-colors"
            :class="isFormValid ? 'bg-blue-600 hover:bg-blue-700' : 'bg-gray-400 cursor-not-allowed'"
          >
            Save
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>