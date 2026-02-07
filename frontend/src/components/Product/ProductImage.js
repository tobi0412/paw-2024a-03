import React, { useCallback } from 'react';
import CachedImage from '../Common/CachedImage';
import '../Common/CachedImage.css';

const ProductImage = ({ src, alt, className = '' }) => {
  // Memoize error handler to prevent unnecessary re-renders
  const handleError = useCallback((e) => {
    console.error('Error loading product image:', e);
  }, []);

  return (
    <div className={`product-image ${className}`}>
      <CachedImage
        src={src}
        alt={alt}
        onError={handleError}
      />
    </div>
  );
};

// Memoize component to prevent re-renders when parent updates but image props haven't changed
export default React.memo(ProductImage);
