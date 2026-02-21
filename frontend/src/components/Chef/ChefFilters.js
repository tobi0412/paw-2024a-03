import React, { useState, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { Search, FileText, MapPin, ChevronUp, ChevronDown, ArrowUpDown } from 'lucide-react';
import { apiService } from '../../services/apiService';
import { fixEncoding } from '../../utils/encodingUtils';
import {
    getNeighborhoodIdFromEntity,
    getResourceKey,
    getResourceUri
} from '../../utils/resourceHelpers';
import { CHEF_ORDER, CHEF_ORDER_DEFAULT } from '../../constants/chefOrder';

const ChefFilters = ({ onFilterChange, initialFilters = {} }) => {
    const { t } = useTranslation();
    const [searchText, setSearchText] = useState(initialFilters.searchText || '');
    const normalizeSelection = (values = []) => values.map((value) => String(value));
    const [selectedNeighborhoods, setSelectedNeighborhoods] = useState(normalizeSelection(initialFilters.neighborhoods || []));
    const [order, setOrder] = useState(initialFilters.order ?? CHEF_ORDER_DEFAULT);

    const [neighborhoods, setNeighborhoods] = useState([]);
    const [loadingFilters, setLoadingFilters] = useState(true);
    const [showFilters, setShowFilters] = useState(false);

    // Cargar barrios desde el backend
    useEffect(() => {
        const loadFiltersData = async () => {
            try {
                setLoadingFilters(true);
                const neighborhoodsData = await apiService.getNeighborhoods();
                setNeighborhoods(Array.isArray(neighborhoodsData) ? neighborhoodsData : []);
            } catch (error) {
                console.error('Error loading neighborhoods:', error);
            } finally {
                setLoadingFilters(false);
            }
        };

        loadFiltersData();
    }, []);

    // Aplicar filtros
    const handleApplyFilters = () => {
        const filters = {
            searchText: searchText.trim(),
            neighborhoods: selectedNeighborhoods,
            order: order
        };
        onFilterChange(filters);
    };

    // Limpiar todos los filtros
    const handleClearFilters = () => {
        setSearchText('');
        setSelectedNeighborhoods([]);
        setOrder(CHEF_ORDER_DEFAULT);

        onFilterChange({
            searchText: '',
            neighborhoods: [],
            order: CHEF_ORDER_DEFAULT
        });
    };

    const getNeighborhoodValue = (neighborhood, idx) => {
        const id = getNeighborhoodIdFromEntity(neighborhood);
        return id !== null && id !== undefined
            ? String(id)
            : getResourceUri(neighborhood) || `neighborhood-${idx}`;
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
            filters.push(t('chefs.filters.searchFor', { text: initialFilters.searchText.trim() }));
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

        return filters.length > 0 ? filters.join(` ${t('chefs.filters.and')} `) : null;
    };

    const activeFiltersText = getActiveFiltersText();

    return (
        <div className="dish-filters">
            <div className="filters-header">
                <div className="filters-title">
                    <h3>
                        <Search size={20} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.5rem' }} />
                        {t('chefs.filters.title')}
                    </h3>
                </div>
                <button
                    className="toggle-filters-btn"
                    onClick={() => setShowFilters(!showFilters)}
                >
                    {showFilters ? (
                        <>
                            <ChevronUp size={16} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />
                            {t('chefs.filters.hide')}
                        </>
                    ) : (
                        <>
                            <ChevronDown size={16} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />
                            {t('chefs.filters.show')}
                        </>
                    )}
                </button>
            </div>

            {activeFiltersText && (
                <div className="active-filters-text">
                    <span className="filter-label-text">{t('chefs.filters.activeFilters')}</span> {activeFiltersText}
                </div>
            )}

            {showFilters && (
                <div className="filters-content">
                    {/* Buscador por texto - Ocupa todo el ancho */}
                    <div className="filter-group filter-group-full">
                        <label className="filter-label">
                            <span className="filter-icon">
                                <FileText size={18} style={{ display: 'inline-block', verticalAlign: 'middle' }} />
                            </span>
                            {t('chefs.filters.searchByName')}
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
                    <div className="filter-group filter-group-full">
                        <label className="filter-label">
                            <span className="filter-icon">
                                <ArrowUpDown size={18} style={{ display: 'inline-block', verticalAlign: 'middle' }} />
                            </span>
                            {t('chefs.filters.sortBy')}
                        </label>
                        <select
                            className="filter-select"
                            value={order}
                            onChange={(e) => setOrder(e.target.value)}
                        >
                            <option value={CHEF_ORDER.RATING_DESC}>{t('chefs.filters.sortOptions.ratingDesc')}</option>
                            <option value={CHEF_ORDER.RATING_ASC}>{t('chefs.filters.sortOptions.ratingAsc')}</option>
                            <option value={CHEF_ORDER.SALES_DESC}>{t('chefs.filters.sortOptions.salesDesc')}</option>
                        </select>
                    </div>

                    {/* Filtros por barrios - Ocupa todo el ancho */}
                    <div className="filter-group filter-group-full">
                        <label className="filter-label">
                            <span className="filter-icon">
                                <MapPin size={18} style={{ display: 'inline-block', verticalAlign: 'middle' }} />
                            </span>
                            {t('chefs.filters.neighborhoods')}
                            {selectedNeighborhoods.length > 0 && (
                                <span className="selection-count">({selectedNeighborhoods.length})</span>
                            )}
                        </label>
                        {loadingFilters ? (
                            <div className="filter-loading">{t('chefs.filters.loadingNeighborhoods')}</div>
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
                            {t('chefs.filters.apply')}
                        </button>
                        <button
                            className="btn-clear-filters"
                            onClick={handleClearFilters}
                        >
                            {t('chefs.filters.clearAll')}
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
};

export default ChefFilters;
