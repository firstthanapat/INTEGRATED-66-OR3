import SaleItemsAPI from '@/libs/api/SaleitemsAPI';
import BrandsAPI from '@/libs/api/BrandsAPI';

const saleitems = new SaleItemsAPI(import.meta.env.VITE_API_URL);
const brands = new BrandsAPI(import.meta.env.VITE_API_URL);

export default {
    saleitems,
    brands
};
