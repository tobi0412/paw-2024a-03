/**
 * Constantes para métodos de pago.
 * Estos valores corresponden EXACTAMENTE a los valores del enum PaymentMethod en el backend.
 * 
 * IMPORTANTE: Estos valores deben coincidir con los nombres del enum PaymentMethod.java:
 * - CASH = código 1, nombre "cash"
 * - TRANSFER = código 2, nombre "transfer"
 * - UNDEFINED = código 0, nombre "undefined" (solo para uso interno, no se expone al frontend)
 */

/**
 * Constantes individuales para cada valor de PaymentMethod.
 * Útil para comparaciones y asignaciones sin usar magic strings.
 */
export const PAYMENT_METHOD = {
  CASH: 'CASH',
  TRANSFER: 'TRANSFER'
};

/**
 * Array con todos los valores válidos de PaymentMethod (nombres del enum).
 * Útil para validaciones y comparaciones en lugar de usar magic strings.
 */
export const PAYMENT_METHOD_VALUES = [
  PAYMENT_METHOD.CASH,
  PAYMENT_METHOD.TRANSFER
];

/**
 * Mapeo de códigos del enum a nombres (para compatibilidad con backend).
 */
export const PAYMENT_METHOD_BY_CODE = {
  1: PAYMENT_METHOD.CASH,
  2: PAYMENT_METHOD.TRANSFER
};

/**
 * Verifica si un string es un valor válido de PaymentMethod.
 * La comparación es case-insensitive para mayor robustez.
 * 
 * @param {string} method - El string a validar
 * @returns {boolean} true si es un valor válido, false en caso contrario
 */
export const isValidPaymentMethod = (method) => {
  if (!method || typeof method !== 'string') return false;
  const upperMethod = method.toUpperCase();
  return PAYMENT_METHOD_VALUES.includes(upperMethod);
};

/**
 * Normaliza un string de método de pago a su valor canónico (mayúsculas).
 * Útil para normalizar valores que pueden venir en diferentes formatos.
 * 
 * @param {string} method - El string a normalizar
 * @returns {string|null} El valor normalizado o null si no es válido
 */
export const normalizePaymentMethod = (method) => {
  if (!method || typeof method !== 'string') return null;
  const upperMethod = method.toUpperCase();
  if (isValidPaymentMethod(upperMethod)) {
    return upperMethod;
  }
  return null;
};

