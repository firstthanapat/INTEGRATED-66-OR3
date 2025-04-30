import { createRouter, createWebHistory } from 'vue-router';
import LoadingPage from '../components/LoadingPage.vue';
import SaleItems from '../components/SaleItems.vue';



const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes :[
    { path: '/', name: 'homepage', component: LoadingPage },
    { path: '/sale-items', name: 'sale-items', component: SaleItems }
  ]
});

export default router; 