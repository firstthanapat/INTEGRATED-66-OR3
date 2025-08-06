// Form handling utilities

export const normalizeFormData = (formData, schema) => {
  const normalized = {};
  
  for (const [key, value] of Object.entries(formData)) {
    if (schema[key]) {
      const { type, defaultValue } = schema[key];
      
      if (value === '' || value === null || value === undefined) {
        normalized[key] = defaultValue;
      } else {
        switch (type) {
          case 'string':
            normalized[key] = value.trim();
            break;
          case 'number':
            normalized[key] = parseFloat(value);
            break;
          case 'integer':
            normalized[key] = parseInt(value);
            break;
          case 'boolean':
            normalized[key] = Boolean(value);
            break;
          default:
            normalized[key] = value;
        }
      }
    } else {
      normalized[key] = value;
    }
  }
  
  return normalized;
};

export const hasFormChanges = (currentForm, originalForm) => {
  if (!originalForm) return true;
  
  const current = JSON.stringify(currentForm);
  const original = JSON.stringify(originalForm);
  
  return current !== original;
};

export const createFormSchema = (fields) => {
  const schema = {};
  
  for (const [fieldName, config] of Object.entries(fields)) {
    schema[fieldName] = {
      type: config.type || 'string',
      defaultValue: config.defaultValue,
      required: config.required || false,
      validation: config.validation
    };
  }
  
  return schema;
};

// Predefined schemas
export const BRAND_FORM_SCHEMA = createFormSchema({
  name: {
    type: 'string',
    required: true,
    validation: 'validateBrandName'
  },
  websiteUrl: {
    type: 'string',
    defaultValue: '',
    validation: 'validateBrandWebsiteUrl'
  },
  countryOfOrigin: {
    type: 'string',
    defaultValue: '',
    validation: 'validateBrandCountryOfOrigin'
  },
  isActive: {
    type: 'boolean',
    defaultValue: true
  }
});

export const SALE_ITEM_FORM_SCHEMA = createFormSchema({
  brand: {
    type: 'integer',
    required: true
  },
  model: {
    type: 'string',
    required: true,
    validation: 'validateSaleItemModel'
  },
  price: {
    type: 'integer',
    required: true,
    validation: 'validateSaleItemPrice'
  },
  description: {
    type: 'string',
    required: true,
    validation: 'validateSaleItemDescription'
  },
  ramGb: {
    type: 'integer',
    defaultValue: null,
    validation: 'validateSaleItemRamGb'
  },
  screenSizeInch: {
    type: 'number',
    defaultValue: null,
    validation: 'validateSaleItemScreenSizeInch'
  },
  storageGb: {
    type: 'integer',
    defaultValue: null,
    validation: 'validateSaleItemStorageGb'
  },
  color: {
    type: 'string',
    defaultValue: '',
    validation: 'validateSaleItemColor'
  },
  quantity: {
    type: 'integer',
    defaultValue: 1,
    validation: 'validateSaleItemQuantity'
  }
}); 