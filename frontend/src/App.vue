<script setup>
import Header from './layouts/Header.vue';
import MessageDisplay from './components/common/MessageDisplay.vue';
</script>

<template>
  <Header />
  <router-view />
  <MessageDisplay />
</template>
