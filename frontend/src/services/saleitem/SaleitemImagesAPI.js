export default class SaleitemImagesAPI {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
    }
    // Removed: FE will compute distinct storage sizes from list endpoint

    // Image management methods
    async getSaleItemImages(saleitemId) {
        try {
            const response = await fetch(`${this.baseUrl}/images/${saleitemId}`);
            if (!response.ok) {
                throw new Error('Failed to fetch sale item images');
            }
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching sale item images:', error);
            throw error;
        }
    }


    getImageUrl(imageId) {
        return `${this.baseUrl}/image/${imageId}`;
    }

    async uploadSaleItemImage(saleitemId, file, isPrimary = false) {
        try {
            const formData = new FormData();
            formData.append('file', file);
            if (isPrimary !== undefined) {
                formData.append('isPrimary', isPrimary);
            }

            const response = await fetch(`${this.baseUrl}/images/${saleitemId}`, {
                method: 'POST',
                body: formData
            });
            
            if (!response.ok) {
                throw new Error('Failed to upload image');
            }
            
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error uploading image:', error);
            throw error;
        }
    }

    async deleteSaleItemImage(imageId) {
        try {
            const response = await fetch(`${this.baseUrl}/images/${imageId}`, {
                method: 'DELETE'
            });
            
            if (!response.ok) {
                throw new Error('Failed to delete image');
            }
            
            return { success: true };
        } catch (error) {
            console.error('Error deleting image:', error);
            throw error;
        }
    }
    
}