import { createRouter, createWebHistory } from 'vue-router';
import LoadingPage from '../components/LoadingPage.vue';
import SaleItems from '../components/SaleItems.vue';

const routes = [
  { path: '/', name: 'homepage', component: LoadingPage },
  { path: '/sale-items', name: 'sale-items', component: SaleItems }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

export default router; 