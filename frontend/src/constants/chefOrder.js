/**
 * Nombres de orden para listado de chefs (query param "order").
 * Deben coincidir con los valores aceptados por la API.
 */
export const CHEF_ORDER = {
  RATING_DESC: 'RATING_DESC',
  RATING_ASC: 'RATING_ASC',
  SALES_DESC: 'SALES_DESC'
};

/** Valor por defecto para orden de chefs */
export const CHEF_ORDER_DEFAULT = CHEF_ORDER.RATING_DESC;
