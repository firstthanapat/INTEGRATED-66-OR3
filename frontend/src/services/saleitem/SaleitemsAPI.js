export default class SaleItemsAPI {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
    }
    async getSaleItems() {
        try {
            const response = await fetch(`${this.baseUrl}/v1/sale-items`);
            if (!response.ok) {
                throw new Error('Failed to fetch sale items');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching sale items:', error);
            throw error;
        }
    }

     async getSaleItemsList() {
        try {
            const response = await fetch(`${this.baseUrl}/v1/sale-items/list`);
            if (!response.ok) {
                throw new Error('Failed to fetch sale items');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching sale items:', error);
            throw error;
        }
    }

    async getSaleItemById(id) {
        try {
            const response = await fetch(`${this.baseUrl}/v1/sale-items/${id}`);
            if (!response.ok) {
                throw new Error('Failed to fetch sale item');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching sale item:', error);
            throw error;
        }
    }

    // New method for getting sale item with images using v2 endpoint
    async getSaleItemByIdV2(id) {
        try {
            const response = await fetch(`${this.baseUrl}/v2/sale-items/${id}`);
            if (!response.ok) {
                throw new Error('Failed to fetch sale item');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching sale item:', error);
            throw error;
        }
    }

    async addSaleItem(saleItemData) {
        try {
            const response = await fetch(`${this.baseUrl}/v1/sale-items`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(saleItemData)
            });
            if (!response.ok) {
                throw new Error('Failed to add sale item');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error adding sale item:', error);
            throw error;
        }
    }

    // Removed image-upload endpoint in frontend layer; use JSON-only add endpoint instead

    async updateSaleItem(id, saleItemData) {
        try {
            const response = await fetch(`${this.baseUrl}/v1/sale-items/${id}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(saleItemData)
            });
            if (!response.ok) {
                throw new Error('Failed to update sale item');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error updating sale item:', error);
            throw error;
        }
    }

    // Update sale item with images using v2 endpoint (replacement semantics)
    async updateSaleItemWithImagesV2(id, saleItemData = null, images = []) {
        try {
            const formData = new FormData();
            
            // Append sale item fields (optional) similar to POST v2
            if (saleItemData) {
                if (saleItemData.model !== undefined) formData.append('model', saleItemData.model ?? '');
                if (saleItemData.description !== undefined) formData.append('description', saleItemData.description ?? '');
                if (saleItemData.price !== undefined) formData.append('price', saleItemData.price ?? '');
                if (saleItemData.ramGb !== undefined) formData.append('ramGb', saleItemData.ramGb ?? '');
                if (saleItemData.screenSizeInch !== undefined) formData.append('screenSizeInch', saleItemData.screenSizeInch ?? '');
                if (saleItemData.quantity !== undefined) formData.append('quantity', saleItemData.quantity ?? '');
                if (saleItemData.storageGb !== undefined) formData.append('storageGb', saleItemData.storageGb ?? '');
                if (saleItemData.color !== undefined) formData.append('color', saleItemData.color ?? '');
                if (saleItemData.brand && saleItemData.brand.id !== undefined) formData.append('brand.id', saleItemData.brand.id);
                if (saleItemData.brand && saleItemData.brand.name !== undefined) formData.append('brand.name', saleItemData.brand.name ?? '');
            }
            
            // Add files in order
            images.forEach((file) => {
                if (file) {
                    formData.append('images', file);
                }
            });

            const response = await fetch(`${this.baseUrl}/v2/sale-items/${id}`, {
                method: 'PUT',
                body: formData
            });
            
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(`Failed to update sale item: ${errorText}`);
            }
            
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error updating sale item with images v2:', error);
            throw error;
        }
    }

    // Removed image-upload PUT v2 in frontend layer; edits will use JSON-only update

    async deleteSaleItem(id) {
        try {
            const response = await fetch(`${this.baseUrl}/v1/sale-items/${id}`, {
                method: 'DELETE',
            });
            if (response.status === 404) {
                throw new Error('404 - Sale item not found');
            }
            if (!response.ok) {
                throw new Error('Failed to delete sale item');
            }
            return { success: true };
        } catch (error) {
            console.error('Error deleting sale item:', error);
            throw error;
        }
    }

    // New method for deleting sale item with images (v2)
    async deleteSaleItemV2(id) {
        try {
            const response = await fetch(`${this.baseUrl}/v2/sale-items/${id}`, {
                method: 'DELETE',
            });
            if (response.status === 404) {
                throw new Error('404 - Sale item not found');
            }
            if (!response.ok) {
                throw new Error('Failed to delete sale item');
            }
            return { success: true };
        } catch (error) {
            console.error('Error deleting sale item:', error);
            throw error;
        }
    }
   
    async getSaleItemsPaginated({ page = 0, size = 10, filterBrands = [], filterPriceRanges = [], filterStorageSizes = [], sortField = '', sortDirection = 'asc', searchKeyword = '' } = {}) {
        try {
            const params = new URLSearchParams();
            params.append('page', page);
            params.append('size', size);
            if (filterBrands.length > 0) {
                filterBrands.forEach(b => params.append('filterBrands', b));
            }
            // Expect only ONE range (per PBI). If more sent, use the first.
            if (filterPriceRanges.length > 0) {
                const r = filterPriceRanges[0];
                if (r && r.min !== undefined) params.append('filterMinPrice', r.min);
                if (r && r.max !== undefined && r.max !== null) params.append('filterMaxPrice', r.max);
            }
            if (filterStorageSizes.length > 0) {
                filterStorageSizes.forEach(size => params.append('filterStorageSizes', size));
            }
            if (sortField) params.append('sortField', sortField);
            if (sortDirection) params.append('sortDirection', sortDirection);
            if (searchKeyword && searchKeyword.trim()) {
                params.append('searchKeyword', searchKeyword.trim());
            }
            const response = await fetch(`${this.baseUrl}/v2/sale-items?${params.toString()}`);
            if (!response.ok) {
                throw new Error('Failed to fetch sale items (paginated)');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching paginated sale items:', error);
            throw error;
        }
    }

    // Removed: FE will compute distinct storage sizes from list endpoint

    async getStorageSizes() {
        try {
            // Fetch all sale items to extract unique storage sizes
            const response = await fetch(`${this.baseUrl}/v1/sale-items/list`);
            if (!response.ok) {
                throw new Error('Failed to fetch sale items for storage sizes');
            }
            const data = await response.json();
            
            // Extract unique storage sizes and format them
            const storageSizes = new Set();
            let hasNullStorage = false;
            
            data.forEach(item => {
                if (item.storageGb !== null && item.storageGb !== undefined) {
                    storageSizes.add(`${item.storageGb}Gb`);
                } else {
                    hasNullStorage = true;
                }
            });
            
            // Convert to array and sort
            const sortedSizes = Array.from(storageSizes).sort((a, b) => {
                const aNum = parseInt(a);
                const bNum = parseInt(b);
                return aNum - bNum;
            });
            
            // Add "Not specified" option if there are items with null storage
            if (hasNullStorage) {
                sortedSizes.push('Not specified');
            }
            
            return sortedSizes;
        } catch (error) {
            console.error('Error fetching storage sizes:', error);
            throw error;
        }
    }
    async addSaleItemWithImages(saleItemData, files = []) {
        try {
            const formData = new FormData();
            
            // Add sale item data as JSON string
            formData.append('model', saleItemData.model);
            formData.append('description', saleItemData.description);
            formData.append('price', saleItemData.price);
            formData.append('ramGb', saleItemData.ramGb || '');
            formData.append('screenSizeInch', saleItemData.screenSizeInch || '');
            formData.append('quantity', saleItemData.quantity);
            formData.append('storageGb', saleItemData.storageGb || '');
            formData.append('color', saleItemData.color || '');
            formData.append('brand.id', saleItemData.brand.id);
            formData.append('brand.name', saleItemData.brand.name || '');
            
            // Add files
            files.forEach((file, index) => {
                if (file && file.file) {
                    formData.append('images', file.file);
                }
            });

            const response = await fetch(`${this.baseUrl}/v2/sale-items`, {
                method: 'POST',
                body: formData
            });
            
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(`Failed to add sale item: ${errorText}`);
            }
            
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error adding sale item with images:', error);
            throw error;
        }
    }
}
