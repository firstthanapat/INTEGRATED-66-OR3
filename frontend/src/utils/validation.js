// Validation utilities for form fields

export const validateRequired = (value, fieldName) => {
  if (!value || value.trim() === '') {
    return `${fieldName} is required.`;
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

// User registration validations
export const validateNickname = (value) => {
  const required = validateRequired(value, 'Nickname');
  if (required) return required;
  
  const lengthError = validateLength(value, 'Nickname', 1, 50);
  if (lengthError) return lengthError;
  
  // Check pattern: letters, numbers, spaces, hyphens, and underscores only
  const pattern = /^[a-zA-Z0-9_\-\s]+$/;
  if (!pattern.test(value)) {
    return 'Nickname can only contain letters, numbers, spaces, hyphens, and underscores';
  }
  
  return '';
};

export const validateEmail = (value) => {
  const required = validateRequired(value, 'Email');
  if (required) return required;
  
  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailPattern.test(value)) {
    return 'Email must be a valid email address.';
  }
  
  return validateLength(value, 'Email', 1, 100);
};

export const validatePassword = (value) => {
  const required = validateRequired(value, 'Password');
  if (required) return required;
  
  if (value.length < 8) {
    return 'Password must be at least 8 characters long.';
  }
  
  const hasLowercase = /[a-z]/.test(value);
  const hasUppercase = /[A-Z]/.test(value);
  const hasNumber = /\d/.test(value);
  const hasSpecialChar = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(value);
  
  if (!hasLowercase) {
    return 'Password must include at least one lowercase character.';
  }
  
  if (!hasUppercase) {
    return 'Password must include at least one uppercase character.';
  }
  
  if (!hasNumber) {
    return 'Password must include at least one number.';
  }
  
  if (!hasSpecialChar) {
    return 'Password must include at least one special character.';
  }
  
  return '';
};

export const validateFullName = (value) => {
  const required = validateRequired(value, 'Full name');
  if (required) return required;
  
  const lengthError = validateLength(value, 'Full name', 4, 40);
  if (lengthError) return lengthError;
  
  // Check pattern: letters and spaces only (including Thai characters)
  const pattern = /^[a-zA-Z\s\u0E00-\u0E7F]+$/;
  if (!pattern.test(value)) {
    return 'Full name can only contain letters and spaces';
  }
  
  return '';
};

export const validateMobileNumber = (value) => {
  const required = validateRequired(value, 'Mobile number');
  if (required) return required;
  return validateLength(value, 'Mobile number', 1, 20);
};

export const validateBankAccountNumber = (value) => {
  const required = validateRequired(value, 'Bank account number');
  if (required) return required;
  return validateLength(value, 'Bank account number', 1, 50);
};

export const validateBankName = (value) => {
  const required = validateRequired(value, 'Bank name');
  if (required) return required;
  return validateLength(value, 'Bank name', 1, 100);
};

export const validateNationalIdNumber = (value) => {
  const required = validateRequired(value, 'National ID number');
  if (required) return required;
  return validateLength(value, 'National ID number', 1, 50);
};

export const validateNationalIdPhoto = (file, side) => {
  if (!file) {
    return `National ID ${side} photo is required.`;
  }
  
  if (!file.type.startsWith('image/')) {
    return `National ID ${side} photo must be an image file.`;
  }
  
  const maxSize = 5 * 1024 * 1024; // 5MB
  if (file.size > maxSize) {
    return `National ID ${side} photo must be less than 5MB.`;
  }
  
  return '';
}; 