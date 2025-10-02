import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';

const App = () => {
  const [dishes, setDishes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [totalCount, setTotalCount] = useState(0);
  const [pageSize, setPageSize] = useState(12);
  const [links, setLinks] = useState({});
  

  const fetchDishes = async (page = 1) => {
    try {
      setLoading(true);
      const response = await axios.get(`http://localhost:8081/api/dishes?page=${page}&size=${pageSize}`);
      setDishes(response.data);
      setError(null);
      
      // Parse Link header for navigation
      const linkHeader = response.headers['link'];
      const parsedLinks = {};
      if (linkHeader) {
        const linkRegex = /<([^>]+)>;\s*rel="([^"]+)"/g;
        let match;
        while ((match = linkRegex.exec(linkHeader)) !== null) {
          parsedLinks[match[2]] = match[1];
        }
      }
      setLinks(parsedLinks);
      
      // Extract pagination info from Link header
      let calculatedTotalPages = 1;
      let calculatedTotalCount = 0;
      
      if (parsedLinks.last) {
        const lastUrl = new URL(parsedLinks.last);
        const lastPage = parseInt(lastUrl.searchParams.get('page') || '1');
        calculatedTotalPages = lastPage;
      }
      
      // Calculate total count based on current page data and total pages
      if (response.data && response.data.length > 0) {
        // If we have data and we're on the last page, calculate total count
        if (page === calculatedTotalPages) {
          calculatedTotalCount = (calculatedTotalPages - 1) * pageSize + response.data.length;
        } else {
          // Estimate total count (this is approximate)
          calculatedTotalCount = calculatedTotalPages * pageSize;
        }
      }
      
      setTotalCount(calculatedTotalCount);
      setTotalPages(calculatedTotalPages);
      setCurrentPage(page);
      
    } catch (err) {
      setError('Error al cargar los platos: ' + err.message);
      console.error('Error fetching dishes:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDishes(currentPage);
  }, [currentPage]);

  const goToPage = (page) => {
    if (page >= 1 && page <= totalPages) {
      setCurrentPage(page);
    }
  };

  const goToFirst = () => {
    goToPage(1);
  };

  const goToLast = () => {
    goToPage(totalPages);
  };

  const goToPrev = () => {
    if (currentPage > 1) {
      goToPage(currentPage - 1);
    }
  };

  const goToNext = () => {
    if (currentPage < totalPages) {
      goToPage(currentPage + 1);
    }
  };

  // Función para generar números de página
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

  if (loading) {
    return (
      <div className="app">
        <div className="loading">
          <h2>Cargando platos...</h2>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="app">
        <div className="error">
          <h2>Error</h2>
          <p>{error}</p>
          <button onClick={() => window.location.reload()}>
            Reintentar
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="app">
      <nav className="navbar" style={{ backgroundColor: '#ff0101' }}>
        <div className="container-fluid">
          <a
            className="navbar-brand"
            href="#/"
            onClick={(e)=>{e.preventDefault(); window.location.hash = '#/';}}
            style={{ color: 'white', fontFamily: "'Bitter', Georgia, Times, 'Times New Roman', serif" }}
          >
            <strong>LUNCHBOX</strong>
          </a>
          <div className="navbar-right">
            <ul className="navbar-nav">
              <li className="nav-item">
                <a className="nav-link" href="#/login" onClick={(e)=>{e.preventDefault(); window.location.hash = '#/login';}} style={{ color: 'white', marginRight: 15 }}>
                  Login
                </a>
              </li>
              <li className="nav-item">
                <a className="nav-link" href="#/signup" onClick={(e)=>{e.preventDefault(); window.location.hash = '#/signup';}} style={{ color: 'white' }}>
                  Sign up
                </a>
              </li>
            </ul>
          </div>
        </div>
      </nav>
      
      <main className="dishes-container">
        <div className="catalog-actions">
          <a className="catalog-btn" href="#/chefs" onClick={(e) => { e.preventDefault(); window.location.hash = '#/chefs'; }}>
            🍳 <span>Chefs</span>
          </a>
          <a className="catalog-btn" href="#/dishes" onClick={(e) => { e.preventDefault(); window.location.hash = '#/dishes'; }}>
            🍽️ <span>Platos</span>
          </a>
        </div>
        {dishes.length === 0 ? (
          <div className="no-dishes">
            <h3>No hay platos disponibles</h3>
          </div>
        ) : (
          <div className="dishes-grid">
            {dishes.map((dish) => (
              <div key={dish.id} className="dish-card">
                <h3>{dish.name}</h3>
                {dish.description && (
                  <p className="dish-description">{dish.description}</p>
                )}
                {dish.price && (
                  <p className="dish-price">${dish.price}</p>
                )}
              </div>
            ))}
          </div>
        )}
        
        {/* Pagination Controls */}
        {totalPages > 1 && (
          <div className="pagination">
            <button 
              className={`pagination-btn ${currentPage === 1 ? 'disabled' : ''}`}
              onClick={goToFirst}
              disabled={currentPage === 1}
            >
              « Primera
            </button>
            
            <button 
              className={`pagination-btn ${currentPage === 1 ? 'disabled' : ''}`}
              onClick={goToPrev}
              disabled={currentPage === 1}
            >
              ‹ Anterior
            </button>
            
            {/* Números de página */}
            <div className="pagination-numbers">
              {getPageNumbers().map((pageNum) => (
                <button
                  key={pageNum}
                  className={`pagination-btn page-number ${currentPage === pageNum ? 'active' : ''}`}
                  onClick={() => goToPage(pageNum)}
                >
                  {pageNum}
                </button>
              ))}
            </div>
            
            <button 
              className={`pagination-btn ${currentPage === totalPages ? 'disabled' : ''}`}
              onClick={goToNext}
              disabled={currentPage === totalPages}
            >
              Siguiente ›
            </button>
            
            <button 
              className={`pagination-btn ${currentPage === totalPages ? 'disabled' : ''}`}
              onClick={goToLast}
              disabled={currentPage === totalPages}
            >
              Última »
            </button>
            
            <span className="pagination-info">
              Página {currentPage} de {totalPages}
            </span>
          </div>
        )}
      </main>
    </div>
  );
};

export default App;
