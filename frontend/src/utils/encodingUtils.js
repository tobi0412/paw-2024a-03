/**
 * Utilidades para corregir problemas de codificación de caracteres
 */

/**
 * Corrige caracteres especiales que pueden estar mal codificados
 * @param {string} text - Texto a corregir
 * @returns {string} - Texto corregido
 */
export const fixEncoding = (text) => {
  if (!text || typeof text !== 'string') return text;
  
  return text
    // Caracteres minúsculos
    .replace(/Ã±/g, 'ñ')
    .replace(/Ã¡/g, 'á')
    .replace(/Ã©/g, 'é')
    .replace(/Ã­/g, 'í')
    .replace(/Ã³/g, 'ó')
    .replace(/Ãº/g, 'ú')
    // Caracteres mayúsculos
    .replace(/Ã/g, 'Á')
    .replace(/Ã‰/g, 'É')
    .replace(/Ã/g, 'Í')
    .replace(/Ã"/g, 'Ó')
    .replace(/Ãš/g, 'Ú')
    // Otros caracteres comunes
    .replace(/Ã§/g, 'ç')
    .replace(/Ã¨/g, 'è')
    .replace(/Ã¬/g, 'ì')
    .replace(/Ã²/g, 'ò')
    .replace(/Ã¹/g, 'ù');
};

/**
 * Corrige la codificación de un array de objetos que contienen texto
 * @param {Array} items - Array de objetos
 * @param {string} textField - Nombre del campo que contiene el texto a corregir
 * @returns {Array} - Array con la codificación corregida
 */
export const fixEncodingArray = (items, textField) => {
  if (!Array.isArray(items)) return items;
  
  return items.map(item => ({
    ...item,
    [textField]: fixEncoding(item[textField])
  }));
};

/**
 * Corrige la codificación de múltiples campos de un objeto
 * @param {Object} obj - Objeto a corregir
 * @param {Array<string>} fields - Array de nombres de campos a corregir
 * @returns {Object} - Objeto con la codificación corregida
 */
export const fixEncodingObject = (obj, fields) => {
  if (!obj || typeof obj !== 'object') return obj;
  
  const corrected = { ...obj };
  fields.forEach(field => {
    if (corrected[field]) {
      corrected[field] = fixEncoding(corrected[field]);
    }
  });
  
  return corrected;
};
