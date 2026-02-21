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

    if (filters.orderBy && filters.orderBy !== 'DEFAULT') {
        params.set('orderBy', String(filters.orderBy));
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
        orderBy: 'DEFAULT'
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
        const valid = ['DEFAULT', 'PRICE_ASC', 'PRICE_DESC'];
        filters.orderBy = valid.includes(orderByParam) ? orderByParam : 'DEFAULT';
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

    if (filters.order && filters.order !== 'RATING_DESC') {
        params.set('order', String(filters.order));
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
        order: 'RATING_DESC'
    };

    const neighborhoodsParam = params.get('neighborhoods');
    if (neighborhoodsParam) {
        filters.neighborhoods = neighborhoodsParam.split(',').filter(Boolean);
    }

    const orderParam = params.get('order');
    if (orderParam) {
        const valid = ['RATING_DESC', 'RATING_ASC', 'SALES_DESC'];
        if (valid.includes(orderParam)) {
            filters.order = orderParam;
        } else {
            const n = parseInt(orderParam, 10);
            if (n === -2) filters.order = 'RATING_DESC';
            else if (n === 2) filters.order = 'RATING_ASC';
            else if (n === 3) filters.order = 'SALES_DESC';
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
            (filters.orderBy && filters.orderBy !== 'DEFAULT')
        );
    } else if (type === 'chef') {
        return !!(
            (filters.searchText && filters.searchText.trim()) ||
            (filters.neighborhoods && filters.neighborhoods.length > 0) ||
            (filters.order && filters.order !== 'RATING_DESC')
        );
    }
    return false;
};
