<script setup>
import { ref, computed, onMounted } from 'vue';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import fetcher from '@/libs/fetcher';
import { useRouter } from 'vue-router';

const router = useRouter();
const loading = ref(true);
const error = ref(false);
const errorMessage = ref('');
const original = ref(null);
const form = ref({});
const masked = ref({ phone: '', account: '' });

const changed = computed(() => {
  if (!original.value) return false;
  return form.value.nickName !== original.value.nickName || form.value.fullName !== original.value.fullName;
});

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
    // Get user ID from localStorage (stored during login)
    const userId = localStorage.getItem('userId');
    if (!userId) throw new Error('Unauthorized');
    
    const data = await fetcher.users.getProfile(userId);
    original.value = { ...data };
    form.value = { ...data };
    masked.value.phone = data.phoneNumber ? maskPhone(data.phoneNumber) : '';
    masked.value.account = data.bankAccount ? maskBankAccount(data.bankAccount) : '';
  } catch (e) {
    error.value = true;
    errorMessage.value = e?.message || 'Failed to load profile';
  } finally {
    loading.value = false;
  }
});

const onSave = async () => {
  try {
    // Get user ID from localStorage (stored during login)
    const userId = localStorage.getItem('userId');
    if (!userId) throw new Error('Unauthorized');
    
    const payload = { nickName: form.value.nickName, fullName: form.value.fullName, email: form.value.email };
    await fetcher.users.updateProfile(userId, payload);
    router.push('/profile');
  } catch (e) {
    error.value = true;
    errorMessage.value = e?.message || 'Failed to update profile';
  }
};
</script>

<template>
  <div class="container mx-auto p-4">
    <h2>Edit Profile</h2>
    <div v-if="loading">Loading...</div>
    <ErrorDisplay v-else-if="error" :message="errorMessage" />
    <form v-else @submit.prevent="onSave" class="space-y-3">
      <div>
        <label>Email</label>
        <input type="email" v-model="form.email" disabled>
      </div>
      <div>
        <label>Full name</label>
        <input type="text" v-model="form.fullName" required>
      </div>
      <div>
        <label>Nickname</label>
        <input type="text" v-model="form.nickName" required>
      </div>
      <div v-if="form.userType === 'SELLER'">
        <div>
          <label>Mobile number</label>
          <input type="text" :value="masked.phone" disabled>
        </div>
        <div>
          <label>Bank name</label>
          <input type="text" :value="form.bankName ? 'Provided' : ''" disabled>
        </div>
        <div>
          <label>Bank account</label>
          <input type="text" :value="masked.account" disabled>
        </div>
      </div>
      <div class="space-x-2">
        <button class="btn" type="submit" :disabled="!changed">Save</button>
        <router-link class="btn" to="/profile">Cancel</router-link>
      </div>
    </form>
  </div>
</template>

<style scoped>
.btn { display:inline-block; padding: 6px 12px; border: 1px solid #ccc; border-radius:4px; }
input { border:1px solid #ccc; padding:6px; border-radius:4px; width: 320px; }
label { display:block; margin-bottom:4px; }
div { margin-bottom:8px; }
</style>


