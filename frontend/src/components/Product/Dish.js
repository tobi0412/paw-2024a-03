import React, { useState } from 'react';
import ProductImage from './ProductImage';
import ProductInfo from './ProductInfo';
import QuantitySelector from './QuantitySelector';
import AddToCartButton from './AddToCartButton';
import ChefInfoLink from '../Chef/ChefInfoLink';
import StockIndicator from './StockIndicator';
import LocationTag from './LocationTag';

const ProductDetailCard = ({ dish, onAddToCart, onGoHome, onShare, onSeeMoreDishes }) => {
  const [quantity, setQuantity] = useState(1);
  const [isAddingToCart, setIsAddingToCart] = useState(false);

  const handleAddToCart = async (productId, qty) => {
    setIsAddingToCart(true);
    try {
      await onAddToCart(dish, qty);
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

  const handleShare = () => {
    if (onShare) {
      onShare(dish);
    } else {
      // Default share functionality
      if (navigator.share) {
        navigator.share({
          title: dish.name,
          text: `Mira este delicioso plato: ${dish.name}`,
          url: window.location.href
        });
      } else {
        // Fallback: copy to clipboard
        navigator.clipboard.writeText(window.location.href);
        alert('Enlace copiado al portapapeles');
      }
    }
  };

  const handleSeeMoreDishes = () => {
    if (onSeeMoreDishes) {
      onSeeMoreDishes(dish.chefId);
    } else {
      window.location.hash = `#/chef/${dish.chefId}`;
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
                <h3>Preparado por:</h3>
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
              <h3>Seleccionar cantidad:</h3>
              <div className="product-order-controls">
                <QuantitySelector
                  quantity={quantity}
                  onQuantityChange={handleQuantityChange}
                  maxStock={dish.stock}
                  disabled={dish.stock === 0}
                />
                <AddToCartButton
                  productId={dish.id}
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
            ← Volver al inicio
          </button>
          <button 
            className="product-action-btn"
            onClick={handleShare}
          >
            📤 Compartir
          </button>
          <button 
            className="product-action-btn"
            onClick={handleSeeMoreDishes}
          >
            👨‍🍳 Ver más platos del chef
          </button>
        </div>
      </div>
    </div>
  );
};

export default ProductDetailCard;