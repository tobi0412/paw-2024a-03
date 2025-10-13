import React from 'react';

const ProductInfo = ({ product }) => {
  return (
    <div className="product-info">
      <h1 className="product-title">{product.name}</h1>
      <p className="product-description">{product.description}</p>
      <div className="product-price">${product.price.toLocaleString()}</div>
    </div>
  );
};

export default ProductInfo;
