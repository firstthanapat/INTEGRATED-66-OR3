import { createRouter, createWebHistory } from 'vue-router';
import LoadingPage from '../views/Home.vue';
import SaleItemsGallery from '../components/users/SaleItemsGallery.vue';
import SaleItemsDetails from '@/components/SaleItemsDetails.vue';
import AddSaleItem from '@/components/users/AddSaleItem.vue';
import SaleItemsTable from '@/components/admins/SaleItemsTable.vue';
import BrandList from '@/components/admins/BrandList.vue';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes :[
    { path: '/', name: 'homepage', component: LoadingPage },
    { path: '/sale-items', name: 'sale-items-gallery', component: SaleItemsGallery },
    { path: '/sale-items/:id', name: 'sale-item-details', component: SaleItemsDetails },
    { path: '/sale-items/add', name: 'add-sale-item', component: AddSaleItem },
    { path: '/sale-items/:id/edit', name: 'edit-sale-item', component: AddSaleItem },
    { path: '/sale-items/list', name: 'sale-items-list', component: SaleItemsTable },
    { path: '/sale-items/list/brand', name: 'list-brand-item', component: BrandList}
  ]
});

export default router; 