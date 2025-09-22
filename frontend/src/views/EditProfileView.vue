<script setup>
import { ref, computed, onMounted } from 'vue';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import UsersAPI from '@/services/user/UsersAPI';
import { useRouter } from 'vue-router';

const router = useRouter();
const loading = ref(true);
const saving = ref(false);
const error = ref(false);
const errorMessage = ref('');
const original = ref(null);
const form = ref({});
const masked = ref({ phone: '', account: '' });
const api = new UsersAPI(import.meta.env.VITE_API_BASE || '/itb-mshop');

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
    const token = localStorage.getItem('access_token');
    const userId = JSON.parse(atob(token.split('.')[1])).id;
    const data = await api.getProfile(userId);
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
  saving.value = true;
  error.value = false;
  errorMessage.value = '';
  
  try {
    const token = localStorage.getItem('access_token');
    const userId = JSON.parse(atob(token.split('.')[1])).id;
    
    // Trim the form data before sending
    const payload = { 
      nickName: form.value.nickName?.trim(), 
      fullName: form.value.fullName?.trim(), 
      email: form.value.email?.trim() 
    };
    
    await api.updateProfile(userId, payload);
    
    // Update localStorage with new nickname (trimmed)
    localStorage.setItem('userNickname', payload.nickName);
    
    // Dispatch custom event to notify Header component
    window.dispatchEvent(new CustomEvent('profileUpdated', { 
      detail: { nickname: payload.nickName } 
    }));
    
    router.push('/profile');
  } catch (e) {
    error.value = true;
    errorMessage.value = e?.message || 'Failed to update profile';
  } finally {
    saving.value = false;
  }
};
</script>

<template>
  <div class="container mx-auto p-4">
    <h2>Edit Profile</h2>
    <div v-if="loading">Loading...</div>
    <ErrorDisplay v-else-if="error" :message="errorMessage" />
    <form v-else @submit.prevent="onSave" class="space-y-3">
      <div class="itbms-nickname">
        <label>Nickname</label>
        <input type="text" v-model="form.nickName" @blur="form.nickName = form.nickName?.trim()" :disabled="saving" required>
      </div>
      <div class="itbms-email">
        <label>Email</label>
        <input type="email" v-model="form.email" disabled>
      </div>
      <div class="itbms-fullname">
        <label>Full name</label>
        <input type="text" v-model="form.fullName" @blur="form.fullName = form.fullName?.trim()" :disabled="saving" required>
      </div>
      <div class="itbms-type">
        <label>Buyer</label>
        <input type="email" v-model="form.userType" disabled>
      </div>
      <div v-if="form.userType === 'SELLER'">
        <div class="itbms-mobile">
          <label>Mobile number</label>
          <input type="text" :value="masked.phone" disabled>
        </div>
        <div class="itbms-bankName">
          <label>Bank name</label>
          <input type="text" :value="form.bankName ? 'Provided' : ''" disabled>
        </div>
        <div class="itbms-bankAccount">
          <label>Bank account</label>
          <input type="text" :value="masked.account" disabled>
        </div>
      </div>
      <div class="space-x-2 itbms-nickname">
        <button class="btn" type="submit" :disabled="!changed || saving">
          {{ saving ? 'Saving...' : 'Save' }}
        </button>
        <router-link class="btn" to="/profile" :class="{ disabled: saving }">Cancel</router-link>
      </div>
    </form>
  </div>
</template>

<style scoped>
.btn { display:inline-block; padding: 6px 12px; border: 1px solid #ccc; border-radius:4px; }
.btn:disabled { opacity: 0.6; cursor: not-allowed; }
.btn.disabled { opacity: 0.6; cursor: not-allowed; pointer-events: none; }
input { border:1px solid #ccc; padding:6px; border-radius:4px; width: 320px; }
input:disabled { opacity: 0.6; cursor: not-allowed; background-color: #f5f5f5; }
label { display:block; margin-bottom:4px; }
div { margin-bottom:8px; }
</style>


