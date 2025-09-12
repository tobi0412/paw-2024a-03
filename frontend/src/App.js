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
      console.log(response.headers);
      // Extract pagination info from headers
      setTotalCount(parseInt(response.headers['X-Total-Count'] || totalCount));
      setTotalPages(parseInt(response.headers['X-Total-Pages'] || totalPages));
      setCurrentPage(parseInt(response.headers['X-Current-Page'] || currentPage));
      setPageSize(parseInt(response.headers['X-Page-Size'] || pageSize));
      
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
      
    } catch (err) {
      setError('Error al cargar los platos: ' + err.message);
      console.error('Error fetching dishes:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDishes(currentPage);
  }, []);

  const goToPage = (page) => {
    setCurrentPage(page);
    fetchDishes(page);
  };

  const goToFirst = () => {
    if (links.first) {
      const url = new URL(links.first);
      const page = url.searchParams.get('page') || 1;
      goToPage(parseInt(page));
    }
  };

  const goToLast = () => {
    if (links.last) {
      const url = new URL(links.last);
      const page = url.searchParams.get('page') || totalPages;
      goToPage(parseInt(page));
    }
  };

  const goToPrev = () => {
    if (links.prev) {
      const url = new URL(links.prev);
      const page = url.searchParams.get('page') || currentPage - 1;
      goToPage(parseInt(page));
    }
  };

  const goToNext = () => {
    if (links.next) {
      const url = new URL(links.next);
      const page = url.searchParams.get('page') || currentPage + 1;
      goToPage(parseInt(page));
    }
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
      <header className="app-header">
        <h1>PAW - Lista de Platos</h1>
        <p>Total de platos disponibles: {totalCount}</p>
        <p>Página {currentPage} de {totalPages} (mostrando {dishes.length} platos)</p>
      </header>
      
      <main className="dishes-container">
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
              className={`pagination-btn ${!links.first ? 'disabled' : ''}`}
              onClick={goToFirst}
              disabled={!links.first}
            >
              ⏮️ Primera
            </button>
            
            <button 
              className={`pagination-btn ${!links.prev ? 'disabled' : ''}`}
              onClick={goToPrev}
              disabled={!links.prev}
            >
              ⬅️ Anterior
            </button>
            
            <span className="pagination-info">
              Página {currentPage} de {totalPages}
            </span>
            
            <button 
              className={`pagination-btn ${!links.next ? 'disabled' : ''}`}
              onClick={goToNext}
              disabled={!links.next}
            >
              Siguiente ➡️
            </button>
            
            <button 
              className={`pagination-btn ${!links.last ? 'disabled' : ''}`}
              onClick={goToLast}
              disabled={!links.last}
            >
              Última ⏭️
            </button>
          </div>
        )}
      </main>
    </div>
  );
};

export default App;
