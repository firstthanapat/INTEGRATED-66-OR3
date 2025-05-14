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

    async createBrand(data) {
    try {
        const response = await fetch(`${this.baseUrl}/v1/brands`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || 'Failed to create brand');
        }

        return await response.json(); // หรือ return true ถ้าไม่ต้องการ response
    } catch (error) {
        console.error('Error creating brand:', error);
        throw error;
    }
    }
    async updateBrand(id, data) {
        try {
            const response = await fetch(`${this.baseUrl}/v1/brands/${id}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(data)
            });

            if (!response.ok) {
                throw new Error('Failed to update brand');
            }
            return await response.json();
        } catch (error) {
            console.error('Error updating brand:', error);
            throw error;
        }
    }

    async getBrandById(id) {
        try {
            const response = await fetch(`${this.baseUrl}/v1/brands/${id}`);
            if (!response.ok) {
                throw new Error('Failed to fetch brand');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching brand:', error);
            throw error;
        }
    }

}