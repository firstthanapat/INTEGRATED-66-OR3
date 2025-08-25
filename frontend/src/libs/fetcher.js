import SaleItemsAPI from '@/services/saleitem/SaleitemsAPI';
import BrandsAPI from '@/services/brand/BrandsAPI';

// Fetcher function for making HTTP requests
export const fetcher = async (url, options = {}) => {
  console.log('Fetcher called with:', { url, options })
  
  // Construct full URL with base path
  const baseURL = import.meta.env.VITE_API_URL || '/or3/itb-mshop';
  const fullURL = url.startsWith('http') ? url : `${baseURL}${url}`;
  
  console.log('Full URL:', fullURL)
  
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
  return fetch(fullURL, config);
};

const saleitems = new SaleItemsAPI(import.meta.env.VITE_API_URL || '/or3/itb-mshop');
const brands = new BrandsAPI(import.meta.env.VITE_API_URL || '/or3/itb-mshop');

export default {
    saleitems,
    brands,
    fetcher
};
