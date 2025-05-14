export default class BrandsAPI {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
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