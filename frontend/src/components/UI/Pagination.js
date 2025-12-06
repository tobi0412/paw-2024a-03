import React from 'react';

const Pagination = ({ 
  currentPage, 
  totalPages, 
  onGoToPage, 
  onGoToFirst, 
  onGoToPrev, 
  onGoToNext, 
  onGoToLast 
}) => {
  const getPageNumbers = () => {
    const pages = [];
    const maxVisiblePages = 5;
    let startPage = Math.max(1, currentPage - Math.floor(maxVisiblePages / 2));
    let endPage = Math.min(totalPages, startPage + maxVisiblePages - 1);
    
    // Ajustar startPage si estamos cerca del final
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
        « Primera
      </button>
      
      <button 
        className={`pagination-btn ${currentPage === 1 ? 'disabled' : ''}`}
        onClick={onGoToPrev}
        disabled={currentPage === 1}
      >
        ‹ Anterior
      </button>
      
      {/* Números de página y información centrados */}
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
          Página {currentPage} de {totalPages}
        </span>
      </div>
      
      <button 
        className={`pagination-btn ${currentPage === totalPages ? 'disabled' : ''}`}
        onClick={onGoToNext}
        disabled={currentPage === totalPages}
      >
        Siguiente ›
      </button>
      
      <button 
        className={`pagination-btn ${currentPage === totalPages ? 'disabled' : ''}`}
        onClick={onGoToLast}
        disabled={currentPage === totalPages}
      >
        Última »
      </button>
    </div>
  );
};

export default Pagination;
