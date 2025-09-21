<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import fetcher from '@/libs/fetcher';

const router = useRouter();
const isAuthenticated = ref(false);
const userNickname = ref('');

const goHome = () => router.push('/');
const goToRegister = () => router.push('/register');
const goToSignIn = () => router.push('/signin');
const goToProfile = () => router.push('/profile');

const logout = () => {
  fetcher.users.logout().finally(() => {
    // Clear all user data from localStorage
    localStorage.removeItem('userNickname');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
    
    // Update UI state
    isAuthenticated.value = false;
    userNickname.value = '';
    
    // Dispatch logout event
    window.dispatchEvent(new CustomEvent('logoutSuccess'));
    
    // Redirect to home
    router.push('/');
  });
};

const checkAuthStatus = async () => {
  try {
    // Check if user has userId in localStorage (indicates login)
    const userId = localStorage.getItem('userId');
    const nickname = localStorage.getItem('userNickname');
    
    if (userId && nickname) {
      // User is logged in
      isAuthenticated.value = true;
      userNickname.value = nickname;
    } else {
      // User is not logged in
      isAuthenticated.value = false;
      userNickname.value = '';
    }
  } catch (error) {
    console.error('Error checking auth status:', error);
    isAuthenticated.value = false;
    userNickname.value = '';
  }
};


const handleStorageChange = (e) => {
  if (e.key === 'userNickname' || e.key === 'userRole' || e.key === 'userId') {
    checkAuthStatus();
  }
};


const handleLoginSuccess = () => {
  checkAuthStatus();
};


const handleLogoutSuccess = () => {
  checkAuthStatus();
};

onMounted(async () => {
  await checkAuthStatus();
  
  // Listen for storage changes (user data updates)
  window.addEventListener('storage', handleStorageChange);
  
  // Listen for login/logout events
  window.addEventListener('loginSuccess', handleLoginSuccess);
  window.addEventListener('logoutSuccess', handleLogoutSuccess);
});

onUnmounted(() => {
 
  window.removeEventListener('storage', handleStorageChange);
  window.removeEventListener('loginSuccess', handleLoginSuccess);
  window.removeEventListener('logoutSuccess', handleLogoutSuccess);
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
            class="text-sm text-white hover:text-blue-100 hover:underline transition px-4 py-1.5 rounded-md"
          >
            Sign In
          </button>
          <button 
            @click="goToRegister"
            class="text-sm bg-white text-blue-600 hover:bg-blue-100 transition px-4 py-1.5 rounded-md font-semibold"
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
