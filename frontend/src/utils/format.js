// Formatting utilities

export const formatPrice = (price) => {
  if (!price) return '0';
  return price.toLocaleString();
};

export const formatCurrency = (amount, currency = 'THB') => {
  if (!amount) return '0';
  return new Intl.NumberFormat('th-TH', {
    style: 'currency',
    currency: currency
  }).format(amount);
};

export const formatNumber = (number, options = {}) => {
  if (!number && number !== 0) return '0';
  return new Intl.NumberFormat('th-TH', options).format(number);
};

export const formatDecimal = (number, decimalPlaces = 2) => {
  if (!number && number !== 0) return '0';
  return new Intl.NumberFormat('th-TH', {
    minimumFractionDigits: decimalPlaces,
    maximumFractionDigits: decimalPlaces
  }).format(number);
}; 