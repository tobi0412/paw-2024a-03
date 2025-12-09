import React from 'react';
import CachedImage from '../Common/CachedImage';
import '../Common/CachedImage.css';

const ProductImage = ({ src, alt, className = '' }) => {
  return (
    <div className={`product-image ${className}`}>
      <CachedImage
        src={src}
        alt={alt}
        onError={(e) => {
          console.error('Error loading product image:', e);
        }}
      />
    </div>
  );
};

export default ProductImage;
