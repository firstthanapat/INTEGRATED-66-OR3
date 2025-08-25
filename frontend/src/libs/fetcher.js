import SaleItemsAPI from '@/services/saleitem/SaleitemsAPI';
import BrandsAPI from '@/services/brand/BrandsAPI';
import UsersAPI from '@/services/user/UsersAPI';
import UserAPI from '@/services/user/UserAPI';

const saleitems = new SaleItemsAPI(import.meta.env.VITE_API_URL);
const brands = new BrandsAPI(import.meta.env.VITE_API_URL);
const users = new UsersAPI(import.meta.env.VITE_API_URL);
const user = new UserAPI(import.meta.env.VITE_API_URL);

export default {
    saleitems,
    brands,
    users,
    user
};