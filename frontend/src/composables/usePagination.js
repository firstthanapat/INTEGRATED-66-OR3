import { ref, watch } from 'vue';

export function usePagination(options = {}) {
  const {
    defaultPageSize = 10,
    defaultSortField = 'createdOn',
    defaultSortDirection = 'asc',
    storageKey = 'pagination_settings'
  } = options;

  const page = ref(0);
  const pageSize = ref(defaultPageSize);
  const sortField = ref(defaultSortField);
  const sortDirection = ref(defaultSortDirection);
  const totalPages = ref(1);
  const totalElements = ref(0);
  const loading = ref(false);
  const error = ref(null);

  let isFetching = false;
  let isRestoringSettings = false;

  const saveSettings = (additionalData = {}) => {
    try {
      const settings = {
        sortField: sortField.value,
        sortDirection: sortDirection.value,
        page: page.value,
        pageSize: pageSize.value,
        ...additionalData
      };
      sessionStorage.setItem(storageKey, JSON.stringify(settings));
    } catch (e) {
      console.error('Failed to save settings:', e);
    }
  };

  const loadSettings = (additionalFields = []) => {
    try {
      const raw = sessionStorage.getItem(storageKey);
      if (raw) {
        const s = JSON.parse(raw);
        if (s.sortField !== undefined) sortField.value = s.sortField;
        if (s.sortDirection !== undefined) sortDirection.value = s.sortDirection;
        if (typeof s.page === 'number') page.value = s.page;
        if (typeof s.pageSize === 'number') pageSize.value = s.pageSize;
        
        // Load additional fields
        additionalFields.forEach(field => {
          if (s[field] !== undefined) {
            // This will be handled by the component using this composable
            return s[field];
          }
        });
      }
    } catch (e) {
      console.error('Failed to load settings:', e);
    }
  };

  const handlePageChange = async (newPage, fetchFunction) => {
    if (newPage >= 0 && newPage < totalPages.value) {
      page.value = newPage;
      await fetchFunction();
    }
  };

  const handleSizeChange = (newSize, fetchFunction) => {
    if (newSize !== pageSize.value) {
      pageSize.value = newSize;
      page.value = 0; // Reset to first page
    }
  };

  const handleSortChange = (newSortField, newSortDirection, fetchFunction) => {
    if (newSortField !== sortField.value || newSortDirection !== sortDirection.value) {
      sortField.value = newSortField;
      sortDirection.value = newSortDirection;
      page.value = 0; // Reset to first page
    }
  };

  const resetPagination = () => {
    page.value = 0;
    pageSize.value = defaultPageSize;
    sortField.value = defaultSortField;
    sortDirection.value = defaultSortDirection;
    totalPages.value = 1;
    totalElements.value = 0;
  };

  return {
    // State
    page,
    pageSize,
    sortField,
    sortDirection,
    totalPages,
    totalElements,
    loading,
    error,
    isFetching,
    isRestoringSettings,
    
    // Methods
    saveSettings,
    loadSettings,
    handlePageChange,
    handleSizeChange,
    handleSortChange,
    resetPagination,
    
    // Setters
    setLoading: (value) => { loading.value = value; },
    setError: (value) => { error.value = value; },
    setIsFetching: (value) => { isFetching = value; },
    setIsRestoringSettings: (value) => { isRestoringSettings = value; },
    setTotalPages: (value) => { totalPages.value = value; },
    setTotalElements: (value) => { totalElements.value = value; }
  };
} 