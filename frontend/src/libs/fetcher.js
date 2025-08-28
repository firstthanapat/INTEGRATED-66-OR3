import SaleItemsAPI from '@/services/saleitem/SaleitemsAPI';
import BrandsAPI from '@/services/brand/BrandsAPI';
import UsersAPI from '@/services/user/UsersAPI';

const saleitems = new SaleItemsAPI(import.meta.env.VITE_API_URL);
const brands = new BrandsAPI(import.meta.env.VITE_API_URL);
const users = new UsersAPI(import.meta.env.VITE_API_URL);

export default {
    saleitems,
    brands,
    users
};