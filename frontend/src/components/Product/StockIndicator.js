import React from 'react';
import { useTranslation } from 'react-i18next';

const StockIndicator = ({ stock, lowStockThreshold = 10 }) => {
  const { t } = useTranslation();
  const isLowStock = stock <= lowStockThreshold;
  const isOutOfStock = stock === 0;

  if (isOutOfStock) {
    return (
      <div className="stock-indicator stock-indicator--out">
        <span className="stock-icon">❌</span>
        <span className="stock-text">{t('dishDetail.stock.outOfStock')}</span>
      </div>
    );
  }

  if (isLowStock) {
    return (
      <div className="stock-indicator stock-indicator--low">
        <span className="stock-icon">⚠️</span>
        <span className="stock-text">{t('dishDetail.stock.lowStock', { count: stock })}</span>
      </div>
    );
  }

  return (
    <div className="stock-indicator stock-indicator--available">
      <span className="stock-icon">✅</span>
      <span className="stock-text">{t('dishDetail.stock.available', { count: stock })}</span>
    </div>
  );
};

export default StockIndicator;
