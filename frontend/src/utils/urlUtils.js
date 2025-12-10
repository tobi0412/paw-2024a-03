/**
 * Utility functions for handling URL query parameters for filters
 */

/**
 * Serialize dish filters to URL query string
 * @param {Object} filters - Dish filters object
 * @returns {string} Query string (without leading ?)
 */
export const serializeDishFilters = (filters) => {
    const params = new URLSearchParams();

    if (filters.searchText && filters.searchText.trim()) {
        params.set('search', filters.searchText.trim());
    }

    if (filters.categories && filters.categories.length > 0) {
        params.set('categories', filters.categories.join(','));
    }

    if (filters.neighborhoods && filters.neighborhoods.length > 0) {
        params.set('neighborhoods', filters.neighborhoods.join(','));
    }

    if (filters.minPrice && filters.minPrice > 0) {
        params.set('minPrice', filters.minPrice.toString());
    }

    if (filters.maxPrice && filters.maxPrice > 0) {
        params.set('maxPrice', filters.maxPrice.toString());
    }

    if (filters.orderBy && filters.orderBy !== 0) {
        params.set('orderBy', filters.orderBy.toString());
    }

    return params.toString();
};

/**
 * Parse URL query string to dish filters object
 * @param {string} queryString - Query string (with or without leading ?)
 * @returns {Object} Dish filters object
 */
export const parseDishFilters = (queryString) => {
    const params = new URLSearchParams(queryString.startsWith('?') ? queryString.slice(1) : queryString);

    const filters = {
        searchText: params.get('search') || '',
        categories: [],
        neighborhoods: [],
        minPrice: 0,
        maxPrice: 0,
        orderBy: 0
    };

    const categoriesParam = params.get('categories');
    if (categoriesParam) {
        filters.categories = categoriesParam.split(',').filter(Boolean);
    }

    const neighborhoodsParam = params.get('neighborhoods');
    if (neighborhoodsParam) {
        filters.neighborhoods = neighborhoodsParam.split(',').filter(Boolean);
    }

    const minPriceParam = params.get('minPrice');
    if (minPriceParam) {
        const minPrice = parseInt(minPriceParam, 10);
        if (!isNaN(minPrice) && minPrice > 0) {
            filters.minPrice = minPrice;
        }
    }

    const maxPriceParam = params.get('maxPrice');
    if (maxPriceParam) {
        const maxPrice = parseInt(maxPriceParam, 10);
        if (!isNaN(maxPrice) && maxPrice > 0) {
            filters.maxPrice = maxPrice;
        }
    }

    const orderByParam = params.get('orderBy');
    if (orderByParam) {
        const orderBy = parseInt(orderByParam, 10);
        if (!isNaN(orderBy)) {
            filters.orderBy = orderBy;
        }
    }

    return filters;
};

/**
 * Serialize chef filters to URL query string
 * @param {Object} filters - Chef filters object
 * @returns {string} Query string (without leading ?)
 */
export const serializeChefFilters = (filters) => {
    const params = new URLSearchParams();

    if (filters.searchText && filters.searchText.trim()) {
        params.set('search', filters.searchText.trim());
    }

    if (filters.neighborhoods && filters.neighborhoods.length > 0) {
        params.set('neighborhoods', filters.neighborhoods.join(','));
    }

    if (filters.order !== undefined && filters.order !== -2) {
        params.set('order', filters.order.toString());
    }

    return params.toString();
};

/**
 * Parse URL query string to chef filters object
 * @param {string} queryString - Query string (with or without leading ?)
 * @returns {Object} Chef filters object
 */
export const parseChefFilters = (queryString) => {
    const params = new URLSearchParams(queryString.startsWith('?') ? queryString.slice(1) : queryString);

    const filters = {
        searchText: params.get('search') || '',
        neighborhoods: [],
        order: -2
    };

    const neighborhoodsParam = params.get('neighborhoods');
    if (neighborhoodsParam) {
        filters.neighborhoods = neighborhoodsParam.split(',').filter(Boolean);
    }

    const orderParam = params.get('order');
    if (orderParam) {
        const order = parseInt(orderParam, 10);
        if (!isNaN(order)) {
            filters.order = order;
        }
    }

    return filters;
};

/**
 * Check if filters object has any active filters
 * @param {Object} filters - Filters object (dish or chef)
 * @param {string} type - Type of filters ('dish' or 'chef')
 * @returns {boolean} True if any filters are active
 */
export const hasActiveFilters = (filters, type = 'dish') => {
    if (type === 'dish') {
        return !!(
            (filters.searchText && filters.searchText.trim()) ||
            (filters.categories && filters.categories.length > 0) ||
            (filters.neighborhoods && filters.neighborhoods.length > 0) ||
            (filters.minPrice && filters.minPrice > 0) ||
            (filters.maxPrice && filters.maxPrice > 0) ||
            (filters.orderBy && filters.orderBy !== 0)
        );
    } else if (type === 'chef') {
        return !!(
            (filters.searchText && filters.searchText.trim()) ||
            (filters.neighborhoods && filters.neighborhoods.length > 0) ||
            (filters.order !== undefined && filters.order !== -2)
        );
    }
    return false;
};
