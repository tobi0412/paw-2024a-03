import React, { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ArrowLeft, Share2, ChefHat, CheckCircle } from 'lucide-react';
import ProductImage from './ProductImage';
import ProductInfo from './ProductInfo';
import QuantitySelector from './QuantitySelector';
import AddToCartButton from './AddToCartButton';
import ChefInfoLink from '../Chef/ChefInfoLink';
import StockIndicator from './StockIndicator';
import LocationTag from './LocationTag';
import { ensureChefUri } from '../../utils/resourceHelpers';

const ProductDetailCard = ({ dish, onAddToCart, onGoHome, onShare, onSeeMoreDishes, onAddAndGoToChef }) => {
  const { t } = useTranslation();
  const [quantity, setQuantity] = useState(1);
  const [isAddingToCart, setIsAddingToCart] = useState(false);
  const [showShareNotification, setShowShareNotification] = useState(false);

  const handleAddToCart = async (_, qty) => {
    setIsAddingToCart(true);
    try {
      // Si hay función para añadir y navegar al chef, usarla (ya incluye addToCart)
      if (onAddAndGoToChef) {
        onAddAndGoToChef(dish, qty);
      } else {
        // Si no, solo añadir al carrito
        await onAddToCart(dish, qty);
      }
      // Opcional: mostrar feedback de éxito
      setQuantity(1); // Reset quantity after successful add
    } catch (error) {
      console.error('Error adding to cart:', error);
    } finally {
      setIsAddingToCart(false);
    }
  };

  const handleQuantityChange = (newQuantity) => {
    setQuantity(newQuantity);
  };

  const handleGoHome = () => {
    if (onGoHome) {
      onGoHome();
    } else {
      window.location.hash = '#/';
    }
  };

  const handleShare = async () => {
    try {
      const currentUrl = window.location.href;
      await navigator.clipboard.writeText(currentUrl);
      setShowShareNotification(true);
      setTimeout(() => {
        setShowShareNotification(false);
      }, 3000);
    } catch (err) {
      console.error('Error al copiar URL:', err);
      // Fallback para navegadores que no soportan clipboard API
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

  const handleSeeMoreDishes = () => {
    const chefRef = ensureChefUri(dish.chef);
    if (!chefRef) return;
    if (onSeeMoreDishes) {
      onSeeMoreDishes(chefRef);
    } else {
      window.location.hash = `#/chef/${encodeURIComponent(chefRef)}`;
    }
  };

  return (
    <div className="product-detail-container">
      <div className="product-detail-card">
        <div className="product-detail-content">
          {/* Left section - Image */}
          <div className="product-detail-image">
            <ProductImage
              src={dish.image}
              alt={dish.name}
              className="product-image--zoom"
            />
          </div>

          {/* Right section - Details and ordering */}
          <div className="product-detail-info">
            <ProductInfo product={dish} />

            {/* Chef Information */}
            {dish.chef && (
              <div className="product-chef-section">
                <h3>{t('dishDetail.preparedBy')}</h3>
                <ChefInfoLink
                  chef={dish.chef}
                  onChefClick={handleSeeMoreDishes}
                />
              </div>
            )}

            {/* Location */}
            {dish.neighborhoodName && (
              <LocationTag
                location={dish.neighborhoodName}
                className="product-location"
              />
            )}

            {/* Stock Indicator */}
            <StockIndicator stock={dish.stock} />

            {/* Order Section */}
            <div className="product-order-section">
              <h3>{t('dishDetail.selectQuantity')}</h3>
              <div className="product-order-controls">
                <QuantitySelector
                  quantity={quantity}
                  onQuantityChange={handleQuantityChange}
                  maxStock={dish.stock}
                  disabled={dish.stock === 0}
                />
                <AddToCartButton
                  quantity={quantity}
                  onAddToCart={handleAddToCart}
                  disabled={dish.stock === 0 || quantity <= 0}
                  loading={isAddingToCart}
                />
              </div>
            </div>
          </div>
        </div>

        {/* Bottom action buttons */}
        <div className="product-action-buttons">
          <button
            className="product-action-btn"
            onClick={handleGoHome}
          >
            <ArrowLeft size={16} /> {t('dishDetail.backToHome')}
          </button>
          <button
            className="product-action-btn"
            onClick={handleShare}
          >
            <Share2 size={16} /> {t('dishDetail.share')}
          </button>
          <button
            className="product-action-btn"
            onClick={handleSeeMoreDishes}
          >
            <ChefHat size={16} /> {t('dishDetail.seeMoreFromChef')}
          </button>
        </div>
      </div>

      {/* Notificación de compartir */}
      {showShareNotification && (
        <div className="share-notification">
          <div className="share-notification-content">
            <CheckCircle size={16} className="share-notification-icon" />
            <span className="share-notification-text">{t('dishDetail.urlCopied')}</span>
          </div>
        </div>
      )}
    </div>
  );
};

export default ProductDetailCard;