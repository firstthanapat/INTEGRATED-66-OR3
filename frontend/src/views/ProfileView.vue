<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import SuccessMessage from '@/components/common/SuccessMessage.vue';
import HomeButton from '@/components/common/HomeButton.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';
import fetcher from '@/libs/fetcher';

const route = useRoute();
const router = useRouter();
const loading = ref(true);
const error = ref(false);
const errorMessage = ref('');
const successMessage = ref('');
const profile = ref({});
// Use fetcher.users which is already configured with proper base URL

const maskPhone = (num) => {
  if (!num) return '';
  if (num.length < 4) return 'xxxx';
  const end = num.slice(-4);
  return 'xxxxx' + end.slice(0, 3) + 'x';
};

const maskBankAccount = (acc) => {
  if (!acc) return '';
  if (acc.length < 4) return 'x'.repeat(acc.length);
  const last3 = acc.slice(-3);
  const startMasked = 'x'.repeat(Math.max(0, acc.length - 3));
  return startMasked + last3 + 'x';
};



const setMessageFromQuery = () => {
  if (route.query.message) {
    successMessage.value = route.query.message;
    // ลบ message จาก query เพื่อไม่ให้แสดงซ้ำ
    router.replace({ query: { ...route.query, message: undefined } });
  }
};

const clearSuccessMessage = () => {
  successMessage.value = '';
};

// Breadcrumb items
const breadcrumbItems = [
  { text: 'Home', route: null, isButton: true },
  { text: 'Profile' }
];


onMounted(async () => {
  // ตรวจสอบข้อความแจ้งเตือนจาก query parameter
  setMessageFromQuery();
  
  try {
    const token = localStorage.getItem('access_token');
    if (!token) throw new Error('Unauthorized');
    const payload = JSON.parse(atob(token.split('.')[1]));
    const userId = payload.id;
    const data = await fetcher.users.getProfile(userId);
    profile.value = {
      ...data,
      phoneNumberMasked: data.phoneNumber ? maskPhone(data.phoneNumber) : undefined,
      bankAccountMasked: data.bankAccount ? maskBankAccount(data.bankAccount) : undefined,
    };
  } catch (e) {
    error.value = true;
    errorMessage.value = e?.message || 'Failed to load profile';
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div class="container mx-auto p-4">
    <!-- Success Message -->
    <SuccessMessage 
      :message="successMessage" 
      @close="clearSuccessMessage"
    />
    
    <!-- Breadcrumb Navigation -->
    <BreadcrumbNavigation :items="breadcrumbItems">
      <template #home-button>
        <HomeButton />
      </template>
    </BreadcrumbNavigation>
    
    <h2>Profile</h2>
    <div v-if="loading">Loading...</div>
    <ErrorDisplay v-else-if="error" :message="errorMessage" />
    <div v-else class="space-y-2">
      <p class="itbms-nickname"><b>Nickname:</b> {{ profile.nickName }}</p>
      <p class="itbms-email"><b>Email:</b> {{ profile.email }}</p>
      <p class="itbms-fullname"><b>Full name:</b> {{ profile.fullName }}</p>
      <p class="itbms-type"><b>User type:</b> {{ profile.userType }}</p>
      <template v-if="profile.userType === 'SELLER'">
        <p class="itbms-mobile"><b>Mobile Phone Number:</b> {{ profile.phoneNumberMasked }}</p>
        <p class="itbms-bankAccount"><b>Bank Name:</b> {{ profile.bankName }}</p>
        <p class="itbms-bankName"><b>Bank Account Number:</b> {{ profile.bankAccountMasked }}</p>
      </template>
      <div class="space-x-2">
        <router-link class="btn" to="/profile/edit">Edit Profile</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.btn { display:inline-block; padding: 6px 12px; border: 1px solid #ccc; border-radius:4px; }
</style>


