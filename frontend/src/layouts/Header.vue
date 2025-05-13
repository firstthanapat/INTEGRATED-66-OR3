<script setup>
import { useRouter } from 'vue-router';
const router = useRouter();
const goHome = () => router.push('/');
</script>

<template>
  <header class="bg-blue-500 text-white shadow-md sticky top-0 z-50">
    <nav class="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
      <!-- Logo -->
      <div class="flex items-center gap-2 cursor-pointer" @click="goHome">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 7h18M3 12h18M3 17h18" />
        </svg>
        <span class="text-white text-2xl font-bold tracking-wide">ITB MSHOP</span>
      </div>

      <!-- Menu -->
      <div class="flex items-center gap-4">
        <button class="text-sm text-white hover:text-blue-100 hover:underline transition px-4 py-1.5 rounded-md">Sign In</button>
        <button class="text-sm bg-white text-blue-600 hover:bg-blue-100 transition px-4 py-1.5 rounded-md font-semibold">Register</button>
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
