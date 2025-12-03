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

const DishFilters = ({ onFilterChange, initialFilters = {} }) => {
  const { t } = useTranslation();
  const [searchText, setSearchText] = useState(initialFilters.searchText || '');
  const normalizeSelection = (values = []) => values.map((value) => String(value));
  const [selectedCategories, setSelectedCategories] = useState(normalizeSelection(initialFilters.categories || []));
  const [selectedNeighborhoods, setSelectedNeighborhoods] = useState(normalizeSelection(initialFilters.neighborhoods || []));
  const [minPrice, setMinPrice] = useState(initialFilters.minPrice || '');
  const [maxPrice, setMaxPrice] = useState(initialFilters.maxPrice || '');
  const [orderBy, setOrderBy] = useState(initialFilters.orderBy || '0');

  const [categories, setCategories] = useState([]);
  const [neighborhoods, setNeighborhoods] = useState([]);
  const [loadingFilters, setLoadingFilters] = useState(true);
  const [showFilters, setShowFilters] = useState(false);

  // Cargar categorías y barrios desde el backend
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
        console.error('Error cargando filtros:', error);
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

  // Aplicar filtros
  const handleApplyFilters = () => {
    const filters = {
      searchText: searchText.trim(),
      categories: selectedCategories,
      neighborhoods: selectedNeighborhoods,
      minPrice: minPrice ? parseInt(minPrice) : 0,
      maxPrice: maxPrice ? parseInt(maxPrice) : 0,
      orderBy: parseInt(orderBy)
    };

    console.log('DishFilters - Aplicando filtros:', filters);
    onFilterChange(filters);
  };

  // Limpiar todos los filtros
  const handleClearFilters = () => {
    setSearchText('');
    setSelectedCategories([]);
    setSelectedNeighborhoods([]);
    setMinPrice('');
    setMaxPrice('');
    setOrderBy('0');

    onFilterChange({
      searchText: '',
      categories: [],
      neighborhoods: [],
      minPrice: 0,
      maxPrice: 0,
      orderBy: 0
    });
  };

  // Toggle de categorías
  const handleCategoryToggle = (categoryId) => {
    setSelectedCategories(prev => {
      if (prev.includes(categoryId)) {
        return prev.filter(id => id !== categoryId);
      } else {
        return [...prev, categoryId];
      }
    });
  };

  // Toggle de barrios
  const handleNeighborhoodToggle = (neighborhoodId) => {
    setSelectedNeighborhoods(prev => {
      if (prev.includes(neighborhoodId)) {
        return prev.filter(id => id !== neighborhoodId);
      } else {
        return [...prev, neighborhoodId];
      }
    });
  };

  // Contar filtros activos
  const getActiveFiltersCount = () => {
    let count = 0;
    if (searchText.trim()) count++;
    if (selectedCategories.length > 0) count++;
    if (selectedNeighborhoods.length > 0) count++;
    if (minPrice || maxPrice) count++;
    if (orderBy !== '0') count++;
    return count;
  };

  const activeFiltersCount = getActiveFiltersCount();

  return (
    <div className="dish-filters">
      <div className="filters-header">
        <div className="filters-title">
          <h3><Search size={20} className="inline-icon" /> {t('dishes.filters.title')}</h3>
          {activeFiltersCount > 0 && (
            <span className="active-filters-badge">{activeFiltersCount}</span>
          )}
        </div>
        <button
          className="toggle-filters-btn"
          onClick={() => setShowFilters(!showFilters)}
        >
          {showFilters ? <><ChevronUp size={16} /> {t('dishes.filters.hide')}</> : <><ChevronDown size={16} /> {t('dishes.filters.show')}</>}
        </button>
      </div>

      {showFilters && (
        <div className="filters-content">
          {/* Buscador por texto - Ocupa todo el ancho */}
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

          {/* Ordenamiento */}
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
              <option value="0">{t('dishes.filters.sortOptions.none')}</option>
              <option value="1">{t('dishes.filters.sortOptions.priceLowToHigh')}</option>
              <option value="-1">{t('dishes.filters.sortOptions.priceHighToLow')}</option>
            </select>
          </div>

          {/* Filtros de precio */}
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

          {/* Filtros por categorías */}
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

          {/* Filtros por barrios */}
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

          {/* Botones de acción */}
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







