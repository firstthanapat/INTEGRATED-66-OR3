<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';

const route = useRoute();
const item = ref(null);
const error = ref(null);

const fetchItemById = async () => {
  try {
    error.value = null;
    const id = route.params.id;
    item.value = await fetcher.saleitems.getSaleItemById(id);
  } catch (err) {
    console.error('Error loading sale item:', err);
    error.value = 'ไม่สามารถโหลดข้อมูลได้ กรุณาลองใหม่อีกครั้ง';
  }
};

onMounted(() => {
  fetchItemById();
});
</script>

<template>
  <div class="container mx-auto px-4">
    <h1 class="text-3xl font-bold mb-8 text-center">ITB MShop</h1>
    <nav class="text-sm py-4">
      <router-link to="/" class="text-blue-600">Home</router-link>
      <span class="mx-2">></span>
      <span>{{ item?.brandName }} {{ item?.model }}</span>
    </nav>

    <div v-if="error" class="text-center text-red-500 text-xl py-20">
      {{ error }}
    </div>
    
    <div v-else-if="!item" class="text-center text-gray-400 text-xl py-20">
      กำลังโหลดข้อมูล...
    </div>
    
    <div v-else class="grid grid-cols-1 md:grid-cols-2 gap-8">
      <div class="itbms-row">
        <img :src="'/images/iphone15promax.png'" :alt="item.model" class="w-full object-contain" />
        <div class="flex justify-center gap-4 mt-4">
          <img v-for="i in 4" :key="i" src="/images/iphone15promax.png" class="w-20 h-20 object-contain cursor-pointer" />
        </div>
      </div>

      <div class="space-y-4">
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
          <span class="itbms-price">{{ item.price || '-' }}</span>
          <span class="itbms-price-unit"> Baht</span>
        </div>

        <div>
          <span class="font-semibold">Description : </span>
          <span class="itbms-description">{{ item.description || '-' }}</span>
        </div>

        <div>
          <span class="font-semibold">Ram : </span>
          <span class="itbms-ramGb">{{ item.ramGb || '-' }}</span>
          <span class="itbms-ramGb-unit"> GB</span>
        </div>

        <div>
          <span class="font-semibold">Screen Size : </span>
          <span class="itbms-screenSizeInch">{{ item.screenSizeInch || '-' }}</span>
          <span class="itbms-screenSizeInch-unit"> inch</span>
        </div>

        <div>
          <span class="font-semibold">Storage : </span>
          <span class="itbms-storageGb">{{ item.storageGb || '-' }}</span>
          <span class="itbms-storageGb-unit"> GB</span>
        </div>

        <div>
          <span class="font-semibold">Color : </span>
          <span class="itbms-color">{{ item.color || '-' }}</span>
        </div>

        <div>
          <span class="font-semibold">Available quantity : </span>
          <span class="itbms-quantity">{{ item.quantity || '-' }}</span>
          <span class="itbms-quantity-unit"> units</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>