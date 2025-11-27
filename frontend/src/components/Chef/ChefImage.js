import React, { useState } from 'react';
import { resolveChefId } from '../../utils/resourceHelpers';

const ChefImage = ({ chef, className = '', style = {} }) => {
  const [imageError, setImageError] = useState(false);

  const handleImageError = (e) => {
    console.log('Error loading chef image:', e.target.src);
    setImageError(true);
  };

  const placeholderStyle = {
    display: (chef.image && !imageError) ? 'none' : 'flex',
    width: '100%',
    height: '100%',
    alignItems: 'center',
    justifyContent: 'center',
    fontSize: '4rem',
    color: '#6c757d',
    backgroundColor: '#f8f9fa',
    ...style
  };

  // Debug info
  console.log('ChefImage render:', {
    chefId: resolveChefId(chef),
    chefName: `${chef.firstName} ${chef.lastName}`,
    image: chef.image,
    imageError
  });

  return (
    <>
      {chef.image && !imageError ? (
        <img 
          src={chef.image} 
          alt={`${chef.firstName} ${chef.lastName}`}
          className={className}
          onError={handleImageError}
        />
      ) : (
        <img 
          src="/media/cocinero.png" 
          alt={`${chef.firstName} ${chef.lastName}`}
          className={className}
          onError={(e) => {
            // Si falla la imagen por defecto, mostrar placeholder
            e.target.style.display = 'none';
            e.target.nextSibling.style.display = 'flex';
          }}
        />
      )}
      <div 
        className="chef-placeholder" 
        style={placeholderStyle}
      >
        👨‍🍳
      </div>
    </>
  );
};

export default ChefImage;
