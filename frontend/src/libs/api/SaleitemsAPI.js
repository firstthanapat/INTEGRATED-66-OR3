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
}
