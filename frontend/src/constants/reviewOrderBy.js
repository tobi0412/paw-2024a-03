/**
 * Constantes para ordenamiento de reviews (query param "orderBy").
 * Son los nombres enviados a la API; el backend los convierte internamente.
 */
export const REVIEW_ORDER_BY = {
  /** Orden por defecto (sin ordenamiento específico) */
  DEFAULT: 'DEFAULT',
  /** Ordenar por rating de mayor a menor */
  RATING_HIGH_TO_LOW: 'RATING_HIGH_TO_LOW',
  /** Ordenar por rating de menor a mayor */
  RATING_LOW_TO_HIGH: 'RATING_LOW_TO_HIGH',
  /** Ordenar por más recientes primero */
  MOST_RECENT: 'MOST_RECENT'
};

/**
 * Mapeo de valores de orderBy a nombres legibles (para debugging)
 */
export const REVIEW_ORDER_BY_NAMES = {
  [REVIEW_ORDER_BY.DEFAULT]: 'DEFAULT',
  [REVIEW_ORDER_BY.RATING_HIGH_TO_LOW]: 'RATING_HIGH_TO_LOW',
  [REVIEW_ORDER_BY.RATING_LOW_TO_HIGH]: 'RATING_LOW_TO_HIGH',
  [REVIEW_ORDER_BY.MOST_RECENT]: 'MOST_RECENT'
};

