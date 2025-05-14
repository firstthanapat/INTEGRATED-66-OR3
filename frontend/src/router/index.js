import { createRouter, createWebHistory } from 'vue-router';
import LoadingPage from '../views/Home.vue';
import SaleItems from '../components/SaleItemsGallery.vue';
import SaleItemsDetails from '@/components/shares/SaleItemsDetails.vue';
import AddSaleItem from '@/components/shares/AddEditSaleItem.vue';
import SaleItemsList from '@/components/SaleItemsList.vue';
import BrandList from '@/components/BrandList.vue';
import AddBrand from '@/components/AddBrand.vue';


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes :[
    { path: '/', name: 'homepage', component: LoadingPage },
    { path: '/sale-items', name: 'sale-items', component: SaleItems },
    { path: '/sale-items/:id', name: 'sale-item-details', component: SaleItemsDetails },
    { path: '/sale-items/add', name: 'add-sale-item', component: AddSaleItem },
    { path: '/sale-items/:id/edit', name: 'edit-sale-item', component: AddSaleItem },
    { path: '/sale-items/list', name: 'list-sale-item', component: SaleItemsList },
    { path: '/sale-items/list/brand', name: 'list-brand-item', component: BrandList},
     { path: '/sale-items/add/brand', name: 'add-brand-item', component: AddBrand },
  ]
});

export default router; 