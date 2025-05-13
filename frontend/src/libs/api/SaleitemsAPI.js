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

    async getBrands() {
        try {
            const response = await fetch(`${this.baseUrl}/v1/brands`);
            if (!response.ok) {
                throw new Error('Failed to fetch brands');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching brands:', error);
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
     async getBrandsAll() {
        try {
            const response = await fetch(`${this.baseUrl}/v1/brands/all`);
            if (!response.ok) {
                throw new Error('Failed to fetch brands');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching brands:', error);
            throw error;
        }
    }
}
