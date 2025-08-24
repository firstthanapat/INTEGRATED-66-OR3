import SaleItemsAPI from '@/services/saleitem/SaleitemsAPI';
import BrandsAPI from '@/services/brand/BrandsAPI';

// Fetcher function for making HTTP requests
export const fetcher = async (url, options = {}) => {
  console.log('Fetcher called with:', { url, options })
  
  const defaultOptions = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const config = {
    ...defaultOptions,
    ...options,
    headers: {
      ...defaultOptions.headers,
      ...options.headers,
    },
  };

  // Remove Content-Type header if body is FormData
  if (options.body instanceof FormData) {
    delete config.headers['Content-Type'];
    console.log('Removed Content-Type header for FormData')
  }

  console.log('Final config:', config)
  return fetch(url, config);
};

const saleitems = new SaleItemsAPI(import.meta.env.VITE_API_URL);
const brands = new BrandsAPI(import.meta.env.VITE_API_URL);

export default {
    saleitems,
    brands,
    fetcher
};
