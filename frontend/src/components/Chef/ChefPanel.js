import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import './ChefPanel.css';
import { apiService } from '../../services/apiService';

const stepOptions = [
  { value: '1', label: 'Entrada' },
  { value: '2', label: 'Plato principal' },
  { value: '3', label: 'Postre' }
];

const availabilityFilters = [
  { value: 'all', label: 'Todos' },
  { value: 'active', label: 'Activos' },
  { value: 'paused', label: 'Pausados' },
  { value: 'out', label: 'Sin stock' }
];

const saleStatusOptions = [
  { id: 1, label: 'Por confirmar', icon: '⏳' },
  { id: 2, label: 'Pendiente de pago', icon: '💳' },
  { id: 3, label: 'Pagos recibidos', icon: '✅' },
  { id: 4, label: 'Rechazados', icon: '🚫' },
  { id: 5, label: 'Listo para entrega', icon: '📦' }
];

const statusLabels = {
  PENDING_CONFIRMATION: 'Pendiente de confirmación',
  PENDING_PAYMENT: 'Pendiente de pago',
  PAYMENT_MADE: 'Pago realizado',
  READY_FOR_PICKUP: 'Listo para entrega',
  REJECTED: 'Rechazado'
};

const statusBadgeClass = {
  PENDING_CONFIRMATION: 'warning',
  PENDING_PAYMENT: 'info',
  PAYMENT_MADE: 'success',
  READY_FOR_PICKUP: 'primary',
  REJECTED: 'danger'
};

const categoryColorClasses = [
  'category-1',
  'category-2',
  'category-3',
  'category-4',
  'category-5',
  'category-6'
];

const stepColorClasses = {
  Entrada: 'step-entrada',
  'Plato principal': 'step-principal',
  Postre: 'step-postre'
};

const formatCurrency = (value) => {
  if (value === undefined || value === null || Number.isNaN(value)) return '—';
  try {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(value);
  } catch {
    return `$${value}`;
  }
};

