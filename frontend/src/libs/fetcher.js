import SaleItemsAPI from '@/libs/api/SaleitemsAPI';

const saleitems = new SaleItemsAPI(import.meta.env.VITE_API_URL);

export default {
    saleitems
};
