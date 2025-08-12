import SaleItemsAPI from '@/services/saleitem/SaleitemsAPI';
import BrandsAPI from '@/services/brand/BrandsAPI';
import SaleitemImagesAPI from '@/services/saleitem/SaleitemImagesAPI';

const saleitems = new SaleItemsAPI(import.meta.env.VITE_API_URL);
const brands = new BrandsAPI(import.meta.env.VITE_API_URL);
const saleitemImages = new SaleitemImagesAPI(import.meta.env.VITE_API_URL);

export default {
    saleitems,
    brands,
    saleitemImages
};
