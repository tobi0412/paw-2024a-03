import React from 'react';
import { useTranslation } from 'react-i18next';

const Pagination = ({
  currentPage,
  totalPages,
  onGoToPage,
  onGoToFirst,
  onGoToPrev,
  onGoToNext,
  onGoToLast
}) => {
  const { t } = useTranslation();
  const getPageNumbers = () => {
    const pages = [];
    const maxVisiblePages = 5;
    let startPage = Math.max(1, currentPage - Math.floor(maxVisiblePages / 2));
    let endPage = Math.min(totalPages, startPage + maxVisiblePages - 1);

    if (endPage - startPage + 1 < maxVisiblePages) {
      startPage = Math.max(1, endPage - maxVisiblePages + 1);
    }

    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }

    return pages;
  };

  if (totalPages <= 1) {
    return null;
  }

  return (
    <div className="pagination">
      <button
        className={`pagination-btn ${currentPage === 1 ? 'disabled' : ''}`}
        onClick={onGoToFirst}
        disabled={currentPage === 1}
      >
        « {t('pagination.first')}
      </button>

      <button
        className={`pagination-btn ${currentPage === 1 ? 'disabled' : ''}`}
        onClick={onGoToPrev}
        disabled={currentPage === 1}
      >
        ‹ {t('pagination.previous')}
      </button>

      <div className="pagination-center">
        <div className="pagination-numbers">
          {getPageNumbers().map((pageNum) => (
            <button
              key={pageNum}
              className={`pagination-btn page-number ${currentPage === pageNum ? 'active' : ''}`}
              onClick={() => onGoToPage(pageNum)}
            >
              {pageNum}
            </button>
          ))}
        </div>
        <span className="pagination-info">
          {t('pagination.pageInfo', { current: currentPage, total: totalPages })}
        </span>
      </div>

      <button
        className={`pagination-btn ${currentPage === totalPages ? 'disabled' : ''}`}
        onClick={onGoToNext}
        disabled={currentPage === totalPages}
      >
        {t('pagination.next')} ›
      </button>

      <button
        className={`pagination-btn ${currentPage === totalPages ? 'disabled' : ''}`}
        onClick={onGoToLast}
        disabled={currentPage === totalPages}
      >
        {t('pagination.last')} »
      </button>
    </div>
  );
};

export default Pagination;
