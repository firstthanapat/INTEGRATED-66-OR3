<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const route = useRoute();
const router = useRouter();
const brand = ref(null);
const error = ref(null);
const notFound = ref(false);
const successMessage = ref(null);
const isLoading = ref(false);

// ฟอร์มข้อมูล
const formData = ref({
    name: '',
    description: '',
    // เพิ่มฟิลด์อื่นๆ ตามที่ต้องการ
});

const showTemporaryMessage = (message) => {
    successMessage.value = message;
    setTimeout(() => {
        successMessage.value = null;
    }, 3000);
};

const fetchBrandById = async () => {
    try {
        error.value = null;
        notFound.value = false;
        isLoading.value = true;
        const id = route.params.id;
        
        if (!id) {
            throw new Error('Brand ID not found');
        }

        const result = await fetcher.brands.getBrands(id);
        
        if (!result) {
            throw new Error('Brand not found');
        }

        if (Object.keys(result).length === 0) {
            notFound.value = true;
        } else {
            brand.value = result;
            // นำข้อมูลเดิมใส่ในฟอร์ม
            formData.value = {
                name: result.name,
                description: result.description,
                // เพิ่มฟิลด์อื่นๆ
            };
        }
    } catch (err) {
        console.error('Error fetching brand:', err);
        notFound.value = true;
        error.value = 'Failed to load brand data. Please try again.';
    } finally {
        isLoading.value = false;
    }
};

const handleSubmit = async () => {
    try {
        isLoading.value = true;
        error.value = null;
        
        await fetcher.brands.updateBrand(route.params.id, formData.value);
        
        router.push({
            path: '/brands',
            query: { message: 'Brand updated successfully' }
        });
    } catch (err) {
        console.error('Error updating brand:', err);
        error.value = 'Failed to update brand. Please try again.';
    } finally {
        isLoading.value = false;
    }
};

const handleCancel = () => {
    router.push('/brands');
};

onMounted(() => {
    if (route.query.message) {
        showTemporaryMessage(route.query.message);
        router.replace({ query: { ...route.query, message: undefined } });
    }
    fetchBrandById();
});
</script>

<template>
    <div class="container mx-auto px-4 py-8">
        <!-- Success Message -->
        <div v-if="successMessage" class="fixed top-4 right-4 z-50 animate-fade-in-down">
            <div class="bg-white rounded-lg shadow-lg border-l-4 border-blue-500 p-4">
                <p class="text-sm font-medium text-gray-900">{{ successMessage }}</p>
            </div>
        </div>

        <!-- Not Found Message -->
        <div v-if="notFound" class="fixed inset-0 flex items-center justify-center bg-white bg-opacity-70 backdrop-blur-sm z-50">
            <div class="bg-[#e9d6ce] border border-black p-8 rounded shadow-lg flex flex-col items-center">
                <div class="text-2xl text-blue-700 mb-4 text-center">
                    Brand not found
                </div>
                <button
                    class="text-blue-700 bg-[#bfc2c7] px-8 py-2 rounded text-xl border border-blue-700 hover:bg-blue-200"
                    @click="handleCancel"
                >
                    OK
                </button>
            </div>
        </div>

        <!-- Navigation -->
        <nav v-if="!notFound" class="text-sm mb-8">
            <router-link to="/brands" class="text-blue-600">Brands</router-link>
            <span class="mx-2">&gt;</span>
            <span>Edit Brand: {{ brand?.name }}</span>
        </nav>

        <!-- Error Message -->
        <div v-if="error" class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6">
            {{ error }}
        </div>

        <!-- Loading State -->
        <div v-if="isLoading" class="text-center text-gray-400 text-xl py-20">
            Loading...
        </div>

        <!-- Edit Form -->
        <form v-if="!notFound && !isLoading" @submit.prevent="handleSubmit" class="max-w-2xl mx-auto bg-white p-6 rounded-lg shadow-md">
            <div class="space-y-6">
                <div>
                    <label for="name" class="block text-sm font-medium text-gray-700">Brand Name</label>
                    <input
                        type="text"
                        id="name"
                        v-model="formData.name"
                        required
                        class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500"
                    >
                </div>

                <div>
                    <label for="description" class="block text-sm font-medium text-gray-700">Description</label>
                    <textarea
                        id="description"
                        v-model="formData.description"
                        rows="4"
                        class="mt-1 block w-full rounded-md border-gray-300 shadow-sm focus:border-blue-500 focus:ring-blue-500"
                    ></textarea>
                </div>

                <div class="flex gap-4 justify-end pt-4">
                    <button
                        type="button"
                        @click="handleCancel"
                        class="px-4 py-2 text-sm font-medium rounded-lg text-gray-700 bg-gray-100 hover:bg-gray-200"
                    >
                        Cancel
                    </button>
                    <button
                        type="submit"
                        :disabled="isLoading"
                        class="px-4 py-2 text-sm font-medium rounded-lg text-white bg-blue-600 hover:bg-blue-700 disabled:bg-blue-300"
                    >
                        Save
                    </button>
                </div>
            </div>
        </form>
    </div>
</template>

<style scoped>
@keyframes fade-in-down {
    from {
        opacity: 0;
        transform: translateY(-20px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}
.animate-fade-in-down {
    animation: fade-in-down 0.2s ease-out;
}
</style>
