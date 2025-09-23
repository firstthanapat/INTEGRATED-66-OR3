<script setup>
import Pagination from '@/components/filters/Pagination.vue';
import { ref, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import fetcher from '@/libs/fetcher';
import tokenManager from '@/libs/TokenManager';
import SuccessMessage from '@/components/common/SuccessMessage.vue';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import LoadingSpinner from '@/components/common/LoadingSpinner.vue';
import DeleteConfirmationModal from '@/components/common/DeleteConfirmationModal.vue';
import SaleItemsTable from '@/components/saleitems/SaleItemsTable.vue';

const router = useRouter();
const route = useRoute();

// ย้าย logic ของ useMessage กลับมา
const message = ref('');

const setMessage = (msg) => {
  message.value = msg;
};

const clearMessage = () => {
  message.value = '';
};

const setMessageFromQuery = () => {
  if (route.query.message) {
    message.value = route.query.message;
    // ลบ message จาก query เพื่อไม่ให้แสดงซ้ำ
    router.replace({ query: { ...route.query, message: undefined } });
  }
};


const items = ref([]);
const loading = ref(false);
const error = ref(null);
const showDeleteModal = ref(false);
const itemToDelete = ref(null);

// Pagination state
const last = ref(false);
const first = ref(false);
const totalPages = ref(1);
const totalElements = ref(0);
const size = ref(10);
const sort = ref('id ASC');
const page = ref(0);

const fetchItems = async (targetPage = 0) => {
  loading.value = true;
  error.value = null;
  try {
    const userId = tokenManager.getUserId();
    if (!userId) {
      throw new Error('No access token found');
    }
    // เพิ่ม page, size, sortField, sortDirection ถ้าต้องการ
    const response = await fetcher.saleitems.getSaleItemsBySellerId(userId, targetPage, size.value, 'id', 'ASC');
    items.value = response.content || [];
    last.value = response.last;
    first.value = response.first;
    totalPages.value = response.totalPages;
    totalElements.value = response.totalElements;
    size.value = response.size;
    sort.value = response.sort;
    page.value = response.page;
  } catch (err) {
    error.value = err.message || 'Failed to fetch sale items';
  } finally {
    loading.value = false;
  }
};

const addBrand = () => {
  router.push('/brands');
};

const addSaleItem = () => {
  router.push({ path: '/sale-items/add', query: { from: 'list' } });
};

const handleDelete = async () => {
  try {
            await fetcher.saleitems.deleteSaleItemV2(itemToDelete.value.id);
    showDeleteModal.value = false;
    itemToDelete.value = null;
    await fetchItems();
    // redirect พร้อม message (ให้ watch จัดการ)
    router.replace({ query: { ...route.query, message: 'The sale item has been deleted.' } });
  } catch (err) {
    error.value = 'Failed to delete sale item';
  }
};

const cancelDelete = () => {
  showDeleteModal.value = false;
  itemToDelete.value = null;
};

const handleDeleteItem = (item) => {
  itemToDelete.value = item;
  showDeleteModal.value = true;
};


onMounted(() => {
  fetchItems();
});

// Pagination handler
const handlePageChange = (newPage) => {
  fetchItems(newPage);
};

watch(
  () => route.query.message,
  (newMessage) => {
    if (newMessage) {
      message.value = newMessage;
      setTimeout(() => {
        // ลบ message ออกจาก query string
        const { message, ...rest } = route.query;
        router.replace({ query: rest });
      }, 3000);
    } else {
      // ถ้า query message หายไป ให้ล้าง message.value ด้วย
      message.value = '';
    }
  },
  { immediate: true }
);
</script>

<template>
  <div class="itbms-sale-items-container max-w-6xl mx-auto mt-8">
    <!-- Success Message -->
    <SuccessMessage 
      :message="message" 
      @close="clearMessage"
    />

    <!-- Delete Confirmation Dialog -->
    <DeleteConfirmationModal
      :visible="showDeleteModal"
      @confirm="handleDelete"
      @cancel="cancelDelete"
    />

    <div class="itbms-sale-items-header flex justify-between items-center mb-6">
      <button @click="addSaleItem"
        class="itbms-sale-item-add bg-blue-600 text-white px-4 py-2 rounded shadow hover:bg-blue-700 transition">Add
        Sale Item</button>
      <button @click="addBrand"
        class="itbms-manage-brand bg-gray-200 text-blue-700 px-4 py-2 rounded shadow hover:bg-gray-300 transition">Manage
        Brand</button>
    </div>

    <!-- Loading -->
    <LoadingSpinner v-if="loading" />

    <!-- Error -->
    <ErrorDisplay v-else-if="error" :error="error" />

    <!-- Content -->
    <div v-else>
      <SaleItemsTable 
        :items="items" 
        @delete="handleDeleteItem"
      />
      <div v-if="items.length === 0" class="itbms-empty text-center text-gray-400 py-8">No sale items found.</div>
      <Pagination
        v-if="totalPages > 1"
        :page="page"
        :totalPages="totalPages"
        :last="last"
        :first="first"
        @page-change="handlePageChange"
      />
    </div>
    
  </div>
</template> 