<script setup>
</script>

<template>
  <div class="min-h-screen bg-gradient-to-br from-blue-50 via-white to-blue-100 flex items-center justify-center px-4">
    <div class="max-w-4xl w-full bg-white shadow-xl rounded-3xl overflow-hidden flex flex-col md:flex-row">
      
      <!-- Left: Text Content -->
      <div class="flex-1 p-8 flex flex-col justify-center text-center md:text-left">
        <h1 class="text-4xl md:text-5xl font-bold text-blue-700 mb-4 leading-tight">
          Discover the Latest <br />
          <span class="text-blue-500">Smartphones</span> with ITBMS
        </h1>
        <p class="text-gray-600 text-lg mb-6">
          Shop iPhone, Samsung, and more with exclusive deals you won't want to miss.
        </p>
        <router-link 
          to="/sale-items"
          class=" itbms-shopnow inline-block px-6 py-3 bg-blue-600 text-white text-base font-semibold rounded-xl shadow-md transition hover:bg-blue-700 hover:-translate-y-1 hover:shadow-lg"
        >
          Shop Now
        </router-link>
        <router-link 
          to="/sale-items/list"
          class="itbms-seller
                inline-block px-6 py-3 bg-blue-600 text-white text-base font-semibold rounded-xl shadow-md transition hover:bg-blue-700 hover:-translate-y-1 hover:shadow-lg"
        >
          SELLER
        </router-link>
      </div>

      <!-- Right: Phone SVG Image -->
      <div class="hidden md:block flex-1 bg-gradient-to-br from-blue-100 to-blue-300 flex items-center justify-center p-6">
        <!-- SVG Logo -->
        <svg id="OBJECT" viewBox="0 0 512 512" xmlns="http://www.w3.org/2000/svg" class="w-48 h-48">
          <rect class="cls-1" height="497" rx="40" ry="40" width="350" x="81" y="7.5"/>
          <path class="cls-2" d="M391,512H121a47.56,47.56,0,0,1-47.5-47.5V47.5A47.56,47.56,0,0,1,121,0H391a47.56,47.56,0,0,1,47.5,47.5v417A47.56,47.56,0,0,1,391,512ZM121,15A32.54,32.54,0,0,0,88.5,47.5v417A32.54,32.54,0,0,0,121,497H391a32.54,32.54,0,0,0,32.5-32.5V47.5A32.54,32.54,0,0,0,391,15Z"/>
          <path class="cls-3" d="M376,56H280a24,24,0,0,1-48,0H136a20,20,0,0,0-20,20V436a20,20,0,0,0,20,20H376a20,20,0,0,0,20-20V76A20,20,0,0,0,376,56Z"/>
          <path class="cls-2" d="M376,463.5H136A27.54,27.54,0,0,1,108.5,436V76A27.54,27.54,0,0,1,136,48.5h96a7.5,7.5,0,0,1,7.5,7.5,16.5,16.5,0,0,0,33,0,7.5,7.5,0,0,1,7.5-7.5h96A27.54,27.54,0,0,1,403.5,76V436A27.54,27.54,0,0,1,376,463.5ZM136,63.5A12.52,12.52,0,0,0,123.5,76V436A12.52,12.52,0,0,0,136,448.5H376A12.52,12.52,0,0,0,388.5,436V76A12.52,12.52,0,0,0,376,63.5H286.6a31.5,31.5,0,0,1-61.19,0Z"/>
          <path class="cls-2" d="M256.05,63.5A7.55,7.55,0,0,1,248.5,56,7.46,7.46,0,0,1,256,48.5h.1a7.5,7.5,0,0,1,0,15Z"/>
        </svg>
      </div>

    </div>
  </div>
</template>

<style scoped>
.cls-1 {
  fill: #bddbff;
}
.cls-2 {
  fill: #3d9ae2;
}
.cls-3 {
  fill: #fff;
}
</style>
