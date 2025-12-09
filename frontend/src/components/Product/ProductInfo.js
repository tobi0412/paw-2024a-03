import React from 'react';

const ProductInfo = ({ product }) => {
  if (!product) {
    return null;
  }

  const price = product.price != null ? product.price : 0;
  const name = product.name || '';
  const description = product.description || '';

  return (
    <div className="product-info">
      <h1 className="product-title">{name}</h1>
      <p className="product-description">{description}</p>
      <div className="product-price">${price.toLocaleString()}</div>
    </div>
  );
};

export default ProductInfo;
