<script setup>
import { useRouter } from 'vue-router';
const router = useRouter();
const goHome = () => router.push('/');
const goToRegister = () => router.push('/register');
const goToSignIn = () => router.push('/signin');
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
