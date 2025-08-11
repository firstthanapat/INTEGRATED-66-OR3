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
   
    async getSaleItemsPaginated({ page = 0, size = 10, filterBrands = [], filterPriceRanges = [], filterStorageSizes = [], sortField = '', sortDirection = 'asc' } = {}) {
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
}
