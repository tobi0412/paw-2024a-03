import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './App.css';

const App = () => {
  const [dishes, setDishes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchDishes = async () => {
      try {
        setLoading(true);
        const response = await axios.get('http://localhost:8081/api/dishes');
        setDishes(response.data);
        setError(null);
      } catch (err) {
        setError('Error al cargar los platos: ' + err.message);
        console.error('Error fetching dishes:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchDishes();
  }, []);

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
        <p>Total de platos disponibles: {dishes.length}</p>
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
      </main>
    </div>
  );
};

export default App;
