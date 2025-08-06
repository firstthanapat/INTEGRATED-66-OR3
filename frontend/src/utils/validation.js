// Validation utilities for form fields

export const validateRequired = (value, fieldName) => {
  if (!value || value.trim() === '') {
    return `Brand name must be 1-30 characters long.`;
  }
  return '';
};

export const validateLength = (value, fieldName, minLength, maxLength) => {
  if (!value) return '';
  const trimmed = value.trim();
  if (trimmed.length < minLength || trimmed.length > maxLength) {
    return `${fieldName} must be ${minLength}-${maxLength} characters long.`;
  }
  return '';
};

export const validateUrl = (value) => {
  if (!value) return '';
  const urlPattern = /^(https?:\/\/)?([\da-z.-]+)\.([a-z.]{2,6})([/\w .-]*)*\/?$/;
  if (!urlPattern.test(value)) {
    return 'Brand URL must be a valid URL or not specified.';
  }
  return '';
};

export const validateNumber = (value, fieldName, min = null, max = null) => {
  if (!value) return '';
  const num = parseFloat(value);
  if (isNaN(num)) {
    return `${fieldName} must be a valid number.`;
  }
  if (min !== null && num < min) {
    return `${fieldName} must be at least ${min}.`;
  }
  if (max !== null && num > max) {
    return `${fieldName} must be at most ${max}.`;
  }
  return '';
};

export const validateInteger = (value, fieldName, min = null, max = null) => {
  if (!value) return '';
  const num = parseInt(value);
  if (isNaN(num) || !Number.isInteger(num)) {
    return `${fieldName} must be a valid integer.`;
  }
  if (min !== null && num < min) {
    return `${fieldName} must be at least ${min}.`;
  }
  if (max !== null && num > max) {
    return `${fieldName} must be at most ${max}.`;
  }
  return '';
};

export const validateDecimal = (value, fieldName, decimalPlaces = 2, min = null, max = null) => {
  if (!value) return '';
  const num = parseFloat(value);
  if (isNaN(num)) {
    return `${fieldName} must be a valid number.`;
  }
  const hasValidDecimals = new RegExp(`^\\d+(\\.\\d{1,${decimalPlaces}})?$`).test(value);
  if (!hasValidDecimals) {
    return `${fieldName} must have at most ${decimalPlaces} decimal places.`;
  }
  if (min !== null && num < min) {
    return `${fieldName} must be at least ${min}.`;
  }
  if (max !== null && num > max) {
    return `${fieldName} must be at most ${max}.`;
  }
  return '';
};

// Brand-specific validations
export const validateBrandName = (value) => {
  const required = validateRequired(value, 'Brand name');
  if (required) return required;
  return validateLength(value, 'Brand name', 1, 30);
};

export const validateBrandWebsiteUrl = (value) => {
  if (!value) return '';
  return validateUrl(value);
};

export const validateBrandCountryOfOrigin = (value) => {
  if (!value) return '';
  const trimmed = value.trim();
  if (trimmed === '') return '';
  if (trimmed.length === 1) return '';
  if (trimmed.length > 80) {
    return 'Brand country of origin must be 1-80 characters long or not specified.';
  }
  return '';
};

// Sale item-specific validations
export const validateSaleItemModel = (value) => {
  const required = validateRequired(value, 'Model');
  if (required) return required;
  return validateLength(value, 'Model', 1, 60);
};

export const validateSaleItemDescription = (value) => {
  const required = validateRequired(value, 'Description');
  if (required) return required;
  return validateLength(value, 'Description', 1, 16384);
};

export const validateSaleItemPrice = (value) => {
  const required = validateRequired(value, 'Price');
  if (required) return required;
  return validateInteger(value, 'Price', 0);
};

export const validateSaleItemRamGb = (value) => {
  if (!value) return '';
  return validateInteger(value, 'RAM size', 1);
};

export const validateSaleItemScreenSizeInch = (value) => {
  if (!value) return '';
  return validateDecimal(value, 'Screen size', 2, 0.01);
};

export const validateSaleItemStorageGb = (value) => {
  if (!value) return '';
  return validateInteger(value, 'Storage size', 1);
};

export const validateSaleItemColor = (value) => {
  if (!value) return '';
  return validateLength(value, 'Color', 1, 40);
};

export const validateSaleItemQuantity = (value) => {
  const required = validateRequired(value, 'Quantity');
  if (required) return required;
  return validateInteger(value, 'Quantity', 0);
}; 