const formatDateTime = (dateString) => {
  if (!dateString) return '—';
  try {
    const date = new Date(dateString);
    return new Intl.DateTimeFormat('es-AR', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  } catch {
    return dateString;
  }
};

const getDishIdFromUri = (uri) => {
  if (!uri) return null;
  const parts = uri.split('/');
  return parts[parts.length - 1] || null;
};

const ChefPanel = ({ user, onBack }) => {
  const chefId =
    user?.chefId ||
    user?.id ||
    user?.chef?.id ||
    user?.chef?.userId ||
    null;

  const [activeTab, setActiveTab] = useState('dishes');
  const [categories, setCategories] = useState([]);
  const [dishes, setDishes] = useState([]);
  const [dishesLoading, setDishesLoading] = useState(false);
  const [dishesError, setDishesError] = useState(null);
  const [dishFilters, setDishFilters] = useState({
    search: '',
    category: '',
    step: '',
    availability: 'all'
  });
  const [stockDrafts, setStockDrafts] = useState({});
  const [updatingStockId, setUpdatingStockId] = useState(null);
  const [updatingAvailabilityId, setUpdatingAvailabilityId] = useState(null);

  const initialCreateForm = {
    name: '',
    description: '',
    category: '',
    step: '',
    stock: '',
    price: '',
    image: null
  };

  const [createForm, setCreateForm] = useState(initialCreateForm);
  const [createErrors, setCreateErrors] = useState({});
  const [createFeedback, setCreateFeedback] = useState(null);
  const [createLoading, setCreateLoading] = useState(false);
  const [imagePreview, setImagePreview] = useState(null);
  const fileInputRef = useRef(null);

  const [salesStatus, setSalesStatus] = useState(1);
  const [sales, setSales] = useState([]);
  const [salesLoading, setSalesLoading] = useState(false);
  const [salesError, setSalesError] = useState(null);
  const [salesPage, setSalesPage] = useState(1);
  const [salesPagination, setSalesPagination] = useState({
    totalPages: 1,
    totalCount: 0,
    pageSize: 10
  });
  const [statusTotals, setStatusTotals] = useState({});

  const fetchCategories = useCallback(async () => {
    try {
      const data = await apiService.getCategories();
      setCategories(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error('Error al cargar categorías:', error);
    }
  }, []);

  const fetchDishes = useCallback(async () => {
    if (!chefId) return;
    setDishesLoading(true);
    setDishesError(null);
    try {
      const data = await apiService.getDishesByChef(chefId);
      setDishes(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error(error);
      setDishesError('No pudimos cargar tus platos. Intenta nuevamente.');
    } finally {
      setDishesLoading(false);
    }
  }, [chefId]);

  const fetchSales = useCallback(
    async (statusParam, pageParam) => {
      if (!chefId) return;
      setSalesLoading(true);
      setSalesError(null);
      try {
        const response = await apiService.getChefSales(
          chefId,
          statusParam,
          pageParam,
          10
        );
        const data = Array.isArray(response.data) ? response.data : [];
        const totalPages =
          parseInt(response.headers['x-total-pages'] || '1', 10) || 1;
        const totalCount =
          parseInt(response.headers['x-total-count'] || data.length || '0', 10) ||
          0;
        const pageSize =
          parseInt(response.headers['x-page-size'] || '10', 10) || 10;

        setSales(data);
        setSalesPagination({
          totalPages,
          totalCount,
          pageSize
        });
        setStatusTotals((prev) => ({
          ...prev,
          [statusParam]: totalCount
        }));
      } catch (error) {
        console.error(error);
        setSalesError('No pudimos cargar tus ventas. Intenta nuevamente.');
        setSales([]);
      } finally {
        setSalesLoading(false);
      }
    },
    [chefId]
  );

  useEffect(() => {
    fetchCategories();
  }, [fetchCategories]);

  useEffect(() => {
    if (activeTab === 'dishes') {
      fetchDishes();
    }
  }, [activeTab, fetchDishes]);

  useEffect(() => {
    if (activeTab === 'sales') {
      fetchSales(salesStatus, salesPage);
    }
  }, [activeTab, salesStatus, salesPage, fetchSales]);

  const dishStats = useMemo(() => {
    const total = dishes.length;
    const active = dishes.filter((dish) => dish.available).length;
    const paused = dishes.filter((dish) => !dish.available).length;
    const outOfStock = dishes.filter((dish) => dish.stock === 0).length;
    const lowStock = dishes.filter(
      (dish) => dish.stock > 0 && dish.stock <= 5
    ).length;

    return { total, active, paused, outOfStock, lowStock };
  }, [dishes]);

  const filteredDishes = useMemo(() => {
    return dishes.filter((dish) => {
      const matchesSearch = dishFilters.search
        ? dish.name?.toLowerCase().includes(dishFilters.search.toLowerCase())
        : true;

      const matchesCategory = dishFilters.category
        ? String(dish.categoryId) === dishFilters.category
        : true;

      const matchesStep = dishFilters.step
        ? dish.step === stepOptions.find((opt) => opt.value === dishFilters.step)?.label
        : true;

      let matchesAvailability = true;
      if (dishFilters.availability === 'active') {
        matchesAvailability = dish.available;
      } else if (dishFilters.availability === 'paused') {
        matchesAvailability = !dish.available;
      } else if (dishFilters.availability === 'out') {
        matchesAvailability = dish.stock === 0;
      }

      return matchesSearch && matchesCategory && matchesStep && matchesAvailability;
    });
  }, [dishes, dishFilters]);

  const handleFilterChange = (field, value) => {
    setDishFilters((prev) => ({
      ...prev,
      [field]: value
    }));
  };

  const handleStockDraftChange = (dishId, value) => {
    if (value === '') {
      setStockDrafts((prev) => {
        const updated = { ...prev };
        delete updated[dishId];
        return updated;
      });
      return;
    }

    if (/^\d+$/.test(value)) {
      setStockDrafts((prev) => ({
        ...prev,
        [dishId]: value
      }));
    }
  };

  const handleUpdateStock = async (dish) => {
    const draftValue = stockDrafts[dish.id];
    const newStock = draftValue !== undefined ? parseInt(draftValue, 10) : dish.stock;
    if (Number.isNaN(newStock) || newStock < 0) return;

    setUpdatingStockId(dish.id);
    try {
      await apiService.updateDishStock(dish.id, newStock);
      setDishes((prev) =>
        prev.map((item) =>
          item.id === dish.id ? { ...item, stock: newStock } : item
        )
      );
      setStockDrafts((prev) => {
        const updated = { ...prev };
        delete updated[dish.id];
        return updated;
      });
    } catch (error) {
      console.error(error);
      setDishesError('No pudimos actualizar el stock. Intenta nuevamente.');
    } finally {
      setUpdatingStockId(null);
    }
  };

  const handleToggleAvailability = async (dish) => {
    const newAvailability = !dish.available;
    setUpdatingAvailabilityId(dish.id);
    try {
      await apiService.updateDishAvailability(dish.id, newAvailability);
      setDishes((prev) =>
        prev.map((item) =>
          item.id === dish.id ? { ...item, available: newAvailability } : item
        )
      );
    } catch (error) {
      console.error(error);
      setDishesError('No pudimos actualizar la disponibilidad. Intenta nuevamente.');
    } finally {
      setUpdatingAvailabilityId(null);
    }
  };

  const handleCreateInputChange = (field, value) => {
    setCreateForm((prev) => ({
      ...prev,
      [field]: value
    }));
  };

  const handleFileChange = (file) => {
    handleCreateInputChange('image', file || null);
    if (file) {
      const reader = new FileReader();
      reader.onload = (event) => setImagePreview(event.target.result);
      reader.readAsDataURL(file);
    } else {
      setImagePreview(null);
    }
  };

  const validateCreateForm = () => {
    const errors = {};
    if (!createForm.name.trim()) errors.name = 'El nombre es obligatorio';
    if (!createForm.description.trim()) errors.description = 'La descripción es obligatoria';
    if (!createForm.category) errors.category = 'Selecciona una categoría';
    if (!createForm.step) errors.step = 'Selecciona la etapa del menú';

    if (!createForm.price || Number(createForm.price) <= 0) {
      errors.price = 'Ingresa un precio mayor a 0';
    }

    if (createForm.stock === '' || Number(createForm.stock) < 0) {
      errors.stock = 'El stock no puede ser negativo';
    }

    return errors;
  };

  const handleCreateDish = async (event) => {
    event.preventDefault();
    setCreateFeedback(null);
    const errors = validateCreateForm();
    setCreateErrors(errors);
    if (Object.keys(errors).length) return;

    const formData = new FormData();
    formData.append('name', createForm.name.trim());
    formData.append('description', createForm.description.trim());
    formData.append('category', createForm.category);
    formData.append('step', createForm.step);
    formData.append('stock', createForm.stock || 0);
    formData.append('price', createForm.price);
    if (createForm.image) {
      formData.append('image', createForm.image);
    }

    setCreateLoading(true);
    try {
      await apiService.createDish(formData);
      setCreateFeedback({
        type: 'success',
        message: 'Plato creado correctamente. Ya aparece en tu listado.'
      });
      setCreateForm(initialCreateForm);
      setImagePreview(null);
      setCreateErrors({});
      setActiveTab('dishes');
      fetchDishes();
    } catch (error) {
      console.error(error);
      const message =
        error?.response?.data?.error ||
        'No pudimos crear el plato. Revisa los datos e intenta nuevamente.';
      setCreateFeedback({ type: 'error', message });
    } finally {
      setCreateLoading(false);
    }
  };

  const handleSalesStatusChange = (statusId) => {
    setSalesStatus(statusId);
    setSalesPage(1);
  };

  const handleChangeSalesPage = (direction) => {
    setSalesPage((prev) => {
      if (direction === 'prev') {
        return Math.max(1, prev - 1);
      }
      if (direction === 'next') {
        return Math.min(salesPagination.totalPages, prev + 1);
      }
      return prev;
    });
  };

  const handleUpdateOrderStatus = async (orderId, newStatus) => {
    try {
      await apiService.updateOrderStatus(orderId, newStatus);
      // Recargar las ventas después de actualizar el estado
      fetchSales(salesStatus, salesPage);
    } catch (error) {
      console.error('Error actualizando estado del pedido:', error);
      setSalesError('No pudimos actualizar el estado del pedido. Intenta nuevamente.');
    }
  };

  const getCategoryClass = (categoryId) => {
    if (!categoryId && categoryId !== 0) return 'category-neutral';
    const index = Math.abs(parseInt(categoryId, 10)) % categoryColorClasses.length;
    return categoryColorClasses[index] || 'category-neutral';
  };

  const renderDishesTab = () => (
    <div className="panel-section">
      <div className="panel-section-header">
        <div>
          <h2>Mis platos</h2>
          <p>Gestioná el stock y la disponibilidad de todas tus preparaciones.</p>
        </div>
        <button className="panel-button" onClick={() => setActiveTab('create')}>
          ➕ Crear nuevo plato
        </button>
      </div>

      <div className="metrics-grid">
        <div className="metric-card">
          <span className="metric-label">Platos totales</span>
          <span className="metric-value">{dishStats.total}</span>
        </div>
        <div className="metric-card">
          <span className="metric-label">Activos</span>
          <span className="metric-value success">{dishStats.active}</span>
        </div>
        <div className="metric-card">
          <span className="metric-label">Pausados</span>
          <span className="metric-value warning">{dishStats.paused}</span>
        </div>
        <div className="metric-card">
          <span className="metric-label">Sin stock</span>
          <span className="metric-value danger">{dishStats.outOfStock}</span>
        </div>
        <div className="metric-card">
          <span className="metric-label">Stock bajo (≤5)</span>
          <span className="metric-value info">{dishStats.lowStock}</span>
        </div>
      </div>

      <div className="filters-card">
        <div className="filters-row search-row">
          <div className="filter-control search-control">
            <label htmlFor="dish-search">Buscar</label>
            <div className="search-input-wrapper">
              <span className="search-icon" aria-hidden="true">🔍</span>
              <input
                className="search-field"
                id="dish-search"
                type="text"
                placeholder="Buscar por nombre o descripción"
                value={dishFilters.search}
                onChange={(e) => handleFilterChange('search', e.target.value)}
                aria-label="Buscar plato por nombre o descripción"
              />
              {dishFilters.search && (
                <button
                  type="button"
                  className="clear-search"
                  onClick={() => handleFilterChange('search', '')}
                  aria-label="Limpiar búsqueda"
                >
                  ×
                </button>
              )}
            </div>
            <span className="field-hint">Filtra por nombre o descripción</span>
          </div>
        </div>
        <div className="filters-row filters-grid">
          <div className="filter-control">
            <label>Categoría</label>
            <select
              value={dishFilters.category}
              onChange={(e) => handleFilterChange('category', e.target.value)}
            >
              <option value="">Todas</option>
              {categories.map((category) => (
                <option key={category.id} value={String(category.id)}>
                  {category.name}
                </option>
              ))}
            </select>
          </div>
          <div className="filter-control">
            <label>Etapa</label>
            <select
              value={dishFilters.step}
              onChange={(e) => handleFilterChange('step', e.target.value)}
            >
              <option value="">Todas</option>
              {stepOptions.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>
          <div className="filter-control">
            <label>Estado</label>
            <select
              value={dishFilters.availability}
              onChange={(e) => handleFilterChange('availability', e.target.value)}
            >
              {availabilityFilters.map((filter) => (
                <option key={filter.value} value={filter.value}>
                  {filter.label}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      <div className="panel-table-wrapper">
        {dishesLoading ? (
          <div className="panel-loader">Cargando platos...</div>
        ) : dishesError ? (
          <div className="panel-error">{dishesError}</div>
        ) : filteredDishes.length === 0 ? (
          <div className="panel-empty">
            <p>No encontramos platos para este filtro.</p>
            <button
              className="panel-button ghost"
              onClick={() =>
                setDishFilters({
                  search: '',
                  category: '',
                  step: '',
                  availability: 'all'
                })
              }
            >
              Limpiar filtros
            </button>
          </div>
        ) : (
          <table className="panel-table">
            <thead>
              <tr>
                <th>Plato</th>
                <th>Categoría y etapa</th>
                <th>Precio</th>
                <th>Stock</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {filteredDishes.map((dish) => (
                <tr key={dish.id}>
                  <td>
                    <div className="dish-info-cell">
                      <img
                        src={dish.image || '/media/plato.png'}
                        alt={dish.name}
                        onError={(e) => {
                          e.target.src = '/media/plato.png';
                        }}
                      />
                      <div>
                        <strong>{dish.name}</strong>
                        <p>{dish.description}</p>
                      </div>
                    </div>
                  </td>
                  <td>
                    <div className="tag-stack">
                      {dish.step && (
                        <span className={`tag step ${stepColorClasses[dish.step] || 'step-default'}`}>
                          {dish.step}
                        </span>
                      )}
                      <span className={`tag category ${getCategoryClass(dish.categoryId)}`}>
                        {dish.categoryName || 'Sin categoría'}
                      </span>
                    </div>
                  </td>
                  <td>{formatCurrency(dish.price)}</td>
                  <td>
                    <div className="stock-editor">
                      <input
                        type="number"
                        min="0"
                        value={
                          stockDrafts[dish.id] !== undefined
                            ? stockDrafts[dish.id]
                            : dish.stock
                        }
                        onChange={(e) =>
                          handleStockDraftChange(dish.id, e.target.value)
                        }
                      />
                      <button
                        className="panel-button secondary"
                        onClick={() => handleUpdateStock(dish)}
                        disabled={updatingStockId === dish.id}
                      >
                        {updatingStockId === dish.id ? 'Guardando...' : 'Actualizar'}
                      </button>
                    </div>
                  </td>
                  <td>
                    <div className="status-cell">
                      <span
                        className={`status-badge ${
                          dish.available ? 'success' : 'warning'
                        }`}
                      >
                        {dish.available ? 'Publicado' : 'Pausado'}
                      </span>
                      <button
                        className="panel-button ghost"
                        onClick={() => handleToggleAvailability(dish)}
                        disabled={updatingAvailabilityId === dish.id}
                      >
                        {updatingAvailabilityId === dish.id
                          ? 'Actualizando...'
                          : dish.available
                          ? 'Pausar'
                          : 'Publicar'}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );

  const renderCreateTab = () => (
    <div className="panel-section panel-form-section">
      <div className="panel-section-header">
        <div>
          <h2>Crear nuevo plato</h2>
          <p>Completá los campos para sumar una nueva preparación a tu menú.</p>
        </div>
        <button className="panel-button ghost" onClick={() => setActiveTab('dishes')}>
          ← Volver al listado
        </button>
      </div>

      {createFeedback && (
        <div className={`alert ${createFeedback.type}`}>
          {createFeedback.message}
        </div>
      )}

      <form className="create-dish-form" onSubmit={handleCreateDish}>
        <div className="form-row multi compact">
          <div className="form-field name-field">
            <label>Nombre del plato</label>
            <input
              type="text"
              value={createForm.name}
              onChange={(e) => handleCreateInputChange('name', e.target.value)}
            />
            {createErrors.name && <span className="field-error">{createErrors.name}</span>}
          </div>
          <div className="form-field price-field">
            <label>Precio</label>
            <input
              type="number"
              min="0"
              step="50"
              value={createForm.price}
              onChange={(e) => handleCreateInputChange('price', e.target.value)}
            />
            {createErrors.price && <span className="field-error">{createErrors.price}</span>}
          </div>
        </div>

        <div className="form-row multi">
          <div className="form-field">
            <label>Stock disponible</label>
            <input
              type="number"
              min="0"
              value={createForm.stock}
              onChange={(e) => handleCreateInputChange('stock', e.target.value)}
            />
            {createErrors.stock && <span className="field-error">{createErrors.stock}</span>}
          </div>
          <div className="form-field">
            <label>Categoría</label>
            <select
              value={createForm.category}
              onChange={(e) => handleCreateInputChange('category', e.target.value)}
            >
              <option value="">Seleccioná una categoría</option>
              {categories.map((category) => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </select>
            {createErrors.category && (
              <span className="field-error">{createErrors.category}</span>
            )}
          </div>
          <div className="form-field">
            <label>Etapa del menú</label>
            <select
              value={createForm.step}
              onChange={(e) => handleCreateInputChange('step', e.target.value)}
            >
              <option value="">Seleccioná una opción</option>
              {stepOptions.map((option) => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
            {createErrors.step && (
              <span className="field-error">{createErrors.step}</span>
            )}
          </div>
        </div>

        <div className="form-row single">
          <div className="form-field full-width">
            <label>Descripción</label>
            <textarea
              value={createForm.description}
              onChange={(e) => handleCreateInputChange('description', e.target.value)}
              rows={4}
            />
            {createErrors.description && (
              <span className="field-error">{createErrors.description}</span>
            )}
          </div>
        </div>

        <div className="form-row image-row">
          <div className="form-field">
            <label>Imagen (opcional)</label>
            <input
              type="file"
              accept="image/*"
              ref={fileInputRef}
              className="file-input-hidden"
              onChange={(e) => handleFileChange(e.target.files?.[0] || null)}
            />
            <span className="field-hint">
              Recomendado: JPG o PNG, máximo 2MB.
            </span>
          </div>
          <div className={`image-preview ${imagePreview ? '' : 'empty'}`}>
            <div className="image-preview-header">
              <span>Vista previa</span>
            </div>
            {imagePreview ? (
              <img src={imagePreview} alt="Vista previa del plato" />
            ) : (
              <div className="image-placeholder">No seleccionaste una imagen</div>
            )}
            <button
              type="button"
              className="panel-button secondary image-upload-trigger"
              onClick={() => fileInputRef.current?.click()}
            >
              {imagePreview ? 'Cambiar imagen' : 'Seleccionar imagen'}
            </button>
          </div>
        </div>

        <div className="form-actions">
          <button
            type="submit"
            className="panel-button"
            disabled={createLoading}
          >
            {createLoading ? 'Guardando...' : 'Publicar plato'}
          </button>
        </div>
      </form>
    </div>
  );

  const renderSalesTab = () => (
    <div className="panel-section">
      <div className="panel-section-header">
        <div>
          <h2>Mis ventas</h2>
          <p>Seguimiento en tiempo real de tus pedidos y su estado.</p>
        </div>
        <div className="sales-summary">
          <span>Total de pedidos: {salesPagination.totalCount}</span>
          <span>
            Página {salesPage} de {salesPagination.totalPages}
          </span>
        </div>
      </div>

      <div className="sales-status-tabs">
        {saleStatusOptions.map((status) => {
          const isActive = salesStatus === status.id;
          const totalForStatus = statusTotals[status.id];
          return (
            <button
              key={status.id}
              className={`status-tab ${isActive ? 'active' : ''}`}
              onClick={() => handleSalesStatusChange(status.id)}
            >
              <span className="status-tab-icon">{status.icon}</span>
              <span className="status-tab-title">{status.label}</span>
              <span className="status-tab-count">
                {totalForStatus === undefined ? '—' : totalForStatus}
              </span>
            </button>
          );
        })}
      </div>

      <div className="panel-table-wrapper">
        {salesLoading ? (
          <div className="panel-loader">Cargando ventas...</div>
        ) : salesError ? (
          <div className="panel-error">{salesError}</div>
        ) : sales.length === 0 ? (
          <div className="panel-empty">
            <p>No hay pedidos en este estado.</p>
          </div>
        ) : (
          <table className="panel-table sales-table">
            <thead>
              <tr>
                <th>Pedido</th>
                <th>Fecha y hora</th>
                <th>Estado</th>
                <th>Pago</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {sales.map((sale) => (
                <tr key={sale.id}>
                  <td>
                    <strong>Pedido #{sale.id}</strong>
                    <ul className="sale-items">
                      {sale.items?.length
                        ? sale.items.map((item, index) => (
                            <li key={`${sale.id}-${index}`}>
                              Plato #{getDishIdFromUri(item.dish)} · {item.quantity} porciones
                            </li>
                          ))
                        : <li>Sin detalles disponibles</li>}
                    </ul>
                  </td>
                  <td>{formatDateTime(sale.date)}</td>
                  <td>
                    <span
                      className={`status-badge ${
                        statusBadgeClass[sale.status] || 'neutral'
                      }`}
                    >
                      {statusLabels[sale.status] || sale.status}
                    </span>
                  </td>
                  <td>
                    <div className="payment-status">
                      <span
                        className={`status-badge ${
                          sale.paid ? 'success' : 'warning'
                        }`}
                      >
                        {sale.paid ? 'Pago acreditado' : 'Pendiente de pago'}
                      </span>
                      <span
                        className={`status-badge ${
                          sale.confirmed ? 'primary' : 'neutral'
                        }`}
                      >
                        {sale.confirmed ? 'Confirmado' : 'Sin confirmar'}
                      </span>
                    </div>
                  </td>
                  <td>
                    <div className="actions-column">
                      {sale.paymentImage && (
                        <a
                          className="panel-button secondary"
                          href={sale.paymentImage}
                          target="_blank"
                          rel="noreferrer"
                        >
                          Ver comprobante
                        </a>
                      )}
                      {sale.status === 'PENDING_CONFIRMATION' && (
                        <>
                          <button
                            className="panel-button"
                            onClick={() => handleUpdateOrderStatus(sale.id, 'PENDING_PAYMENT')}
                          >
                            Aceptar
                          </button>
                          <button
                            className="panel-button danger"
                            onClick={() => handleUpdateOrderStatus(sale.id, 'REJECTED')}
                          >
                            Rechazar
                          </button>
                        </>
                      )}
                      {sale.status === 'PENDING_PAYMENT' && sale.paymentImage && (
                        <button
                          className="panel-button"
                          onClick={() => handleUpdateOrderStatus(sale.id, 'PAYMENT_MADE')}
                        >
                          Aceptar pago
                        </button>
                      )}
                      {sale.status === 'PAYMENT_MADE' && (
                        <button
                          className="panel-button"
                          onClick={() => handleUpdateOrderStatus(sale.id, 'READY_FOR_PICKUP')}
                        >
                          Marcar como listo
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {sales.length > 0 && (
        <div className="panel-pagination">
          <button
            className="panel-button ghost"
            disabled={salesPage === 1}
            onClick={() => handleChangeSalesPage('prev')}
          >
            ← Anterior
          </button>
          <span>
            Página {salesPage} de {salesPagination.totalPages}
          </span>
          <button
            className="panel-button ghost"
            disabled={salesPage === salesPagination.totalPages}
            onClick={() => handleChangeSalesPage('next')}
          >
            Siguiente →
          </button>
        </div>
      )}
    </div>
  );

  if (!chefId) {
    return (
      <div className="chef-panel-wrapper">
        <div className="chef-panel-container">
          <div className="chef-panel-header">
            <h1>👨‍🍳 Panel de Chef</h1>
            <p>
              Necesitás completar el registro de chef para acceder a estas herramientas.
            </p>
            <button
              className="panel-button"
              onClick={() => (window.location.hash = '#/become-chef')}
            >
              Registrarme como chef
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="chef-panel-wrapper">
    <div className="chef-panel-container">
      <div className="chef-panel-header">
        <h1>👨‍🍳 Panel de Chef</h1>
            <p>
              Hola {user?.firstName || user?.name || 'chef'}, gestioná tus platos y pedidos desde un solo lugar.
            </p>
      </div>

      <div className="chef-panel-tabs">
        <button
          className={`panel-tab ${activeTab === 'dishes' ? 'active' : ''}`}
          onClick={() => setActiveTab('dishes')}
        >
          <span className="tab-icon">🍽️</span>
            <span>Mis platos</span>
        </button>
        <button
          className={`panel-tab ${activeTab === 'create' ? 'active' : ''}`}
          onClick={() => setActiveTab('create')}
        >
          <span className="tab-icon">➕</span>
            <span>Crear plato</span>
        </button>
        <button
          className={`panel-tab ${activeTab === 'sales' ? 'active' : ''}`}
          onClick={() => setActiveTab('sales')}
        >
          <span className="tab-icon">💰</span>
            <span>Mis ventas</span>
        </button>
      </div>

      <div className="chef-panel-content">
          {activeTab === 'dishes' && renderDishesTab()}
          {activeTab === 'create' && renderCreateTab()}
          {activeTab === 'sales' && renderSalesTab()}
          </div>
      </div>
    </div>
  );
};

export default ChefPanel;
