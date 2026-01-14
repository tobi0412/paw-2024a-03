/**
 * Constantes para acciones de pago.
 * Estos valores corresponden EXACTAMENTE a los valores del enum PaymentAction en el backend.
 * 
 * IMPORTANTE: Estos valores deben coincidir con los nombres del enum PaymentAction.java:
 * - UPLOAD_RECEIPT: El comprador sube un comprobante de pago
 * - REJECT_PAYMENT: El chef rechaza un comprobante de pago
 */

/**
 * Constantes individuales para cada valor de PaymentAction.
 * Útil para comparaciones y asignaciones sin usar magic strings.
 */
export const PAYMENT_ACTION = {
  UPLOAD_RECEIPT: 'UPLOAD_RECEIPT',
  REJECT_PAYMENT: 'REJECT_PAYMENT'
};

/**
 * Array con todos los valores válidos de PaymentAction (nombres del enum).
 * Útil para validaciones y comparaciones en lugar de usar magic strings.
 */
export const PAYMENT_ACTION_VALUES = [
  PAYMENT_ACTION.UPLOAD_RECEIPT,
  PAYMENT_ACTION.REJECT_PAYMENT
];

/**
 * Verifica si un string es un valor válido de PaymentAction.
 * La comparación es case-insensitive para mayor robustez.
 * 
 * @param {string} action - El string a validar
 * @returns {boolean} true si es un valor válido, false en caso contrario
 */
export const isValidPaymentAction = (action) => {
  if (!action || typeof action !== 'string') return false;
  const upperAction = action.toUpperCase().trim();
  return PAYMENT_ACTION_VALUES.includes(upperAction);
};

/**
 * Normaliza un string de acción de pago a su valor canónico (mayúsculas).
 * Útil para normalizar valores que pueden venir en diferentes formatos.
 * 
 * @param {string} action - El string a normalizar
 * @returns {string|null} El valor normalizado o null si no es válido
 */
export const normalizePaymentAction = (action) => {
  if (!action || typeof action !== 'string') return null;
  const upperAction = action.toUpperCase().trim();
  if (isValidPaymentAction(upperAction)) {
    return upperAction;
  }
  return null;
};

