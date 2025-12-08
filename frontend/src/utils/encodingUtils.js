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
    .replace(/Ã±/g, 'ñ')
    .replace(/Ã¡/g, 'á')
    .replace(/Ã©/g, 'é')
    .replace(/Ã­/g, 'í')
    .replace(/Ã³/g, 'ó')
    .replace(/Ãº/g, 'ú')
    .replace(/Ã/g, 'Á')
    .replace(/Ã‰/g, 'É')
    .replace(/Ã/g, 'Í')
    .replace(/Ã"/g, 'Ó')
    .replace(/Ãš/g, 'Ú')
    .replace(/Ã§/g, 'ç')
    .replace(/Ã¨/g, 'è')
    .replace(/Ã¬/g, 'ì')
    .replace(/Ã²/g, 'ò')
    .replace(/Ã¹/g, 'ù');
};

export const fixEncodingArray = (items, textField) => {
  if (!Array.isArray(items)) return items;

  return items.map(item => ({
    ...item,
    [textField]: fixEncoding(item[textField])
  }));
};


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
