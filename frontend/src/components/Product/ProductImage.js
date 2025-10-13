import React from 'react';

const ProductImage = ({ src, alt, className = '' }) => {
  return (
    <div className={`product-image ${className}`}>
      <img 
        src={src || "/media/plato.png"} 
        alt={alt}
        onError={(e) => {
          e.target.src = "/media/plato.png";
        }}
      />
    </div>
  );
};

export default ProductImage;
