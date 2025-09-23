import tokenManager from '@/libs/TokenManager';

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

    // Update sale item with images using v2 endpoint (new structure with @RequestPart)
    async updateSaleItemWithImagesV2(id, saleItemData = null, images = [], deletedOriginalImages = []) {
        try {
            const formData = new FormData();
            
            // 1. Add sale item data as JSON string (saleItemData part)
            if (saleItemData) {
                const saleItemDataJson = JSON.stringify(saleItemData);
                formData.append('saleItemData', saleItemDataJson);
            }
            
            // 2. Build image update requests
            const imageRequests = [];
            
            // Process original images (keep action)
            const activeOriginalImages = images.filter(img => img.type === 'original' && !img.deleted);
            activeOriginalImages.forEach((img) => {
                imageRequests.push({
                    action: 'keep',
                    fileName: img.fileName,
                    imageViewOrder: img.visualOrder  // Use visualOrder from frontend
                });
            });
            
            // Process deleted original images
            deletedOriginalImages.forEach((fileName) => {
                imageRequests.push({
                    action: 'delete',
                    fileName: fileName,
                    imageViewOrder: 0 // Not relevant for delete action
                });
            });
            
            // Process uploaded files (add or replace)
            const activeUploadedFiles = images.filter(img => img.type === 'uploaded' && !img.deleted);
            console.log('Active uploaded files:', activeUploadedFiles.map(img => ({
                name: img.name,
                hasFile: !!img.file,
                replacingOriginal: img.replacingOriginal,
                replacingFileName: img.replacingFileName,
                visualOrder: img.visualOrder
            })));
            
            // Create a set to track used imageViewOrder values
            const usedImageViewOrders = new Set();
            
            // First, mark all keep actions as using their imageViewOrder
            imageRequests.forEach(req => {
                if (req.action === 'keep') {
                    usedImageViewOrders.add(req.imageViewOrder);
                }
            });
            
            console.log('Used imageViewOrders from keep actions:', Array.from(usedImageViewOrders));
            
            // Debug: Show the actual slot positions from frontend
            console.log('Frontend slot positions:', images.map(img => ({
                type: img.type,
                name: img.type === 'original' ? img.fileName : img.name,
                visualOrder: img.visualOrder,
                slotIndex: img.slotIndex
            })));
            
            // Now build image requests using the visualOrder from frontend directly
            let fileIndex = 1;
            activeUploadedFiles.forEach((img) => {
                const isReplacing = img.replacingOriginal && img.replacingFileName;
                
                if (isReplacing) {
                    // Check if this file is also in deletedOriginalImages - if so, skip the delete action
                    const isAlsoDeleted = deletedOriginalImages.includes(img.replacingFileName);
                    
                    if (isAlsoDeleted) {
                        // Remove the delete action for this file since we're replacing it
                        const deleteIndex = imageRequests.findIndex(req => 
                            req.action === 'delete' && req.fileName === img.replacingFileName
                        );
                        if (deleteIndex !== -1) {
                            imageRequests.splice(deleteIndex, 1);
                        }
                    }
                    
                    // Use the visualOrder from frontend directly - no need to check for duplicates
                    // since the frontend already provides the correct positions
                    console.log(`Replace action: ${img.replacingFileName} -> ${img.name} at position ${img.visualOrder}`);
                    
                    imageRequests.push({
                        action: 'replace',
                        fileName: img.replacingFileName,
                        imageViewOrder: img.visualOrder,
                        uploadKey: `file${fileIndex}`
                    });
                } else {
                    console.log(`Add action: ${img.name} at position ${img.visualOrder}`);
                    
                    imageRequests.push({
                        action: 'add',
                        fileName: img.name,
                        imageViewOrder: img.visualOrder,
                        uploadKey: `file${fileIndex}`
                    });
                }
                fileIndex++;
            });
            
            // Add image requests as JSON string (images part)
            if (imageRequests.length > 0) {
                const imagesJson = JSON.stringify(imageRequests);
                formData.append('images', imagesJson);
            }
            
            // 3. Add uploaded files (uploadFiles part) - always send this part, even if empty
            const uploadFiles = activeUploadedFiles.map(img => img.file).filter(file => file);
            console.log('Files to upload:', uploadFiles.map(file => ({
                name: file.name,
                size: file.size,
                type: file.type
            })));
            
            if (uploadFiles.length > 0) {
                uploadFiles.forEach((file, index) => {
                    console.log(`Appending file ${index + 1}:`, file.name, file.size, 'bytes');
                    formData.append('uploadFiles', file);
                });
            } else {
                // Send empty uploadFiles part to satisfy backend requirements
                console.log('No files to upload, sending empty blob');
                formData.append('uploadFiles', new Blob([], { type: 'application/octet-stream' }));
            }

            console.log('Sending to backend:', {
                saleItemData: saleItemData,
                imageRequests: imageRequests,
                uploadFilesCount: uploadFiles.length,
                formDataEntries: Array.from(formData.entries()).map(([key, value]) => ({
                    key,
                    type: typeof value,
                    isFile: value instanceof File,
                    size: value instanceof File ? value.size : null
                }))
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
   
    async getSaleItemsPaginated({ page = 0, size = 10, filterBrands = [], filterPriceRanges = [], filterStorages = [], sortField = '', sortDirection = 'asc', searchKeyWord = '' } = {}) {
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
                if (r && r.min !== undefined && r.min !== null) params.append('filterPriceLower', r.min.toString());
                if (r && r.max !== undefined && r.max !== null) params.append('filterPriceUpper', r.max.toString());
            }
            if (filterStorages.length > 0) {
                filterStorages.forEach(size => params.append('filterStorages', size));
            }
            if (sortField) params.append('sortField', sortField);
            if (sortDirection) params.append('sortDirection', sortDirection);
            if (searchKeyWord && searchKeyWord.trim()) {
                params.append('searchKeyWord', searchKeyWord.trim());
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

            const response = await tokenManager.authenticatedRequest(`${this.baseUrl}/v2/sale-items`, {
                method: 'POST',
                body: formData
            });
            
            if (!response.ok) {
                if (response.status === 400) {
                    throw new Error('Missing/Invalid request parameters');
                } else if (response.status === 401) {
                    throw new Error('Seller not found or invalid token');
                } else if (response.status === 403) {
                    throw new Error('User is not active or user is not a SELLER');
                } else {
                    const errorText = await response.text();
                    throw new Error(`Failed to add sale item: ${errorText}`);
                }
            }
            
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error adding sale item with images:', error);
            throw error;
        }
    }

    async addSaleItemForSeller(saleItemData, files = []) {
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

            // Get user ID from token
            const userId = tokenManager.getUserId();
            if (!userId) {
                throw new Error('User ID not found in token');
            }

            const response = await tokenManager.authenticatedRequest(`${this.baseUrl}/v2/sellers/${userId}/sale-items`, {
                method: 'POST',
                body: formData
            });
            
            if (!response.ok) {
                if (response.status === 400) {
                    throw new Error('Missing/Invalid request parameters');
                } else if (response.status === 401) {
                    throw new Error('Seller not found or invalid token');
                } else if (response.status === 403) {
                    throw new Error('User is not active or user is not a SELLER');
                } else {
                    const errorText = await response.text();
                    throw new Error(`Failed to add sale item: ${errorText}`);
                }
            }
            
            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error adding sale item for seller:', error);
            throw error;
        }
    }

    async getSaleItemsBySellerId(id, page = 0, size = 10, sortField = 'id', sortDirection = 'ASC') {
        try {
            const params = new URLSearchParams();
            params.append('page', page);
            params.append('size', size);
            params.append('sortField', sortField);
            params.append('sortDirection', sortDirection);
            const response = await tokenManager.authenticatedRequest(`${this.baseUrl}/v2/sellers/${id}/sale-items?${params.toString()}`, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json',
                },
            });

            if (!response.ok) {
                if (response.status === 400) {
                    throw new Error('Missing/Invalid request parameters');
                } else if (response.status === 401) {
                    throw new Error('Seller not found or invalid token');
                } else if (response.status === 403) {
                    throw new Error('User is not active or request seller id not matched with id in access token');
                } else {
                    throw new Error('Failed to fetch seller\'s sale items');
                }
            }

            const data = await response.json();
            return data;
        } catch (error) {
            console.error('Error fetching seller\'s sale items:', error);
            throw error;
        }
    }

}
