<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();

const props = defineProps({
  brands: {
    type: Array,
    default: () => []
  }
});

const handleEdit = (id) => {
  router.push(`/brands/${id}/edit`);
};

const handleDelete = (brand) => {
  emit('delete', brand);
};

const emit = defineEmits(['delete']);
</script>

<template>
  <table class="min-w-full bg-white rounded-lg shadow overflow-hidden">
    <thead class="bg-blue-600 text-white">
      <tr>
        <th class="py-2 px-3">ID</th>
        <th class="py-2 px-3">Name</th>
        <th class="py-2 px-3">Actions</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="brand in brands" :key="brand.id" class="hover:bg-blue-50 transition text-black itbms-row">
        <td class="py-2 px-3 text-center itbms-id">{{ brand.id }}</td>
        <td class="py-2 px-3 text-center itbms-name">{{ brand.name }}</td>
        <td class="py-2 px-3 flex gap-2 justify-center">
          <button 
            @click="handleEdit(brand.id)"
            class="itbms-edit-button inline-flex items-center px-4 py-2 text-sm font-medium rounded-md text-white bg-blue-500 hover:bg-blue-600 shadow-md transition-all duration-200">
            Edit
          </button>
          <button 
            @click="handleDelete(brand)"
            class="inline-flex items-center px-4 py-2 text-sm font-medium rounded-md text-white bg-red-500 hover:bg-red-600 shadow-md transition-all duration-200 itbms-delete-button">
            Delete
          </button>
        </td>
      </tr>
    </tbody>
  </table>
</template> 