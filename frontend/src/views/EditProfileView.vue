<script setup>
import { ref, computed, onMounted } from 'vue';
import ErrorDisplay from '@/components/common/ErrorDisplay.vue';
import HomeButton from '@/components/common/HomeButton.vue';
import BreadcrumbNavigation from '@/components/common/BreadcrumbNavigation.vue';
import { validateNickname, validateFullName } from '@/utils/validation';
import fetcher from '@/libs/fetcher';
import { useRouter } from 'vue-router';

const router = useRouter();
const loading = ref(true);
const saving = ref(false);
const error = ref(false);
const errorMessage = ref('');
const original = ref(null);
const form = ref({});
const masked = ref({ phone: '', account: '' });
const validationErrors = ref({});
// Use fetcher.users which is already configured with proper base URL

const changed = computed(() => {
  if (!original.value) return false;
  return form.value.nickName !== original.value.nickName || form.value.fullName !== original.value.fullName;
});

const isValid = computed(() => {
  const nicknameError = validateNickname(form.value.nickName);
  const fullNameError = validateFullName(form.value.fullName);
  
  validationErrors.value = {
    nickName: nicknameError,
    fullName: fullNameError
  };
  
  return !nicknameError && !fullNameError;
});

// Breadcrumb items
const breadcrumbItems = [
  { text: 'Home', route: null, isButton: true },
  { text: 'Profile', route: '/profile' },
  { text: 'Edit Profile' }
];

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

onMounted(async () => {
  try {
    const token = localStorage.getItem('access_token');
    const userId = JSON.parse(atob(token.split('.')[1])).id;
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
  // Validate form before saving
  if (!isValid.value) {
    error.value = true;
    errorMessage.value = 'Please fix validation errors before saving.';
    return;
  }
  
  saving.value = true;
  error.value = false;
  errorMessage.value = '';
  
  try {
    const token = localStorage.getItem('access_token');
    const userId = JSON.parse(atob(token.split('.')[1])).id;
    
    // Send form data as-is (trimming will be handled by backend)
    const payload = { 
      nickName: form.value.nickName, 
      fullName: form.value.fullName, 
      email: form.value.email 
    };
    
    const updatedProfile = await fetcher.users.updateProfile(userId, payload);
    
    // Update localStorage with new nickname (trimmed by backend)
    localStorage.setItem('userNickname', updatedProfile.nickName);
    
    // Dispatch custom event to notify Header component
    window.dispatchEvent(new CustomEvent('profileUpdated', { 
      detail: { nickname: updatedProfile.nickName } 
    }));
    
    // Redirect ไปหน้า profile พร้อมข้อความแจ้งเตือน
    router.push({
      path: '/profile',
      query: { message: 'Profile updated successfully!' }
    });
    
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
    <!-- Breadcrumb Navigation -->
    <BreadcrumbNavigation :items="breadcrumbItems">
      <template #home-button>
        <HomeButton :disabled="saving" />
      </template>
    </BreadcrumbNavigation>
    
    <h2>Edit Profile</h2>
    <div v-if="loading">Loading...</div>
    <ErrorDisplay v-else-if="error" :message="errorMessage" />
    <form v-else @submit.prevent="onSave" class="space-y-3">
       <div class="itbms-nickname">
         <label>Nickname</label>
         <input 
           type="text" 
           v-model="form.nickName" 
           :disabled="saving" 
           required
           :class="{ 'error': validationErrors.nickName }"
         >
         <div v-if="validationErrors.nickName" class="error-message">
           {{ validationErrors.nickName }}
         </div>
       </div>
       <div class="itbms-email">
         <label>Email</label>
         <input type="email" v-model="form.email" disabled>
       </div>
       <div class="itbms-fullname">
         <label>Full name</label>
         <input 
           type="text" 
           v-model="form.fullName" 
           :disabled="saving" 
           required
           :class="{ 'error': validationErrors.fullName }"
         >
         <div v-if="validationErrors.fullName" class="error-message">
           {{ validationErrors.fullName }}
         </div>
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
       <div class="space-x-2 itbms-save">
        <button class="btn" type="submit" :disabled="!changed || saving || !isValid">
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
input.error { border-color: #dc3545; }
label { display:block; margin-bottom:4px; }
div { margin-bottom:8px; }
.error-message { 
  color: #dc3545; 
  font-size: 0.875rem; 
  margin-top: 4px; 
}
</style>


