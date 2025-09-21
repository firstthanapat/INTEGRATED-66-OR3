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
import fetcher from '@/libs/fetcher';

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
    { path: '/sale-items/list', name: 'list-sale-item', component: SaleItemsListView, meta: { requiresAuth: true, requiresSeller: true } },
    { path: '/brands', name: 'list-brand-item', component: BrandListView},
    { path: '/brands/add', name: 'add-brand-item', component: AddBrandView },
    { path: '/brands/:id/edit', name: 'edit-brand', component: EditBrandView }
    ,{ path: '/profile', name: 'profile', component: ProfileView }
    ,{ path: '/profile/edit', name: 'profile-edit', component: EditProfileView }
  ]
});

// Navigation guard to check authentication and user role
router.beforeEach(async (to, from, next) => {
  // Check if route requires authentication
  if (to.meta.requiresAuth) {
    try {
      const isAuthenticated = await fetcher.users.isAuthenticated();
      if (!isAuthenticated) {
        // Redirect to sign in if not authenticated
        next('/signin');
        return;
      }
      
      // Check if route requires seller role
      if (to.meta.requiresSeller) {
        const userRole = fetcher.users.getUserRole();
        if (userRole !== 'SELLER') {
          // Redirect buyer to gallery page
          next('/sale-items-gallery');
          return;
        }
      }
    } catch (error) {
      console.error('Error checking authentication:', error);
      // If there's an error checking auth, redirect to sign in
      next('/signin');
      return;
    }
  }
  
  next();
});

export default router; 