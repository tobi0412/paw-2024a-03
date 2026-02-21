import React, { useState, useEffect, useMemo } from 'react';
import { ArrowLeft, Star } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { apiService } from '../../services/apiService';
import { resolveChefId } from '../../utils/resourceHelpers';
import { REVIEW_ORDER_BY } from '../../constants/reviewOrderBy';

const Reviews = ({ chefRef, chefName, onClose }) => {
  const { t, i18n } = useTranslation();
  const locale = useMemo(() => {
    const lang = i18n.resolvedLanguage || i18n.language || 'es';
    return lang.startsWith('en') ? 'en-US' : 'es-AR';
  }, [i18n.resolvedLanguage, i18n.language]);
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [orderBy, setOrderBy] = useState(REVIEW_ORDER_BY.DEFAULT);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalCount, setTotalCount] = useState(0);
  const pageSize = 10;

  useEffect(() => {
    if (chefRef) {
      fetchReviews();
    } else {
      console.error('No chef reference provided to Reviews component');
      setError(t('messages.invalidReference'));
      setLoading(false);
    }
  }, [chefRef, orderBy, currentPage]);

  const fetchReviews = async () => {
    try {
      setLoading(true);
      setError(null);

      const resolvedChefId = resolveChefId(chefRef);
      if (!resolvedChefId) {
        throw new Error('Chef identifier is invalid');
      }

      const orderByParam = typeof orderBy === 'string' && orderBy ? orderBy : REVIEW_ORDER_BY.DEFAULT;
      const response = await apiService.request({
        method: 'GET',
        url: `/chefs/${resolvedChefId}/reviews?orderBy=${encodeURIComponent(orderByParam)}&page=${currentPage}&size=${pageSize}`
      });

      const reviewsData = Array.isArray(response.data) ? response.data : [];
      setReviews(reviewsData);

      const totalCountHeader = response.headers['x-total-count'] || response.headers['X-Total-Count'];
      const totalPagesHeader = response.headers['x-total-pages'] || response.headers['X-Total-Pages'];

      if (totalCountHeader) {
        const count = parseInt(totalCountHeader);
        setTotalCount(isNaN(count) ? 0 : count);
      } else {
        setTotalCount(reviewsData.length);
      }

      if (totalPagesHeader) {
        const pages = parseInt(totalPagesHeader);
        setTotalPages(isNaN(pages) ? 1 : pages);
      } else {
        setTotalPages(1);
      }
    } catch (err) {
      setError(t('messages.errorLoadingReviews') + ': ' + (err.response?.data?.message || err.message || 'Error desconocido'));
      setReviews([]);
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateValue) => {
    if (!dateValue) return 'Fecha no disponible';

    try {
      // Esperamos que dateValue sea un string ISO 8601 (AAAA-MM-DDThh:mm:ss)
      let date;
      
      if (typeof dateValue === 'string') {
        // Normalizar formato ISO: reemplazar espacio por T si es necesario
        const isoString = dateValue.includes(' ') && !dateValue.includes('T') 
          ? dateValue.replace(' ', 'T') 
          : dateValue;
        date = new Date(isoString);
      } else if (dateValue instanceof Date) {
        date = dateValue;
      } else {
        // Si no es string ni Date, intentar convertir
        date = new Date(dateValue);
      }

      if (isNaN(date.getTime())) {
        console.warn('Invalid date value:', dateValue);
        return t('messages.invalidDate');
      }

      return date.toLocaleDateString(locale, {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      });
    } catch (e) {
      console.error('Error formatting date:', dateValue, e);
      return t('messages.invalidDate');
    }
  };

  const getRatingStars = (rating) => {
    const fullStars = Math.floor(rating || 0);
    const emptyStars = 5 - fullStars;
    return (
      <>
        {[...Array(fullStars)].map((_, i) => (
          <Star key={`full-${i}`} size={14} fill="currentColor" className="star-icon full" />
        ))}
        {[...Array(emptyStars)].map((_, i) => (
          <Star key={`empty-${i}`} size={14} className="star-icon empty" />
        ))}
      </>
    );
  };

  const getOrderByLabel = (value) => {
    switch (value) {
      case REVIEW_ORDER_BY.RATING_LOW_TO_HIGH: return t('reviews.sortOptions.ratingLowToHigh');
      case REVIEW_ORDER_BY.RATING_HIGH_TO_LOW: return t('reviews.sortOptions.ratingHighToLow');
      case REVIEW_ORDER_BY.MOST_RECENT: return t('reviews.sortOptions.mostRecent');
      default: return t('reviews.sortOptions.default');
    }
  };

  return (
    <div className="reviews-page">
      <div className="reviews-container">
        <div className="reviews-header">
          <button className="reviews-back-btn" onClick={onClose} aria-label={t('common.back')}>
            <ArrowLeft size={16} className="inline-icon" /> {t('common.back')}
          </button>
          <h2>{t('reviews.title', { chef: chefName })}</h2>
        </div>

        {loading ? (
          <div className="reviews-loading">{t('common.loading')}...</div>
        ) : error ? (
          <div className="reviews-error">{error}</div>
        ) : (
          <>
            <div className="reviews-controls">
              <div className="reviews-stats">
                <span className="reviews-count">
                  {totalCount} {totalCount === 1 ? t('reviews.reviewSingular') : t('reviews.reviewPlural')}
                </span>
              </div>
              <div className="reviews-sort">
                <label htmlFor="sort-select">{t('reviews.sortBy')}:</label>
                <select
                  id="sort-select"
                  value={orderBy}
                  onChange={(e) => {
                    setOrderBy(e.target.value);
                    setCurrentPage(1);
                  }}
                  className="sort-select"
                >
                  <option value={REVIEW_ORDER_BY.DEFAULT}>{t('reviews.sortOptions.default')}</option>
                  <option value={REVIEW_ORDER_BY.MOST_RECENT}>{t('reviews.sortOptions.mostRecent')}</option>
                  <option value={REVIEW_ORDER_BY.RATING_HIGH_TO_LOW}>{t('reviews.sortOptions.ratingHighToLow')}</option>
                  <option value={REVIEW_ORDER_BY.RATING_LOW_TO_HIGH}>{t('reviews.sortOptions.ratingLowToHigh')}</option>
                </select>
              </div>
            </div>

            <div className="reviews-list">
              {reviews.length === 0 ? (
                <div className="no-reviews">
                  <p>{t('reviews.noReviews')}</p>
                </div>
              ) : (
                reviews.map((review, idx) => (
                  <div
                    key={review.self || review.reviewId || `review-${idx}-${Math.random().toString(36).slice(2)}`}
                    className="review-card"
                  >
                    <div className="review-header">
                      <div className="review-rating">
                        <span className="rating-stars">
                          {getRatingStars(review.rating)}
                        </span>
                        <span className="rating-value">{review.rating}/5</span>
                      </div>
                      <div className="review-date">
                        {formatDate(review.date)}
                      </div>
                    </div>
                    {review.comment && (
                      <div className="review-comment">
                        {review.comment}
                      </div>
                    )}
                  </div>
                ))
              )}
            </div>

            {totalPages > 1 && (
              <div className="reviews-pagination">
                <button
                  className="pagination-btn"
                  onClick={() => setCurrentPage(prev => Math.max(1, prev - 1))}
                  disabled={currentPage === 1}
                >
                  Anterior
                </button>
                <span className="pagination-info">
                  Página {currentPage} de {totalPages}
                </span>
                <button
                  className="pagination-btn"
                  onClick={() => setCurrentPage(prev => Math.min(totalPages, prev + 1))}
                  disabled={currentPage === totalPages}
                >
                  Siguiente
                </button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};

export default Reviews;

