import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';

const App = () => {
  const [currentView, setCurrentView] = useState('dishes');
  const [dishes, setDishes] = useState([]);
  const [chefs, setChefs] = useState([]);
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

  const fetchChefs = async (page = 1) => {
    try {
      setLoading(true);
      const response = await axios.get(`http://localhost:8081/api/chef/?page=${page}&size=${pageSize}`);
      setChefs(response.data);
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
      setError('Error al cargar los chefs: ' + err.message);
      console.error('Error fetching chefs:', err);
    } finally {
      setLoading(false);
    }
  };

  // Función para manejar el routing basado en hash
  const handleHashChange = () => {
    const hash = window.location.hash;
    if (hash === '#/chefs') {
      setCurrentView('chefs');
      fetchChefs(currentPage);
    } else if (hash === '#/dishes' || hash === '#/' || hash === '') {
      setCurrentView('dishes');
      fetchDishes(currentPage);
    }
  };

  useEffect(() => {
    handleHashChange();
    window.addEventListener('hashchange', handleHashChange);
    return () => window.removeEventListener('hashchange', handleHashChange);
  }, []);

  useEffect(() => {
    if (currentView === 'dishes') {
      fetchDishes(currentPage);
    } else if (currentView === 'chefs') {
      fetchChefs(currentPage);
    }
  }, [currentPage, currentView]);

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
          <a className={`catalog-btn ${currentView === 'chefs' ? 'active' : ''}`} href="#/chefs" onClick={(e) => { e.preventDefault(); window.location.hash = '#/chefs'; }}>
            🍳 <span>Chefs</span>
          </a>
          <a className={`catalog-btn ${currentView === 'dishes' ? 'active' : ''}`} href="#/dishes" onClick={(e) => { e.preventDefault(); window.location.hash = '#/dishes'; }}>
            🍽️ <span>Platos</span>
          </a>
        </div>
        
        {currentView === 'dishes' ? (
          dishes.length === 0 ? (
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
          )
        ) : (
          chefs.length === 0 ? (
            <div className="no-dishes">
              <h3>No hay chefs disponibles</h3>
            </div>
          ) : (
            <div className="chefs-grid">
              {chefs.map((chef) => (
                <div key={chef.id} className="chef-card">
                
                  <div className="chef-image">
                    {/* TODO: Cuando esté disponible la funcionalidad de imágenes en el backend, 
                         descomentar las siguientes líneas y eliminar la imagen temporal */}
                    {/* {chef.imageId ? (
                      <img src={`http://localhost:8081/api/image/${chef.imageId}`} alt={`${chef.firstName} ${chef.lastName}`} />
                    ) : (
                      <div className="chef-placeholder">👨‍🍳</div>
                    )} */}
                    
                    {/* Imagen temporal hasta que esté disponible la funcionalidad del backend */}
                    <img src="/ejemplo.jpg" alt={`${chef.firstName} ${chef.lastName}`} />
                  </div>

                  <div className="chef-info">
                    <h3>{chef.firstName} {chef.lastName}</h3>
                    {chef.description && (
                      <p className="chef-description">{chef.description}</p>
                    )}
                    {chef.neighborhoodName && (
                      <p className="chef-location">📍 {chef.neighborhoodName}</p>
                    )}
                    {chef.rating !== null && (
                      <div className="chef-rating">
                        <span className="rating-stars">
                          {'★'.repeat(Math.floor(chef.rating))}
                          {'☆'.repeat(5 - Math.floor(chef.rating))}
                        </span>
                        <span className="rating-value">({chef.rating.toFixed(1)})</span>
                        <span className="rating-count">({chef.ratingQty} reseñas)</span>
                      </div>
                    )}
                    <div className="chef-payment">
                      {chef.cash && <span className="payment-method">💵 Efectivo</span>}
                      {chef.transfer && <span className="payment-method">💳 Transferencia</span>}
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )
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
