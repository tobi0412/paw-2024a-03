import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Search, ChevronUp, ChevronDown, Type, ArrowUpDown, DollarSign, UtensilsCrossed, MapPin } from 'lucide-react';
import { apiService } from '../../services/apiService';
import { fixEncoding } from '../../utils/encodingUtils';
import { translateCategory } from '../../utils/categoryUtils';
import {
  getResourceUri,
  getCategoryIdFromEntity,
  getNeighborhoodIdFromEntity,
  getResourceKey
} from '../../utils/resourceHelpers';
import { DISH_ORDER_BY, DISH_ORDER_BY_DEFAULT } from '../../constants/dishOrderBy';

const DishFilters = ({ onFilterChange, initialFilters = {} }) => {
  const { t } = useTranslation();
  const [searchText, setSearchText] = useState(initialFilters.searchText || '');
  const normalizeSelection = (values = []) => values.map((value) => String(value));
  const [selectedCategories, setSelectedCategories] = useState(normalizeSelection(initialFilters.categories || []));
  const [selectedNeighborhoods, setSelectedNeighborhoods] = useState(normalizeSelection(initialFilters.neighborhoods || []));
  const [minPrice, setMinPrice] = useState(initialFilters.minPrice || '');
  const [maxPrice, setMaxPrice] = useState(initialFilters.maxPrice || '');
  const [orderBy, setOrderBy] = useState(initialFilters.orderBy ?? DISH_ORDER_BY_DEFAULT);

  const [categories, setCategories] = useState([]);
  const [neighborhoods, setNeighborhoods] = useState([]);
  const [loadingFilters, setLoadingFilters] = useState(true);
  const [showFilters, setShowFilters] = useState(false);

  useEffect(() => {
    const loadFiltersData = async () => {
      try {
        setLoadingFilters(true);
        const [categoriesData, neighborhoodsData] = await Promise.all([
          apiService.getCategories(),
          apiService.getNeighborhoods()
        ]);

        setCategories(Array.isArray(categoriesData) ? categoriesData : []);
        setNeighborhoods(Array.isArray(neighborhoodsData) ? neighborhoodsData : []);
      } catch (error) {
        console.error('Error loading filters:', error);
      } finally {
        setLoadingFilters(false);
      }
    };

    loadFiltersData();
  }, []);

  const getCategoryValue = (category, idx) => {
    const id = getCategoryIdFromEntity(category);
    return id !== null && id !== undefined
      ? String(id)
      : getResourceUri(category) || `category-${idx}`;
  };

  const getNeighborhoodValue = (neighborhood, idx) => {
    const id = getNeighborhoodIdFromEntity(neighborhood);
    return id !== null && id !== undefined
      ? String(id)
      : getResourceUri(neighborhood) || `neighborhood-${idx}`;
  };

  const handleApplyFilters = () => {
    const filters = {
      searchText: searchText.trim(),
      categories: selectedCategories,
      neighborhoods: selectedNeighborhoods,
      minPrice: minPrice ? parseInt(minPrice) : 0,
      maxPrice: maxPrice ? parseInt(maxPrice) : 0,
      orderBy: orderBy || DISH_ORDER_BY_DEFAULT
    };
    onFilterChange(filters);
  };

  const handleClearFilters = () => {
    setSearchText('');
    setSelectedCategories([]);
    setSelectedNeighborhoods([]);
    setMinPrice('');
    setMaxPrice('');
    setOrderBy(DISH_ORDER_BY_DEFAULT);

    onFilterChange({
      searchText: '',
      categories: [],
      neighborhoods: [],
      minPrice: 0,
      maxPrice: 0,
      orderBy: DISH_ORDER_BY_DEFAULT
    });
  };

  const handleCategoryToggle = (categoryId) => {
    setSelectedCategories(prev => {
      if (prev.includes(categoryId)) {
        return prev.filter(id => id !== categoryId);
      } else {
        return [...prev, categoryId];
      }
    });
  };

  const handleNeighborhoodToggle = (neighborhoodId) => {
    setSelectedNeighborhoods(prev => {
      if (prev.includes(neighborhoodId)) {
        return prev.filter(id => id !== neighborhoodId);
      } else {
        return [...prev, neighborhoodId];
      }
    });
  };

  const getActiveFiltersText = () => {
    const filters = [];
    
    // Use initialFilters to show what's actually applied
    if (initialFilters.searchText && initialFilters.searchText.trim()) {
      filters.push(t('dishes.filters.searchFor', { text: initialFilters.searchText.trim() }));
    }
    
    if (initialFilters.neighborhoods && initialFilters.neighborhoods.length > 0) {
      const neighborhoodNames = initialFilters.neighborhoods
        .map(id => {
          const neighborhood = neighborhoods.find(n => {
            const nId = getNeighborhoodIdFromEntity(n);
            return String(nId) === String(id) || getResourceUri(n) === id;
          });
          return neighborhood ? fixEncoding(neighborhood.name) : null;
        })
        .filter(Boolean);
      
      if (neighborhoodNames.length > 0) {
        filters.push(neighborhoodNames.join(', '));
      }
    }
    
    if (initialFilters.categories && initialFilters.categories.length > 0) {
      const categoryNames = initialFilters.categories
        .map(id => {
          const category = categories.find(c => {
            const cId = getCategoryIdFromEntity(c);
            return String(cId) === String(id) || getResourceUri(c) === id;
          });
          return category ? translateCategory(fixEncoding(category.name), t) : null;
        })
        .filter(Boolean);
      
      if (categoryNames.length > 0) {
        filters.push(categoryNames.join(', '));
      }
    }
    
    if (initialFilters.minPrice > 0 || initialFilters.maxPrice > 0) {
      if (initialFilters.minPrice > 0 && initialFilters.maxPrice > 0) {
        filters.push(`$${initialFilters.minPrice} - $${initialFilters.maxPrice}`);
      } else if (initialFilters.minPrice > 0) {
        filters.push(`${t('common.price')} > $${initialFilters.minPrice}`);
      } else if (initialFilters.maxPrice > 0) {
        filters.push(`${t('common.price')} < $${initialFilters.maxPrice}`);
      }
    }
    
    if (initialFilters.orderBy && initialFilters.orderBy !== DISH_ORDER_BY.DEFAULT) {
      const sortOption = initialFilters.orderBy === DISH_ORDER_BY.PRICE_ASC
        ? t('dishes.filters.sortOptions.priceLowToHigh')
        : initialFilters.orderBy === DISH_ORDER_BY.PRICE_DESC
        ? t('dishes.filters.sortOptions.priceHighToLow')
        : null;
      if (sortOption) {
        filters.push(sortOption);
      }
    }
    
    return filters.length > 0 ? filters.join(` ${t('dishes.filters.and')} `) : null;
  };

  const activeFiltersText = getActiveFiltersText();

  return (
    <div className="dish-filters">
      <div className="filters-header">
        <div className="filters-title">
          <h3><Search size={20} className="inline-icon" /> {t('dishes.filters.title')}</h3>
        </div>
        <button
          className="toggle-filters-btn"
          onClick={() => setShowFilters(!showFilters)}
        >
          {showFilters ? <><ChevronUp size={16} /> {t('dishes.filters.hide')}</> : <><ChevronDown size={16} /> {t('dishes.filters.show')}</>}
        </button>
      </div>

      {activeFiltersText && (
        <div className="active-filters-text">
          <span className="filter-label-text">{t('dishes.filters.activeFilters')}</span> {activeFiltersText}
        </div>
      )}

      {showFilters && (
        <div className="filters-content">
          <div className="filter-group filter-group-full">
            <label className="filter-label">
              <Search size={16} className="filter-icon" />
              {t('dishes.filters.searchByName')}
            </label>
            <input
              type="text"
              className="filter-input"
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              onKeyPress={(e) => {
                if (e.key === 'Enter') {
                  handleApplyFilters();
                }
              }}
            />
          </div>

          <div className="filter-group">
            <label className="filter-label">
              <ArrowUpDown size={16} className="filter-icon" />
              {t('dishes.filters.sortBy')}
            </label>
            <select
              className="filter-select"
              value={orderBy}
              onChange={(e) => setOrderBy(e.target.value)}
            >
              <option value={DISH_ORDER_BY.DEFAULT}>{t('dishes.filters.sortOptions.none')}</option>
              <option value={DISH_ORDER_BY.PRICE_ASC}>{t('dishes.filters.sortOptions.priceLowToHigh')}</option>
              <option value={DISH_ORDER_BY.PRICE_DESC}>{t('dishes.filters.sortOptions.priceHighToLow')}</option>
            </select>
          </div>

          <div className="filter-group">
            <label className="filter-label">
              <DollarSign size={16} className="filter-icon" />
              {t('dishes.filters.priceRange')}
            </label>
            <div className="price-range-inputs">
              <input
                type="number"
                className="filter-input price-input"
                value={minPrice}
                onChange={(e) => {
                  const value = e.target.value;
                  if (value === '' || parseInt(value) >= 0) {
                    setMinPrice(value);
                  }
                }}
                onBlur={(e) => {
                  const value = parseInt(e.target.value);
                  if (isNaN(value) || value < 0) {
                    setMinPrice('');
                  }
                }}
                min="0"
              />
              <span className="price-separator">-</span>
              <input
                type="number"
                className="filter-input price-input"
                value={maxPrice}
                onChange={(e) => {
                  const value = e.target.value;
                  if (value === '' || parseInt(value) >= 0) {
                    setMaxPrice(value);
                  }
                }}
                onBlur={(e) => {
                  const value = parseInt(e.target.value);
                  if (isNaN(value) || value < 0) {
                    setMaxPrice('');
                  }
                }}
                min="0"
              />
            </div>
          </div>

          <div className="filter-group">
            <label className="filter-label">
              <UtensilsCrossed size={16} className="filter-icon" />
              {t('dishes.filters.categories')}
              {selectedCategories.length > 0 && (
                <span className="selection-count">({selectedCategories.length})</span>
              )}
            </label>
            {loadingFilters ? (
              <div className="filter-loading">{t('common.loading')}...</div>
            ) : (
              <div className="filter-options">
                {categories.map((category, idx) => {
                  const value = getCategoryValue(category, idx);
                  return (
                    <label key={getResourceKey(category, idx)} className="filter-checkbox">
                      <input
                        type="checkbox"
                        checked={selectedCategories.includes(String(value))}
                        onChange={() => handleCategoryToggle(String(value))}
                      />
                      <span>{translateCategory(fixEncoding(category.name), t)}</span>
                    </label>
                  );
                })}
              </div>
            )}
          </div>

          <div className="filter-group">
            <label className="filter-label">
              <MapPin size={16} className="filter-icon" />
              {t('dishes.filters.neighborhoods')}
              {selectedNeighborhoods.length > 0 && (
                <span className="selection-count">({selectedNeighborhoods.length})</span>
              )}
            </label>
            {loadingFilters ? (
              <div className="filter-loading">{t('common.loading')}...</div>
            ) : (
              <div className="filter-options scrollable">
                {neighborhoods.map((neighborhood, idx) => {
                  const value = getNeighborhoodValue(neighborhood, idx);
                  return (
                    <label key={getResourceKey(neighborhood, idx)} className="filter-checkbox">
                      <input
                        type="checkbox"
                        checked={selectedNeighborhoods.includes(String(value))}
                        onChange={() => handleNeighborhoodToggle(String(value))}
                      />
                      <span>{fixEncoding(neighborhood.name)}</span>
                    </label>
                  );
                })}
              </div>
            )}
          </div>

          <div className="filter-actions">
            <button
              className="btn-apply-filters"
              onClick={handleApplyFilters}
            >
              {t('dishes.filters.apply')}
            </button>
            <button
              className="btn-clear-filters"
              onClick={handleClearFilters}
            >
              {t('dishes.filters.clearAll')}
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default DishFilters;







