import React, { useState, useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { MapPin, UtensilsCrossed, Cake, Share2, CheckCircle, Salad, X } from 'lucide-react';
import DishCard from '../Product/DishCard';
import Cart from '../Cart/Cart';
import ChefImage from './ChefImage';
import { translateCategory } from '../../utils/categoryUtils';
import { fixEncoding } from '../../utils/encodingUtils';
import { getResourceKey, ensureChefUri, resolveChefId } from '../../utils/resourceHelpers';

const ChefDetail = ({
  selectedChef,
  chefMenu,
  cart,
  onAddToCart,
  onRemoveFromCart,
  onUpdateQuantity,
  onOrder,
  cartOpenTrigger,
  shouldCloseCart = false
}) => {
  const { t } = useTranslation();
  const [activeStep, setActiveStep] = useState('entrada');
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [showShareNotification, setShowShareNotification] = useState(false);
  const [viewingDish, setViewingDish] = useState(null);

  const availableCategories = useMemo(() => {
    const dishes = chefMenu[activeStep] || [];
    const categoriesSet = new Set(dishes.map(dish => dish.categoryName).filter(Boolean));
    return Array.from(categoriesSet).sort();
  }, [chefMenu, activeStep]);

  // Filtrar platos
  const filteredDishes = useMemo(() => {
    const dishes = chefMenu[activeStep] || [];
    // Filtrar platos sin stock
    const dishesWithStock = dishes.filter(dish => dish.stock > 0);

    if (selectedCategory === 'all') {
      return dishesWithStock;
    }
    return dishesWithStock.filter(dish => dish.categoryName === selectedCategory);
  }, [chefMenu, activeStep, selectedCategory]);

  React.useEffect(() => {
    setSelectedCategory('all');
  }, [activeStep]);

  const getStepTitle = (step) => {
    const stepTitles = {
      entrada: t('chefDetail.steps.starters'),
      principal: t('chefDetail.steps.mains'),
      postre: t('chefDetail.steps.desserts')
    };
    return stepTitles[step] || step;
  };

  const getStepIcon = (step) => {
    const stepIcons = {
      entrada: <Salad size={18} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />,
      principal: <UtensilsCrossed size={18} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />,
      postre: <Cake size={18} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />
    };
    return stepIcons[step] || <UtensilsCrossed size={18} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />;
  };

  const getRatingStars = (rating) => {
    const fullStars = Math.floor(rating || 0);
    const emptyStars = 5 - fullStars;
    return '★'.repeat(fullStars) + '☆'.repeat(emptyStars);
  };

  const formatRating = (rating) => {
    return rating ? rating.toFixed(1) : '0.0';
  };

  const formatPrice = (price) => {
    return new Intl.NumberFormat('es-AR', {
      style: 'currency',
      currency: 'ARS',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(price);
  };

  const handleShareChef = async () => {
    try {
      const currentUrl = window.location.href;
      await navigator.clipboard.writeText(currentUrl);
      setShowShareNotification(true);
      setTimeout(() => {
        setShowShareNotification(false);
      }, 3000);
    } catch (err) {
      console.error('Error copying URL:', err);
      const textArea = document.createElement('textarea');
      textArea.value = window.location.href;
      document.body.appendChild(textArea);
      textArea.select();
      document.execCommand('copy');
      document.body.removeChild(textArea);
      setShowShareNotification(true);
      setTimeout(() => {
        setShowShareNotification(false);
      }, 3000);
    }
  };

  return (
    <div className="chef-detail-container">
      {selectedChef && (
        <>
          {/* Header del chef - información arriba centrada */}
          <div className="chef-header">
            <div className="chef-header-content">
              <div className="chef-avatar">
                <ChefImage
                  chef={selectedChef}
                  style={{ fontSize: '3rem' }}
                />
              </div>
              <div className="chef-info-main">
                <h2>{selectedChef.firstName} {selectedChef.lastName}</h2>
                <p className="chef-location">
                  <MapPin size={16} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />
                  {selectedChef.neighborhoodName ? fixEncoding(selectedChef.neighborhoodName) : ''}
                </p>
                <div className="chef-rating">
                  <span className="rating-stars">
                    {getRatingStars(selectedChef.rating)}
                  </span>
                  <span className="rating-value">({formatRating(selectedChef.rating)})</span>
                  <span className="rating-count">
                    {selectedChef.ratingQty === 0 || !selectedChef.ratingQty
                      ? `(${t('reviews.noReviewsYet')})`
                      : `(${selectedChef.ratingQty} ${selectedChef.ratingQty === 1 ? t('reviews.reviewSingular') : t('reviews.reviewPlural')})`}
                  </span>
                </div>
              </div>
              <div className="chef-info-secondary">
                <div className="chef-description-container">
                  <p className="chef-description">{selectedChef.description}</p>
                </div>
              </div>
              <div className="chef-actions">
                <button
                  className="reviews-btn"
                  onClick={() => {
                    const chefId = resolveChefId(selectedChef);
                    if (chefId) {
                      window.location.hash = `#/chef/${chefId}/reviews`;
                    }
                  }}
                >
                  {t('chefDetail.viewReviews')}
                </button>
                <button className="share-btn" onClick={handleShareChef}>
                  <Share2 size={18} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />
                  {t('chefDetail.share')}
                </button>
              </div>
            </div>
          </div>

          {/* Contenido principal - platos y carrito */}
          <div className="chef-main-content">
            {/* Sección de menú */}
            <div className="menu-content">
              {/* Tabs de Steps (Entrada, Principal, Postre) */}
              <div className="menu-tabs">
                <button
                  className={`menu-tab ${activeStep === 'entrada' ? 'active' : ''}`}
                  onClick={() => setActiveStep('entrada')}
                >
                  {getStepIcon('entrada')} {t('chefDetail.steps.starters')}
                  {chefMenu.entrada?.length > 0 && (
                    <span className="tab-count">{chefMenu.entrada.length}</span>
                  )}
                </button>
                <button
                  className={`menu-tab ${activeStep === 'principal' ? 'active' : ''}`}
                  onClick={() => setActiveStep('principal')}
                >
                  {getStepIcon('principal')} {t('chefDetail.steps.mains')}
                  {chefMenu.principal?.length > 0 && (
                    <span className="tab-count">{chefMenu.principal.length}</span>
                  )}
                </button>
                <button
                  className={`menu-tab ${activeStep === 'postre' ? 'active' : ''}`}
                  onClick={() => setActiveStep('postre')}
                >
                  {getStepIcon('postre')} {t('chefDetail.steps.desserts')}
                  {chefMenu.postre?.length > 0 && (
                    <span className="tab-count">{chefMenu.postre.length}</span>
                  )}
                </button>
              </div>

              {/* Filtros de Categorías */}
              {availableCategories.length > 0 && (
                <div className="category-filters">
                  <button
                    className={`category-filter ${selectedCategory === 'all' ? 'active' : ''}`}
                    onClick={() => setSelectedCategory('all')}
                  >
                    {t('chefDetail.allCategories')}
                  </button>
                  {availableCategories.map((category) => (
                    <button
                      key={category}
                      className={`category-filter ${selectedCategory === category ? 'active' : ''}`}
                      onClick={() => setSelectedCategory(category)}
                    >
                      <UtensilsCrossed size={16} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} />
                      {translateCategory(category, t)}
                    </button>
                  ))}
                </div>
              )}

              {/* Sección de platos */}
              <div className="menu-section">
                <h3>{getStepIcon(activeStep)} {getStepTitle(activeStep)}</h3>
                {selectedCategory !== 'all' && (
                  <p className="filter-indicator">
                    {t('chefDetail.showing')}: <UtensilsCrossed size={16} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.25rem' }} /> {translateCategory(selectedCategory, t)}
                  </p>
                )}
                <div className="dishes-grid">
                  {filteredDishes.length > 0 ? (
                    filteredDishes.map((dish, idx) => (
                      <DishCard
                        key={getResourceKey(dish, `chef-dish-${idx}`)}
                        dish={dish}
                        onAddToCart={onAddToCart}
                        onCardClick={() => setViewingDish(dish)}
                      />
                    ))
                  ) : (
                    <p className="no-dishes">
                      {selectedCategory === 'all'
                        ? t(`chefDetail.noDishes.${activeStep}`)
                        : t(`chefDetail.noDishes.${activeStep}WithCategory`, { category: translateCategory(selectedCategory, t) })
                      }
                    </p>
                  )}
                </div>
              </div>
            </div>

            {/* Carrito */}
            <Cart
              cart={cart}
              onRemoveFromCart={onRemoveFromCart}
              onUpdateQuantity={onUpdateQuantity}
              onOrder={onOrder}
              openTrigger={cartOpenTrigger}
              shouldClose={shouldCloseCart}
            />
          </div>
        </>
      )}

      {/* Modal de detalle de plato */}
      {viewingDish && (
        <div className="edit-dish-modal-overlay" onClick={() => setViewingDish(null)}>
          <div className="edit-dish-modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="edit-dish-modal-header">
              <div>
                <h2>{viewingDish.name}</h2>
                {viewingDish.categoryName && (
                  <p>{translateCategory(viewingDish.categoryName, t)}</p>
                )}
              </div>
              <button
                className="edit-dish-modal-close"
                onClick={() => setViewingDish(null)}
                aria-label={t('common.close')}
              >
                <X size={24} />
              </button>
            </div>
            <div className="edit-dish-modal-body">
              <div className="dish-detail-header">
                <div className="dish-detail-image">
                  <img
                    src={viewingDish.image || '/media/default-dish.png'}
                    alt={viewingDish.name}
                    onError={(e) => {
                      e.target.src = '/media/default-dish.png';
                    }}
                    style={{ width: '100%', borderRadius: '8px', objectFit: 'cover' }}
                  />
                </div>
                <div className="dish-detail-main">
                  {viewingDish.description && (
                    <p>{viewingDish.description}</p>
                  )}
                  <p><strong>{t('chefPanel.table.price')}:</strong> {formatPrice(viewingDish.price)}</p>
                  <p><strong>{t('chefPanel.table.stock')}:</strong> {viewingDish.stock}</p>
                  {viewingDish.step && (
                    <p><strong>{t('chefPanel.dishes.filters.step')}:</strong> {viewingDish.step}</p>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Notificación de compartir */}
      {showShareNotification && (
        <div className="share-notification">
          <div className="share-notification-content">
            <CheckCircle size={20} style={{ display: 'inline-block', verticalAlign: 'middle', marginRight: '0.5rem' }} />
            <span className="share-notification-text">{t('chefDetail.urlCopied')}</span>
          </div>
        </div>
      )}

    </div>
  );
};

export default ChefDetail;
