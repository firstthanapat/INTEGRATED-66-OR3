import SaleItemsAPI from '@/services/saleitem/SaleitemsAPI';
import BrandsAPI from '@/services/brand/BrandsAPI';


const saleitems = new SaleItemsAPI(import.meta.env.VITE_API_URL);
const brands = new BrandsAPI(import.meta.env.VITE_API_URL);


export default {
    saleitems,
    brands

};
