<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';
import tokenManager from '@/libs/TokenManager';

const router = useRouter();
const isAuthenticated = ref(false);
const userNickname = ref('');

const goHome = () => router.push('/');
const goToRegister = () => router.push('/register');
const goToSignIn = () => router.push('/signin');
const goToProfile = () => router.push('/profile');

const logout = () => {
  fetcher.users.logout().finally(() => {
    isAuthenticated.value = false;
    userNickname.value = '';
    window.dispatchEvent(new CustomEvent('logoutSuccess'))
    router.push('/');
  });
};

const checkAuthStatus = () => {
  isAuthenticated.value = fetcher.users.isAuthenticated();
  console.log('checkAuthStatus - isAuthenticated:', isAuthenticated.value);
  
  if (isAuthenticated.value) {
    const nickname = localStorage.getItem('userNickname');
    console.log('checkAuthStatus - nickname from localStorage:', nickname);
    userNickname.value = nickname || '';
    console.log('checkAuthStatus - userNickname.value set to:', userNickname.value);
  } else {
    userNickname.value = '';
  }
};


const handleStorageChange = (e) => {
  if (e.key === 'access_token' || e.key === 'userNickname') {
    checkAuthStatus();
  }
};


const handleLoginSuccess = () => {
  checkAuthStatus();
};


const handleLogoutSuccess = () => {
  checkAuthStatus();
};

const handleProfileUpdated = (e) => {
  if (e.detail && e.detail.nickname) {
    userNickname.value = e.detail.nickname;
    console.log('Profile updated - nickname changed to:', e.detail.nickname);
  }
};

onMounted(() => {
  console.log('Header mounted - localStorage contents:');
  console.log('access_token:', localStorage.getItem('access_token'));
  console.log('userNickname:', localStorage.getItem('userNickname'));
  
  checkAuthStatus();
  
  window.addEventListener('storage', handleStorageChange);
  window.addEventListener('loginSuccess', handleLoginSuccess);
  window.addEventListener('logoutSuccess', handleLogoutSuccess);
  window.addEventListener('profileUpdated', handleProfileUpdated);
});

onUnmounted(() => {
 
  window.removeEventListener('storage', handleStorageChange);
  window.removeEventListener('loginSuccess', handleLoginSuccess);
  window.removeEventListener('logoutSuccess', handleLogoutSuccess);
  window.removeEventListener('profileUpdated', handleProfileUpdated);
});
</script>

<template>
  <header class="bg-blue-500 text-white shadow-md sticky top-0 z-50">
    <nav class="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
      <!-- Logo -->
      <div class="flex items-center gap-2 cursor-pointer" @click="goHome">
        <span class="text-white text-2xl font-bold tracking-wide">ITB MSHOP</span>
      </div>

      <!-- Menu -->
      <div class="flex items-center gap-4">
        <template v-if="isAuthenticated">
          <!-- Authenticated user menu -->
          <span class="text-sm text-white">
            Welcome, <span class="font-semibold itbms-nickname">{{ userNickname }}</span>
          </span>
          <button 
            @click="goToProfile"
            class="text-sm text-white hover:text-blue-100 hover:underline transition px-4 py-1.5 rounded-md itbms-profile"
          >
            Profile
          </button>
          <button 
            @click="logout"
            class="text-sm text-white hover:text-blue-100 hover:underline transition px-4 py-1.5 rounded-md itbms-logout"
          >
            Logout
          </button>
        </template>
        <template v-else>
          <!-- Guest user menu -->
          <button 
            @click="goToSignIn"
            class="text-sm text-white hover:text-blue-100 hover:underline transition px-4 py-1.5 rounded-md itbms-signin"
          >
            Sign In
          </button>
          <button 
            @click="goToRegister"
            class="text-sm bg-white text-blue-600 hover:bg-blue-100 transition px-4 py-1.5 rounded-md font-semibold itmbs-register"
          >
            Register
          </button>
        </template>
      </div>
    </nav>
  </header>
</template>

<style scoped>
/* Optional soft shadow */
header {
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
}
</style>
