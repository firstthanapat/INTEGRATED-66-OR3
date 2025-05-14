import { createRouter, createWebHistory } from 'vue-router';
import LoadingPage from '../views/Home.vue';
import SaleItems from '../components/saleitems/SaleItemsGallery.vue';
import SaleItemsDetails from '@/components/shares/SaleItemsDetails.vue';
import AddSaleItem from '@/components/shares/AddEditSaleItem.vue';
import SaleItemsList from '@/components/saleitems/SaleItemsList.vue';
import BrandList from '@/components/brands/BrandList.vue';
import AddBrand from '@/components/brands/AddBrand.vue';
import EditBrand from '@/components/brands/EditBrand.vue';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes :[
    { path: '/', name: 'homepage', component: LoadingPage },
    { path: '/sale-items', name: 'sale-items', component: SaleItems },
    { path: '/sale-items/:id', name: 'sale-item-details', component: SaleItemsDetails },
    { path: '/sale-items/add', name: 'add-sale-item', component: AddSaleItem },
    { path: '/sale-items/:id/edit', name: 'edit-sale-item', component: AddSaleItem },
    { path: '/sale-items/list', name: 'list-sale-item', component: SaleItemsList },
    { path: '/sale-items/list/brands', name: 'list-brand-item', component: BrandList},
     { path: '/sale-items/brands/add', name: 'add-brand-item', component: AddBrand },
     { path: '/sale-items/brands/:id/edit', name: 'edit-brand', component: EditBrand }
  
  ]
});

export default router; 