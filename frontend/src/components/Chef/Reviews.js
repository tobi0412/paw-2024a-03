import React, { useState, useEffect } from 'react';
import { ArrowLeft, Star } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { apiService } from '../../services/apiService';
import { resolveChefId } from '../../utils/resourceHelpers';

const Reviews = ({ chefRef, chefName, onClose }) => {
  const { t } = useTranslation();
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [orderBy, setOrderBy] = useState(0); // 0: default, -1: rating asc, 1: rating desc, 2: date desc
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalCount, setTotalCount] = useState(0);
  const pageSize = 10;

  useEffect(() => {
    if (chefRef) {
      fetchReviews();
    } else {
      console.error('No chef reference provided to Reviews component');
      setError('Referencia de chef no válida');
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

      const response = await apiService.request({
        method: 'GET',
        url: `/reviews?chefId=${resolvedChefId}&orderBy=${orderBy}&page=${currentPage}&size=${pageSize}`,
        headers: {
          'Accept': 'application/vnd.lunchbox.chefs.reviews.v1+json'
        }
      });

      // El backend devuelve un array directamente
      const reviewsData = Array.isArray(response.data) ? response.data : [];
      setReviews(reviewsData);

      // Obtener información de paginación de los headers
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
      setError('Error al cargar las reseñas: ' + (err.response?.data?.message || err.message || 'Error desconocido'));
      setReviews([]);
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateValue) => {
    if (!dateValue) return 'Fecha no disponible';

    try {
      let date;

      // Si es un array (formato LocalDateTime de Jackson)
      if (Array.isArray(dateValue)) {
        const [year, month, day] = dateValue;
        date = new Date(year, month - 1, day);
      }
      // Si es un string ISO
      else if (typeof dateValue === 'string') {
        let isoString = dateValue;
        if (isoString.includes(' ') && !isoString.includes('T')) {
          isoString = isoString.replace(' ', 'T');
        }
        // Si no tiene zona horaria, tratarlo como local
        if (!isoString.includes('Z') && !isoString.includes('+') && !isoString.includes('-', 10)) {
          const parts = isoString.split(/[-T:.]/);
          if (parts.length >= 3) {
            const year = parseInt(parts[0], 10);
            const month = parseInt(parts[1], 10) - 1;
            const day = parseInt(parts[2], 10);
            date = new Date(year, month, day);
          } else {
            date = new Date(isoString);
          }
        } else {
          date = new Date(isoString);
        }
      }
      else if (typeof dateValue === 'number') {
        date = new Date(dateValue);
      }
      else if (dateValue instanceof Date) {
        date = dateValue;
      }
      else {
        date = new Date(dateValue);
      }

      if (isNaN(date.getTime())) {
        return 'Fecha inválida';
      }

      return date.toLocaleDateString('es-AR', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      });
    } catch (e) {
      console.error('Error formatting date:', dateString, e);
      return 'Fecha inválida';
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
      case -1: return t('reviews.sortOptions.ratingLowToHigh');
      case 1: return t('reviews.sortOptions.ratingHighToLow');
      case 2: return t('reviews.sortOptions.mostRecent');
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
                    setOrderBy(parseInt(e.target.value));
                    setCurrentPage(1);
                  }}
                  className="sort-select"
                >
                  <option value={0}>{t('reviews.sortOptions.default')}</option>
                  <option value={2}>{t('reviews.sortOptions.mostRecent')}</option>
                  <option value={1}>{t('reviews.sortOptions.ratingHighToLow')}</option>
                  <option value={-1}>{t('reviews.sortOptions.ratingLowToHigh')}</option>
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

