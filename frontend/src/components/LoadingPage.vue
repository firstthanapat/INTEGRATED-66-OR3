<script setup>

</script> 
<template>
  <div class="min-h-screen flex justify-center items-center bg-gradient-to-br from-gray-50 to-gray-200">
    <div class="text-center p-8 bg-white rounded-xl shadow-lg">
      <!-- Loading Spinner -->
      <div class="w-12 h-12 border-4 border-gray-200 border-t-blue-500 rounded-full animate-spin mx-auto mb-8"></div>
      
      <!-- Title -->
      <h1 class="text-4xl font-bold text-gray-800 mb-4">Welcome to ITBMS</h1>
      
      <!-- Subtitle -->
      <p class="text-xl text-gray-600 mb-8">Your one-stop shop for all your needs</p>
      
      <!-- Shop Now Button -->
      <router-link 
        to="/sale-items" 
        class="itbms-shopnow inline-block px-8 py-4 bg-blue-500 text-white font-bold rounded-lg transition-all duration-300 hover:bg-blue-600 hover:-translate-y-1 hover:shadow-lg"
      >
        Shop Now
      </router-link>
    </div>
  </div>
</template>

