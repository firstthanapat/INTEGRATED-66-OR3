<script setup>
import { ref, onMounted } from 'vue';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import UsersAPI from '@/services/user/UsersAPI';

const loading = ref(true);
const error = ref(false);
const errorMessage = ref('');
const profile = ref({});
const api = new UsersAPI(import.meta.env.VITE_API_BASE || '/itb-mshop');

const maskPhone = (num) => {
  if (!num) return '';
  if (num.length < 4) return 'xxxx';
  const end = num.slice(-4);
  return 'xxxxx' + end.slice(0, 3) + 'x';
};

const maskBankAccount = (acc) => {
  if (!acc) return '';
  const last4 = acc.slice(-4);
  const startMasked = 'x'.repeat(Math.max(0, acc.length - 4));
  return startMasked + last4;
};

onMounted(async () => {
  try {
    const token = localStorage.getItem('access_token');
    if (!token) throw new Error('Unauthorized');
    const payload = JSON.parse(atob(token.split('.')[1]));
    const userId = payload.id;
    const data = await api.getProfile(userId);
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
    <h2>Profile</h2>
    <div v-if="loading">Loading...</div>
    <ErrorDisplay v-else-if="error" :message="errorMessage" />
    <div v-else class="space-y-2">
      <p class="itbms-nickname"><b>Nickname:</b> {{ profile.nickName }}</p>
      <p class="itbms-email"><b>Email:</b> {{ profile.email }}</p>
      <p class="itbms-fullname"><b>Full name:</b> {{ profile.fullName }}</p>
      <p class="itbms-type"><b>User type:</b> {{ profile.userType }}</p>
      <template v-if="profile.userType === 'SELLER'">
        <p class="itbms-mobile"><b>Phone:</b> {{ profile.phoneNumberMasked }}</p>
        <p class="itbms-bankAccount"><b>Bank:</b> {{ profile.bankName }}</p>
        <p class="itbms-bankName"><b>Account:</b> {{ profile.bankAccountMasked }}</p>
      </template>
      <router-link class="btn" to="/profile/edit">Edit Profile</router-link>
    </div>
  </div>
</template>

<style scoped>
.btn { display:inline-block; padding: 6px 12px; border: 1px solid #ccc; border-radius:4px; }
</style>


