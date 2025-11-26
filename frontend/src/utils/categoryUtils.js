/**
 * Traduce el nombre de una categoría
 * @param {string} categoryName - Nombre de la categoría en español (como viene de la BD)
 * @param {function} t - Función de traducción de i18next
 * @returns {string} - Nombre traducido de la categoría
 */
export const translateCategory = (categoryName, t) => {
  if (!categoryName) return '';
  
  // Intentar traducir usando la clave de categoría
  const translationKey = `categories.${categoryName}`;
  const translated = t(translationKey);
  
  // Si no hay traducción (devuelve la misma clave), retornar el nombre original
  return translated === translationKey ? categoryName : translated;
};

