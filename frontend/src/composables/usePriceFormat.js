export function usePriceFormat() {
  const formatPrice = (price) => {
    if (!price) return '-';
    return price.toLocaleString();
  };

  return { formatPrice };
} 