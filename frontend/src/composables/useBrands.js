import { ref } from 'vue';
import fetcher from '@/libs/fetcher';

export function useBrands() {
  const brands = ref([]);
  const loading = ref(false);
  const error = ref(null);

  const fetchBrands = async () => {
    try {
      loading.value = true;
      error.value = null;
      brands.value = await fetcher.brands.getBrands();
    } catch (err) {
      error.value = 'Failed to load brands';
      console.error('Error loading brands:', err);
    } finally {
      loading.value = false;
    }
  };

  const fetchBrandById = async (id) => {
    try {
      loading.value = true;
      error.value = null;
      const result = await fetcher.brands.getBrandById(id);
      return result;
    } catch (err) {
      error.value = 'Failed to load brand';
      console.error('Error loading brand:', err);
      throw err;
    } finally {
      loading.value = false;
    }
  };

  const createBrand = async (brandData) => {
    try {
      loading.value = true;
      error.value = null;
      const result = await fetcher.brands.createBrand(brandData);
      return result;
    } catch (err) {
      error.value = 'Failed to create brand';
      console.error('Error creating brand:', err);
      throw err;
    } finally {
      loading.value = false;
    }
  };

  const updateBrand = async (id, brandData) => {
    try {
      loading.value = true;
      error.value = null;
      const result = await fetcher.brands.updateBrand(id, brandData);
      return result;
    } catch (err) {
      error.value = 'Failed to update brand';
      console.error('Error updating brand:', err);
      throw err;
    } finally {
      loading.value = false;
    }
  };

  const deleteBrand = async (id) => {
    try {
      loading.value = true;
      error.value = null;
      const result = await fetcher.brands.delete(id);
      return result;
    } catch (err) {
      error.value = 'Failed to delete brand';
      console.error('Error deleting brand:', err);
      throw err;
    } finally {
      loading.value = false;
    }
  };

  return {
    brands,
    loading,
    error,
    fetchBrands,
    fetchBrandById,
    createBrand,
    updateBrand,
    deleteBrand
  };
} 