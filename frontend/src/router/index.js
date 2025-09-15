import { createRouter, createWebHistory } from 'vue-router';
import LoadingPage from '../views/Home.vue';
import SaleItemsGalleryView from '../views/saleitems/SaleItemsGalleryView.vue';
import SaleItemsDetailsView from '@/views/saleitems/SaleItemsDetailsView.vue';
import AddSaleItemView from '@/views/saleitems/AddSaleItemView.vue';
import EditSaleItemView from '@/views/saleitems/EditSaleItemView.vue';
import SaleItemsListView from '@/views/saleitems/SaleItemsListView.vue';
import BrandListView from '@/views/brands/BrandListView.vue';
import AddBrandView from '@/views/brands/AddBrandView.vue';
import EditBrandView from '@/views/brands/EditBrandView.vue';
import RegisterView from '@/views/RegisterView.vue';
import EmailVerificationView from '@/views/EmailVerificationView.vue';
import SignInView from '@/views/SignInView.vue';
import ProfileView from '@/views/ProfileView.vue';
import EditProfileView from '@/views/EditProfileView.vue';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes :[
    { path: '/', name: 'homepage', component: LoadingPage },
    { path: '/register', name: 'register', component: RegisterView },
    { path: '/signin', name: 'signin', component: SignInView },
    { path: '/verify-email', name: 'verify-email', component: EmailVerificationView },
    { path: '/sale-items-gallery', name: 'sale-items-gallery', component: SaleItemsGalleryView },
    { path: '/sale-items', name: 'sale-items', component: SaleItemsGalleryView },
    { path: '/sale-items/:id', name: 'sale-item-details', component: SaleItemsDetailsView },
    { path: '/sale-items/add', name: 'add-sale-item', component: AddSaleItemView },
    { path: '/sale-items/:id/edit', name: 'edit-sale-item', component: EditSaleItemView },
    { path: '/sale-items/list', name: 'list-sale-item', component: SaleItemsListView },
    { path: '/brands', name: 'list-brand-item', component: BrandListView},
    { path: '/brands/add', name: 'add-brand-item', component: AddBrandView },
    { path: '/brands/:id/edit', name: 'edit-brand', component: EditBrandView }
    ,{ path: '/profile', name: 'profile', component: ProfileView }
    ,{ path: '/profile/edit', name: 'profile-edit', component: EditProfileView }
  ]
});

export default router; 